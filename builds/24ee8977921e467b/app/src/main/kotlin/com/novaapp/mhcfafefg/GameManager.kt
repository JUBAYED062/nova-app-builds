package com.novaapp.mhcfafefg

import android.content.Context
import android.content.SharedPreferences
import android.media.AudioManager
import android.media.ToneGenerator

object GameManager {
    private const val PREF_NAME = "nova_game_zone_prefs"
    private const val KEY_COINS = "user_coins"
    private const val KEY_SOUND = "sound_enabled"
    private var prefs: SharedPreferences? = null
    private var toneGen: ToneGenerator? = null

    fun init(context: Context) {
        if (prefs == null) {
            prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            try {
                toneGen = ToneGenerator(AudioManager.STREAM_MUSIC, 80)
            } catch (_: Exception) {}
        }
    }

    fun getCoins(): Int = prefs?.getInt(KEY_COINS, 150) ?: 150

    fun addCoins(amount: Int): Int {
        val current = getCoins() + amount
        prefs?.edit()?.putInt(KEY_COINS, current)?.apply()
        return current
    }

    fun getHighScore(gameKey: String): Int = prefs?.getInt("high_$gameKey", 0) ?: 0

    fun saveHighScore(gameKey: String, score: Int): Boolean {
        val current = getHighScore(gameKey)
        if (score > current) {
            prefs?.edit()?.putInt("high_$gameKey", score)?.apply()
            return true
        }
        return false
    }

    fun isSoundOn(): Boolean = prefs?.getBoolean(KEY_SOUND, true) ?: true

    fun toggleSound(): Boolean {
        val current = !isSoundOn()
        prefs?.edit()?.putBoolean(KEY_SOUND, current)?.apply()
        return current
    }

    fun playBeep(type: Int = ToneGenerator.TONE_PROP_BEEP) {
        if (isSoundOn()) {
            try {
                toneGen?.startTone(type, 80)
            } catch (_: Exception) {}
        }
    }
}