package com.bqsqwad.howdoilook.data

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

private val Context.store by preferencesDataStore("how_do_i_look")

/** Everything is stored on the device only. No account, no server. */
class Repository(private val context: Context) {
    private object K {
        val looks = stringPreferencesKey("looks")
        val onboarded = booleanPreferencesKey("onboarded")
        val name = stringPreferencesKey("name")
        val premium = booleanPreferencesKey("premium")
        val removeAds = booleanPreferencesKey("remove_ads")
        val credits = intPreferencesKey("report_credits")
        val shares = intPreferencesKey("share_credits")
        val streak = intPreferencesKey("streak")
        val lastDay = longPreferencesKey("last_day")
        val total = intPreferencesKey("ratings_total")
        val styleType = stringPreferencesKey("style_type")
        val undertone = stringPreferencesKey("undertone")
        val reminders = booleanPreferencesKey("reminders")
        val challenge = stringSetPreferencesKey("challenge_days")
        val trials = stringSetPreferencesKey("pro_trials")
        val rated = booleanPreferencesKey("rated")
        val badges = stringSetPreferencesKey("badges")
    }

    val prefs: Flow<Prefs> = context.store.data.map { p ->
        Prefs(
            onboarded = p[K.onboarded] ?: false, name = p[K.name] ?: "",
            premium = p[K.premium] ?: false, removeAds = p[K.removeAds] ?: false,
            reportCredits = p[K.credits] ?: 0, shareCredits = p[K.shares] ?: 0, streak = p[K.streak] ?: 0, lastDay = p[K.lastDay] ?: 0,
            ratingsTotal = p[K.total] ?: 0, styleType = p[K.styleType] ?: "", undertone = p[K.undertone] ?: "",
            reminders = p[K.reminders] ?: true,
            challengeDays = p[K.challenge].orEmpty().mapNotNull { it.toLongOrNull() }.toSet(),
            proTrials = p[K.trials].orEmpty(), rated = p[K.rated] ?: false,
        )
    }
    val looks: Flow<List<Look>> = context.store.data.map { decode(it[K.looks]) }
    val badges: Flow<Set<String>> = context.store.data.map { it[K.badges].orEmpty() }

    private suspend fun edit(block: (androidx.datastore.preferences.core.MutablePreferences) -> Unit) {
        context.store.edit { block(it) }
    }

    suspend fun setOnboarded(name: String) = edit { it[K.onboarded] = true; it[K.name] = name.trim() }
    suspend fun setName(name: String) = edit { it[K.name] = name.trim() }
    suspend fun setPremium() = edit { it[K.premium] = true }
    suspend fun setRemoveAds() = edit { it[K.removeAds] = true }
    suspend fun addCredits(n: Int) = edit { it[K.credits] = (it[K.credits] ?: 0) + n }
    suspend fun addShares(n: Int) = edit { it[K.shares] = (it[K.shares] ?: 0) + n }
    suspend fun setStyleType(id: String) = edit { it[K.styleType] = id; it[K.badges] = it[K.badges].orEmpty() + "quiz" }
    suspend fun setUndertone(id: String) = edit { it[K.undertone] = id; it[K.badges] = it[K.badges].orEmpty() + "palette" }
    suspend fun setReminders(on: Boolean) = edit { it[K.reminders] = on }
    suspend fun setRated() = edit { it[K.rated] = true }
    suspend fun addBadge(id: String) = edit { it[K.badges] = it[K.badges].orEmpty() + id }
    suspend fun useTrial(mode: String) = edit { it[K.trials] = it[K.trials].orEmpty() + mode }
    suspend fun toggleChallenge(day: Long) = edit {
        val s = it[K.challenge].orEmpty()
        it[K.challenge] = if (day.toString() in s) s - day.toString() else s + day.toString()
    }

    /** Saves a new look, updates the daily streak and returns any newly earned badges. */
    suspend fun addLook(look: Look): List<String> {
        var earned = listOf<String>()
        edit { p ->
            val list = listOf(look) + decode(p[K.looks])
            p[K.looks] = encode(list)
            val total = (p[K.total] ?: 0) + 1
            p[K.total] = total
            val today = look.createdAt / 86_400_000L
            val last = p[K.lastDay] ?: 0
            val streak = when (today - last) { 0L -> (p[K.streak] ?: 1).coerceAtLeast(1); 1L -> (p[K.streak] ?: 0) + 1; else -> 1 }
            p[K.streak] = streak; p[K.lastDay] = today
            val have = p[K.badges].orEmpty()
            val now = buildSet {
                add("first"); if (total >= 5) add("five"); if (total >= 20) add("twenty")
                if (look.overall >= 9f) add("nine"); if (streak >= 3) add("streak3"); if (streak >= 7) add("streak7")
                if (list.map { it.mode }.distinct().size >= 5) add("modes5")
            }
            earned = (now - have).toList()
            p[K.badges] = have + now
        }
        return earned
    }

    suspend fun updateLook(id: String, f: (Look) -> Look) = edit { p ->
        p[K.looks] = encode(decode(p[K.looks]).map { if (it.id == id) f(it) else it })
    }

    suspend fun deleteLook(id: String) = edit { p ->
        val list = decode(p[K.looks])
        list.firstOrNull { it.id == id }?.let { File(it.photo).delete() }
        p[K.looks] = encode(list.filterNot { it.id == id })
    }

    suspend fun look(id: String): Look? = looks.first().firstOrNull { it.id == id }

    /** Deletes looks, photos and progress. Purchases are kept so the user never loses them. */
    suspend fun clearAll() {
        File(context.filesDir, "looks").deleteRecursively()
        edit { p ->
            val keep = listOf(K.premium, K.removeAds, K.credits, K.shares).associateWith { p[it] }
            p.clear()
            p[K.onboarded] = true
            (keep[K.premium] as Boolean?)?.let { p[K.premium] = it }
            (keep[K.removeAds] as Boolean?)?.let { p[K.removeAds] = it }
            (keep[K.credits] as Int?)?.let { p[K.credits] = it }
            (keep[K.shares] as Int?)?.let { p[K.shares] = it }
        }
    }

    suspend fun consumeCredit(): Boolean {
        var ok = false
        edit { p -> val c = p[K.credits] ?: 0; if (c > 0) { p[K.credits] = c - 1; ok = true } }
        return ok
    }

    /** Uses one paid share. Returns false when none are left. */
    suspend fun consumeShare(): Boolean {
        var ok = false
        edit { p -> val c = p[K.shares] ?: 0; if (c > 0) { p[K.shares] = c - 1; ok = true } }
        return ok
    }

    companion object {
        fun encode(list: List<Look>): String = JSONArray().apply {
            list.forEach { l ->
                put(JSONObject().apply {
                    put("id", l.id); put("mode", l.mode); put("photo", l.photo); put("at", l.createdAt)
                    put("overall", l.overall.toDouble()); put("vibe", l.vibe)
                    put("scores", JSONObject().apply { l.scores.forEach { (k, v) -> put(k, v) } })
                    put("compliments", JSONArray(l.compliments)); put("tips", JSONArray(l.tips))
                    put("palette", JSONArray(l.palette)); put("labels", JSONArray(l.labels))
                    put("faces", l.faces); put("smile", l.smile.toDouble()); put("fav", l.favorite)
                    put("deep", l.deep); put("note", l.note)
                })
            }
        }.toString()

        fun decode(s: String?): List<Look> = runCatching {
            val a = JSONArray(s ?: return emptyList())
            (0 until a.length()).map { i ->
                val o = a.getJSONObject(i)
                fun arr(k: String) = o.optJSONArray(k) ?: JSONArray()
                val sc = o.getJSONObject("scores")
                Look(
                    o.getString("id"), o.getString("mode"), o.getString("photo"), o.getLong("at"),
                    o.getDouble("overall").toFloat(),
                    sc.keys().asSequence().associateWith { sc.getInt(it) }.let { m -> Areas.all.filter { it in m }.associateWith { m.getValue(it) } },
                    o.getString("vibe"),
                    (0 until arr("compliments").length()).map { arr("compliments").getString(it) },
                    (0 until arr("tips").length()).map { arr("tips").getString(it) },
                    (0 until arr("palette").length()).map { arr("palette").getInt(it) },
                    (0 until arr("labels").length()).map { arr("labels").getString(it) },
                    o.optInt("faces"), o.optDouble("smile", 0.5).toFloat(), o.optBoolean("fav"),
                    o.optBoolean("deep"), o.optString("note"),
                )
            }
        }.getOrDefault(emptyList())
    }
}
