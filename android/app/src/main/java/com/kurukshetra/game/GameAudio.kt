package com.kurukshetra.game

import android.content.Context
import android.content.SharedPreferences
import android.media.AudioAttributes
import android.media.SoundPool

/**
 * War audio for Kurukshetra.
 *
 * Every sound is ORIGINAL, procedurally synthesized audio (see
 * `tools/gen_sounds.py` in the repository root — the whole library is
 * generated from pure oscillators and noise, from no samples and no
 * third-party material): conch-shell battle call, per-weapon-category
 * strikes, right/wrong feedback, fate stings, and seamless day ambience
 * loops. Nothing here is copyrighted; no attribution is required.
 *
 * Day ambience follows the war's light phases:
 *   Days 1–4 dawn • 5–10 noon • 11–13 dusk • 14–17 twilight • 18 night.
 */
object GameAudio {
    private var pool: SoundPool? = null
    private val sounds = HashMap<String, Int>()
    private var prefs: SharedPreferences? = null
    private var soundOn = true
    private var ambientStream = 0

    fun init(ctx: Context) {
        if (pool != null) return
        prefs = ctx.getSharedPreferences("kk_progress", Context.MODE_PRIVATE)
        soundOn = !prefs!!.getBoolean("sound_off", false)
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        val p = SoundPool.Builder().setMaxStreams(6).setAudioAttributes(attrs).build()
        pool = p
        val names = listOf(
            "snd_conch", "snd_bow", "snd_fire", "snd_water", "snd_wind",
            "snd_serpent", "snd_thunder", "snd_certain", "snd_supreme",
            "snd_correct", "snd_wrong", "snd_death", "snd_victory", "snd_horn",
            "amb_dawn", "amb_noon", "amb_dusk", "amb_twilight", "amb_night",
        )
        val res = R.raw::class.java.fields
        for (n in names) {
            val id = res.firstOrNull { it.name == n }?.getInt(null) ?: continue
            sounds[n] = p.load(ctx, id, 1)
        }
    }

    fun muted(): Boolean = !soundOn

    /** Toggle sound; returns the new muted state. */
    fun toggle(ctx: Context): Boolean {
        soundOn = !soundOn
        if (!soundOn) stopAmbient()
        ctx.getSharedPreferences("kk_progress", Context.MODE_PRIVATE)
            .edit().putBoolean("sound_off", !soundOn).apply()
        return !soundOn
    }

    /** The strike of the weapon the player just drew. */
    fun strike(category: Category) = play(
        when (category) {
            Category.BOW -> "snd_bow"
            Category.FIRE -> "snd_fire"
            Category.WATER -> "snd_water"
            Category.WIND -> "snd_wind"
            Category.SERPENT -> "snd_serpent"
            Category.THUNDER -> "snd_thunder"
            Category.CERTAIN -> "snd_certain"
            Category.SUPREME -> "snd_supreme"
        }
    )

    fun conch() = play("snd_conch", 0.9f)
    fun correct() = play("snd_correct", 0.7f)
    fun wrong() = play("snd_wrong", 0.75f)
    fun death() = play("snd_death", 0.8f)
    fun victory() = play("snd_victory", 0.8f)
    fun fate() = play("snd_horn", 0.75f)
    fun dayWon() = play("snd_horn", 0.7f)

    /** Loop the ambience for a war day, chosen by its light phase. */
    fun ambient(day: Int) {
        stopAmbient()
        val name = when (day) {
            in 1..4 -> "amb_dawn"
            in 5..10 -> "amb_noon"
            in 11..13 -> "amb_dusk"
            in 14..17 -> "amb_twilight"
            else -> "amb_night"
        }
        if (!soundOn) return
        val id = sounds[name] ?: return
        ambientStream = pool?.play(id, 0.45f, 0.45f, 0, -1, 1f) ?: 0
    }

    fun stopAmbient() {
        if (ambientStream != 0) {
            pool?.stop(ambientStream)
            ambientStream = 0
        }
    }

    private fun play(name: String, vol: Float = 1f) {
        if (!soundOn) return
        val id = sounds[name] ?: return
        pool?.play(id, vol, vol, 1, 0, 1f)
    }
}
