package com.bqsqwad.howdoilook.ui

import android.content.Context
import android.content.Intent
import android.graphics.*
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.bqsqwad.howdoilook.BuildConfig
import com.bqsqwad.howdoilook.R
import com.bqsqwad.howdoilook.data.Look
import java.io.File

/** Draws a 1080×1350 share card and opens the system share sheet. */
object ShareCard {
    fun share(ctx: Context, look: Look, withPhoto: Boolean) {
        val w = 1080; val h = 1350
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.shader = LinearGradient(0f, 0f, w.toFloat(), h.toFloat(), intArrayOf(0xFF1E5BFF.toInt(), 0xFF0B2A8F.toInt(), 0xFF050B24.toInt()), null, Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), p); p.shader = null
        val serif = ResourcesCompat.getFont(ctx, R.font.playfair) ?: Typeface.SERIF
        val sans = ResourcesCompat.getFont(ctx, R.font.poppins_semibold) ?: Typeface.DEFAULT_BOLD
        if (withPhoto) BitmapFactory.decodeFile(look.photo)?.let { ph ->
            val box = RectF(90f, 90f, 990f, 790f)
            val scale = maxOf(box.width() / ph.width, box.height() / ph.height)
            val sw = box.width() / scale; val sh = box.height() / scale
            val src = Rect(((ph.width - sw) / 2).toInt(), ((ph.height - sh) / 2).toInt(), ((ph.width + sw) / 2).toInt(), ((ph.height + sh) / 2).toInt())
            c.save(); c.clipPath(Path().apply { addRoundRect(box, 56f, 56f, Path.Direction.CW) }); c.drawBitmap(ph, src, box, p); c.restore()
        } ?: run { withPhotoFallback(c, ctx) }
        else withPhotoFallback(c, ctx)
        p.color = Color.WHITE; p.typeface = serif; p.textSize = 210f; p.textAlign = Paint.Align.CENTER
        c.drawText(String.format("%.1f", look.overall), w / 2f, 1020f, p)
        p.typeface = sans; p.textSize = 40f; p.color = 0xFF9FD8FF.toInt()
        c.drawText("OUT OF 10 · ${look.modeEnum.title.uppercase()}", w / 2f, 1080f, p)
        p.typeface = serif; p.textSize = 64f; p.color = 0xFFFFC94D.toInt()
        c.drawText(look.vibe, w / 2f, 1170f, p)
        p.typeface = sans; p.textSize = 34f; p.color = Color.WHITE
        c.drawText("How Do I Look? · Rate yours free", w / 2f, 1270f, p)
        val dir = File(ctx.cacheDir, "shared").apply { mkdirs() }
        val f = File(dir, "my_look_${look.id.take(8)}.png")
        f.outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        val uri = FileProvider.getUriForFile(ctx, ctx.packageName + ".files", f)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"; putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "I got ${String.format("%.1f", look.overall)}/10 — \"${look.vibe}\" on How Do I Look? ✨ ${BuildConfig.STORE_URL}")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        ctx.startActivity(Intent.createChooser(send, "Share your look"))
    }

    private fun withPhotoFallback(c: Canvas, ctx: Context) {
        BitmapFactory.decodeResource(ctx.resources, R.drawable.brand_logo)?.let {
            val box = RectF(240f, 120f, 840f, 720f)
            c.save(); c.clipPath(Path().apply { addRoundRect(box, 120f, 120f, Path.Direction.CW) }); c.drawBitmap(it, null, box, null); c.restore()
        }
    }
}
