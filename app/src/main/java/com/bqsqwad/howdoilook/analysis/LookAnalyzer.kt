package com.bqsqwad.howdoilook.analysis

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Matrix
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import com.bqsqwad.howdoilook.data.Areas
import com.bqsqwad.howdoilook.data.Content
import com.bqsqwad.howdoilook.data.Look
import com.bqsqwad.howdoilook.data.Mode
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID
import kotlin.math.abs
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Scores a look entirely on the device. Pixel statistics measure light, clarity and colour;
 * ML Kit finds the face (framing, smile, eyes) and labels clothing and accessories.
 * Scores are deliberately encouraging: every area is shown between 62 and 99.
 */
class LookAnalyzer(private val context: Context) {

    data class Metrics(
        val luma: Float, val contrast: Float, val clipped: Float, val sharp: Float,
        val saturation: Float, val hueSpread: Float, val palette: List<Int>,
        val faces: Int, val faceArea: Float, val faceCenterOff: Float, val tilt: Float,
        val smile: Float, val eyes: Float, val labels: List<String>,
    )

    suspend fun analyze(uri: Uri, mode: Mode): Look = withContext(Dispatchers.Default) {
        val id = UUID.randomUUID().toString()
        val bmp = decode(uri) ?: error("Couldn't open that photo. Please try another one.")
        val file = File(context.filesDir, "looks").apply { mkdirs() }.let { File(it, "$id.jpg") }
        file.outputStream().use { bmp.compress(Bitmap.CompressFormat.JPEG, 90, it) }
        val m = measure(bmp)
        build(id, file.absolutePath, mode, m)
    }

    private fun decode(uri: Uri): Bitmap? {
        val cr = context.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        cr.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0) return null
        var sample = 1
        while (max(bounds.outWidth, bounds.outHeight) / (sample * 2) >= 1280) sample *= 2
        val raw = cr.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
        } ?: return null
        val rotation = runCatching {
            cr.openInputStream(uri)?.use { ExifInterface(it).rotationDegrees } ?: 0
        }.getOrDefault(0)
        return if (rotation == 0) raw else Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, Matrix().apply { postRotate(rotation.toFloat()) }, true)
    }

    private suspend fun measure(bmp: Bitmap): Metrics {
        val w = 192
        val h = max(1, (bmp.height * w.toFloat() / bmp.width).roundToInt())
        val small = Bitmap.createScaledBitmap(bmp, w, h, true)
        val px = IntArray(w * h).also { small.getPixels(it, 0, w, 0, 0, w, h) }
        val lum = FloatArray(px.size)
        var sum = 0f; var sat = 0f; var clip = 0
        val hsv = FloatArray(3)
        val buckets = HashMap<Int, IntArray>()
        val hueBins = IntArray(12)
        px.forEachIndexed { i, c ->
            val r = Color.red(c); val g = Color.green(c); val b = Color.blue(c)
            val l = (0.299f * r + 0.587f * g + 0.114f * b) / 255f
            lum[i] = l; sum += l
            if (l > 0.97f || l < 0.03f) clip++
            Color.RGBToHSV(r, g, b, hsv); sat += hsv[1]
            if (hsv[1] > 0.25f && hsv[2] > 0.2f) hueBins[(hsv[0] / 30f).toInt().coerceIn(0, 11)]++
            val key = (r shr 5 shl 6) or (g shr 5 shl 3) or (b shr 5)
            val acc = buckets.getOrPut(key) { IntArray(4) }
            acc[0] += r; acc[1] += g; acc[2] += b; acc[3]++
        }
        val n = px.size.toFloat()
        val mean = sum / n
        var varL = 0f; lum.forEach { varL += (it - mean) * (it - mean) }
        var lap = 0.0; var lapN = 0
        for (y in 1 until h - 1) for (x in 1 until w - 1) {
            val i = y * w + x
            val v = 4 * lum[i] - lum[i - 1] - lum[i + 1] - lum[i - w] - lum[i + w]
            lap += v * v; lapN++
        }
        val lapVar = (lap / max(1, lapN) * 65025.0).toFloat()
        val colored = hueBins.sum().toFloat()
        val topHue = hueBins.sortedDescending().take(3).sum()
        val palette = buckets.values.sortedByDescending { it[3] }
            .map { Color.rgb(it[0] / it[3], it[1] / it[3], it[2] / it[3]) }
            .fold(mutableListOf<Int>()) { acc, c -> if (acc.none { dist(it, c) < 60 }) acc.add(c); acc }
            .take(5)

        var faces = 0; var area = 0f; var off = 0.5f; var tilt = 0f; var smile = 0.5f; var eyes = 0.7f
        val labels = mutableListOf<String>()
        runCatching {
            val img = InputImage.fromBitmap(bmp, 0)
            val det = FaceDetection.getClient(
                FaceDetectorOptions.Builder()
                    .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE)
                    .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL).build()
            )
            val list = det.process(img).await()
            faces = list.size
            list.maxByOrNull { it.boundingBox.width() * it.boundingBox.height() }?.let { f ->
                area = f.boundingBox.width() * f.boundingBox.height() / (bmp.width * bmp.height).toFloat()
                off = abs(f.boundingBox.exactCenterX() / bmp.width - 0.5f)
                tilt = abs(f.headEulerAngleZ) + abs(f.headEulerAngleY) * 0.5f
                smile = f.smilingProbability ?: 0.5f
                eyes = listOfNotNull(f.leftEyeOpenProbability, f.rightEyeOpenProbability).takeIf { it.isNotEmpty() }?.average()?.toFloat() ?: 0.7f
            }
            det.close()
            val lab = ImageLabeling.getClient(ImageLabelerOptions.Builder().setConfidenceThreshold(0.6f).build())
            labels += lab.process(img).await().map { it.text }
            lab.close()
        }
        return Metrics(mean, kotlin.math.sqrt(varL / n), clip / n, lapVar, sat / n,
            if (colored == 0f) 1f else topHue / colored, palette, faces, area, off, tilt, smile, eyes, labels)
    }

    private fun dist(a: Int, b: Int) = abs(Color.red(a) - Color.red(b)) + abs(Color.green(a) - Color.green(b)) + abs(Color.blue(a) - Color.blue(b))

    private val styleWords = mapOf(
        Mode.OUTFIT to listOf("Jeans", "Shoe", "Dress", "Suit", "Jacket", "Sunglasses", "Hat", "Handbag", "Scarf", "Fashion"),
        Mode.FORMAL to listOf("Suit", "Tie", "Dress", "Shoe", "Jacket", "Fashion"),
        Mode.INTERVIEW to listOf("Suit", "Tie", "Jacket", "Shoe"),
        Mode.HAIR to listOf("Hair", "Curly hair", "Hairstyle", "Beard", "Eyelash"),
        Mode.MAKEUP to listOf("Eyelash", "Lipstick", "Smile", "Selfie", "Eyebrow"),
        Mode.GROOMING to listOf("Beard", "Moustache", "Hair", "Smile"),
        Mode.PARTY to listOf("Party", "Fun", "Dress", "Sequin", "Event"),
        Mode.WEDDING to listOf("Dress", "Suit", "Event", "Flower", "Jewelry"),
        Mode.TRADITIONAL to listOf("Event", "Dress", "Pattern", "Textile", "Jewelry", "Hat"),
        Mode.STREET to listOf("Jeans", "Shoe", "Cap", "Sunglasses", "Jacket", "Denim"),
        Mode.GYM to listOf("Muscle", "Sports", "Shoe", "Fun"),
    )

    fun build(id: String, path: String, mode: Mode, m: Metrics, now: Long = System.currentTimeMillis()): Look {
        val rnd = Random(id.hashCode())
        fun cl(v: Float) = v.coerceIn(0f, 1f)
        val light = cl(1f - abs(m.luma - 0.56f) * 2.1f - m.clipped * 1.8f + (m.contrast - 0.18f))
        val sharp = cl(((log10(max(1f, m.sharp)) - 1.2f) / 1.6f))
        val color = cl(0.45f + m.hueSpread * 0.35f + (0.35f - abs(m.saturation - 0.38f)) * 0.8f)
        val frame = if (m.faces == 0) 0.55f else {
            val ideal = when (mode) {
                Mode.OUTFIT, Mode.CASUAL, Mode.FORMAL, Mode.PARTY, Mode.WEDDING, Mode.TRADITIONAL, Mode.STREET, Mode.GYM -> 0.02f..0.12f
                else -> 0.08f..0.40f
            }
            val sizeOk = if (m.faceArea in ideal) 1f else 1f - min(1f, abs(m.faceArea - if (m.faceArea < ideal.start) ideal.start else ideal.endInclusive) * 6f)
            cl(sizeOk * 0.55f + (1f - m.faceCenterOff * 2.5f) * 0.3f + (1f - min(1f, m.tilt / 35f)) * 0.15f)
        }
        val conf = if (m.faces == 0) cl(0.55f + m.contrast) else cl(0.3f + m.smile * 0.5f + m.eyes * 0.25f)
        val words = styleWords[mode].orEmpty()
        val hits = m.labels.count { l -> words.any { l.contains(it, true) } }
        val style = cl(0.55f + hits * 0.12f + color * 0.15f + m.labels.size * 0.02f)

        fun show(v: Float) = (62 + v * 37 + rnd.nextInt(-1, 2)).roundToInt().coerceIn(62, 99)
        val scores = linkedMapOf(
            Areas.LIGHT to show(light), Areas.SHARP to show(sharp), Areas.COLOR to show(color),
            Areas.FRAME to show(frame), Areas.CONFIDENCE to show(conf), Areas.STYLE to show(style),
        )
        val weights = mapOf(Areas.LIGHT to 1f, Areas.SHARP to 0.7f, Areas.COLOR to 1.1f, Areas.FRAME to 0.9f, Areas.CONFIDENCE to 1.2f, Areas.STYLE to 1.3f)
        val avg = scores.entries.sumOf { (k, v) -> (v * weights.getValue(k)).toDouble() } / weights.values.sum()
        val overall = ((7.0 + (avg - 62) / 37.0 * 2.8) * 10).roundToInt() / 10f

        val weakest = scores.entries.sortedBy { it.value }.take(3).map { it.key }
        val tips = weakest.map { Content.tips.getValue(it)[rnd.nextInt(Content.tips.getValue(it).size)] }.toMutableList()
        if (m.faces == 0 && mode.person) tips.add(0, "We couldn't clearly see a face — make sure you're well lit and in the frame for an even better score.")
        val compliments = Content.compliments.shuffled(rnd).take(3)
        val vibe = Content.vibes.getValue(mode).let { it[rnd.nextInt(it.size)] }
        return Look(id, mode.name, path, now, min(9.8f, max(7.0f, overall)), scores, vibe, compliments, tips,
            m.palette, m.labels.take(8), m.faces, m.smile)
    }
}
