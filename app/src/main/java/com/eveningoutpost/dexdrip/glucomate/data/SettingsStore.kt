package com.eveningoutpost.dexdrip.glucomate.data

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.eveningoutpost.dexdrip.glucomate.data.model.TimeProfile
import com.eveningoutpost.dexdrip.glucomate.data.model.UserSettings

/**
 * Single source of truth for loading/saving [UserSettings].
 *
 * Extracted from GlucoMateViewModel so that BACKGROUND components (the glucose receiver,
 * the correction notification) read the EXACT same ICR/ISF/target/DIA the UI uses. If two
 * code paths parsed prefs independently they could drift, and a correction shown on the
 * notification could differ from the one shown in-app — unacceptable for a dosing aid.
 *
 * ENCRYPTION (review finding #1): insulin parameters (ICR/ISF/target) are health data, so
 * they are stored in [EncryptedSharedPreferences] (Keystore-backed). Existing plaintext
 * prefs are migrated once on first encrypted access — copied across, then the old file is
 * cleared. If the secure store is unavailable on a device, we fall back to plaintext rather
 * than lose the user's settings, and retry encryption next launch.
 */
object SettingsStore {
    /** Legacy plaintext prefs file name (pre-encryption). Migrated from, then cleared. */
    const val PREFS = "glucomate_settings"
    private const val ENCRYPTED_PREFS = "glucomate_settings_enc"
    private const val TAG = "SettingsStore"

    @Volatile private var cached: SharedPreferences? = null

    fun prefs(context: Context): SharedPreferences {
        cached?.let { return it }
        synchronized(this) {
            cached?.let { return it }
            val app = context.applicationContext
            val store = try {
                val master = MasterKey.Builder(app).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build()
                val enc = EncryptedSharedPreferences.create(
                    app, ENCRYPTED_PREFS, master,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
                )
                migrateFromPlaintext(app, enc)
                enc
            } catch (e: Exception) {
                // Keystore unavailable (rare OEM issue) — keep settings working in plaintext.
                Log.e(TAG, "Encrypted settings unavailable; using plaintext, will retry next launch", e)
                app.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            }
            cached = store
            return store
        }
    }

    /** Copy any existing plaintext settings into the encrypted store once, then clear them. */
    private fun migrateFromPlaintext(context: Context, enc: SharedPreferences) {
        val old = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val all = old.all
        if (all.isEmpty()) return
        // Don't clobber values already in the encrypted store (idempotent / re-entrant safe).
        if (enc.all.isNotEmpty()) { old.edit().clear().apply(); return }
        val editor = enc.edit()
        for ((k, v) in all) {
            when (v) {
                is Float -> editor.putFloat(k, v)
                is Boolean -> editor.putBoolean(k, v)
                is Int -> editor.putInt(k, v)
                is Long -> editor.putLong(k, v)
                is String -> editor.putString(k, v)
                is Set<*> -> @Suppress("UNCHECKED_CAST") editor.putStringSet(k, v as Set<String>)
            }
        }
        editor.apply()
        // Only clear the plaintext copy after the encrypted writes are committed.
        old.edit().clear().apply()
        Log.i(TAG, "Migrated ${all.size} settings entries to encrypted store")
    }

    fun load(context: Context): UserSettings = load(prefs(context))

    fun load(prefs: SharedPreferences): UserSettings {
        val base = UserSettings(
            icr = prefs.getFloat("icr", 10f).toDouble(),
            isf = prefs.getFloat("isf", 2.8f).toDouble(),
            targetBG = prefs.getFloat("targetBG", 6.0f).toDouble(),
            diaHours = prefs.getFloat("diaHours", 4.0f).toDouble(),
            maxBolus = prefs.getFloat("maxBolus", 25f).toDouble(),
            maxCorrection = prefs.getFloat("maxCorrection", 10f).toDouble(),
            syncToXdrip = prefs.getBoolean("syncToXdrip", true),
            profilesEnabled = prefs.getBoolean("profilesEnabled", false),
        )
        val profilesJson = prefs.getString("profiles", null)
        val profiles = if (profilesJson != null) {
            try {
                val arr = org.json.JSONArray(profilesJson)
                (0 until arr.length()).map { i ->
                    val obj = arr.getJSONObject(i)
                    TimeProfile(
                        name = obj.getString("name"),
                        startHour = obj.getInt("startHour"),
                        icr = obj.getDouble("icr"),
                        isf = obj.getDouble("isf"),
                    )
                }
            } catch (_: Exception) { UserSettings.defaultProfiles() }
        } else { UserSettings.defaultProfiles() }
        return base.copy(profiles = profiles)
    }

    fun save(prefs: SharedPreferences, s: UserSettings) {
        val profilesArr = org.json.JSONArray()
        s.profiles.forEach { p ->
            profilesArr.put(org.json.JSONObject().apply {
                put("name", p.name); put("startHour", p.startHour)
                put("icr", p.icr); put("isf", p.isf)
            })
        }
        prefs.edit()
            .putFloat("icr", s.icr.toFloat()).putFloat("isf", s.isf.toFloat())
            .putFloat("targetBG", s.targetBG.toFloat()).putFloat("diaHours", s.diaHours.toFloat())
            .putFloat("maxBolus", s.maxBolus.toFloat()).putFloat("maxCorrection", s.maxCorrection.toFloat())
            .putBoolean("syncToXdrip", s.syncToXdrip)
            .putBoolean("profilesEnabled", s.profilesEnabled)
            .putString("profiles", profilesArr.toString())
            .apply()
    }
}
