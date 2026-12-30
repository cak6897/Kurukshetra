package com.kurukshetra.game

import android.content.Context

/**
 * Mid-run persistence: saves the live engine snapshot (day, scene, scores,
 * surviving arsenal) every time the player is looking at a scene, so a
 * process death mid-day resumes EXACTLY where the war left off instead of
 * restarting the day and forfeiting its points.
 */
object RunStore {
    private const val PREFS = "kk_progress" // same file as MainActivity's progress

    private fun prefs(ctx: Context) =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun save(ctx: Context, engine: GameEngine) {
        prefs(ctx).edit()
            .putString("run_snapshot", engine.snapshot())
            .putString("run_warrior", engine.warrior.name)
            .apply()
    }

    fun loadSnapshot(ctx: Context): String? = prefs(ctx).getString("run_snapshot", null)

    fun loadWarrior(ctx: Context): String? = prefs(ctx).getString("run_warrior", null)

    /** The saved run is over (victory / fate) — wipe it. */
    fun clear(ctx: Context) {
        prefs(ctx).edit().remove("run_snapshot").remove("run_warrior").apply()
    }
}
