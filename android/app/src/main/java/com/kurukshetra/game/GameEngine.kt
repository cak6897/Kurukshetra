package com.kurukshetra.game

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

enum class Phase { SCENE, CORRECT, WRONG_CHOICE, DEAD, DAY_COMPLETE, VICTORY, FALLEN }

/**
 * The game state machine — v1.1.0 (25 commanders) rules, exactly as specified:
 *
 *  - The player picks ANY of the 25 commanders of Kurukshetra; the arsenal is
 *    that character's own weapon list (every list covers all 8 tactical
 *    categories, so every scene is answerable).
 *  - Weapon options are NEVER shown. The remaining arsenal is presented as
 *    face-down cards; flipping one is a RANDOM DRAW from the character's list.
 *  - Correct draw (the weapon's category answers the scene): the weapon's
 *    COMPLEXITY VALUE in points is awarded (Gandiva 800, Anjalika 1600,
 *    Pashupatastra 2500...) and the weapon is re-added to the arsenal (a
 *    lost weapon returns only by being drawn correctly). The maximum score
 *    belongs to the war's architect alone: every commander's ceiling is
 *    computed from the complexity of the weapons fate can deal them
 *    (GameData.maxPossibleFor).
 *  - Wrong draw: 0 points and the weapon is REMOVED. The player is prompted
 *    to restart the day or continue without it.
 *  - A commander never dies from a first strike — UNLESS the arsenal is empty
 *    (every weapon lost through wrong draws), in which case the wrong draw
 *    is fatal.
 *  - Points are retained for the LIFETIME of the run until all 18 days end
 *    with the player alive; they reset ONLY on completing all 18 days alive
 *    or on death. (Banking/resetting is orchestrated by MainActivity.)
 */
class GameEngine(val warrior: Warrior) {

    var dayIndex by mutableIntStateOf(0)          // 0..17
    var sceneIndex by mutableIntStateOf(0)
    var bankedScore by mutableIntStateOf(0)       // lifetime points carried through the run
    var dayScore by mutableIntStateOf(0)
    var lastDayScore by mutableIntStateOf(0)      // the day's points as banked (day-complete screen)
    var phase by mutableStateOf(Phase.SCENE)
    var lastDrawn by mutableStateOf<Weapon?>(null) // the card the player flipped (revealed)
    var lastWrong by mutableStateOf<Weapon?>(null)
    var correctFlash by mutableStateOf<String?>(null)

    /** The commander's own arsenal — starts complete. */
    val arsenal = mutableStateListOf<Weapon>().apply {
        addAll(warrior.weapons.map { Armory.of(it) })
    }

    val totalScore: Int get() = bankedScore + dayScore
    val maxPossible: Int get() = GameData.maxPossibleFor(warrior)
    val currentDay: Day get() = GameData.days[dayIndex]
    val sceneCount: Int get() = currentDay.scenes.size
    val scene: Scene get() = currentDay.scenes[sceneIndex]

    fun owned(id: String): Boolean = arsenal.any { it.id == id }

    /**
     * Flip a face-down card. The player never chose a named weapon — the
     * card IS the random draw. Correctness is judged by weapon CATEGORY.
     */
    fun draw(weapon: Weapon) {
        if (phase != Phase.SCENE) return
        if (!owned(weapon.id)) return // only cards from the live arsenal can be drawn
        lastDrawn = weapon
        if (weapon.category == scene.required) {
            // +weapon complexity points, and the weapon returns to (or stays in) the arsenal.
            dayScore += weapon.points
            if (!owned(weapon.id)) arsenal.add(weapon)
            correctFlash = scene.lore
            phase = Phase.CORRECT
        } else {
            // 0 points; the weapon is lost.
            arsenal.removeAll { it.id == weapon.id }
            lastWrong = weapon
            phase = if (arsenal.isEmpty()) Phase.DEAD else Phase.WRONG_CHOICE
        }
    }

    /** Continue after a wrong draw — without the lost weapon. */
    fun continueWithoutWeapon() {
        lastWrong = null
        lastDrawn = null
        phase = Phase.SCENE
    }

    /** Acknowledge a correct answer and move to the next scene / day end. */
    fun acknowledgeCorrect() {
        if (phase != Phase.CORRECT) return
        correctFlash = null
        if (sceneIndex + 1 < sceneCount) {
            sceneIndex += 1
            phase = Phase.SCENE
        } else {
            // Bank the day's points and zero dayScore IMMEDIATELY, so
            // totalScore never double-counts the day on the day-complete
            // screen. lastDayScore keeps it for display.
            lastDayScore = dayScore
            bankedScore += dayScore
            dayScore = 0
            val fateDay = warrior.fallsOnDay
            if (fateDay != null && fateDay == dayIndex + 1) {
                // The epic ordains this commander's end on this very day
                // (Bhishma on Day 10, Abhimanyu on Day 13, Karna on Day 17...).
                // The run ends here no matter how full the quiver is.
                phase = Phase.FALLEN
            } else if (dayIndex + 1 < GameData.days.size) {
                phase = Phase.DAY_COMPLETE
            } else {
                phase = Phase.VICTORY
            }
        }
    }

    /** Restart the current day: full arsenal restored, day score forfeited. */
    fun restartDay() {
        dayScore = 0
        sceneIndex = 0
        lastDrawn = null
        lastWrong = null
        correctFlash = null
        restoreFullArsenal()
        phase = Phase.SCENE
    }

    /** Begin the next day with the full arsenal. */
    fun nextDay() {
        dayIndex += 1
        dayScore = 0
        sceneIndex = 0
        lastDrawn = null
        lastWrong = null
        correctFlash = null
        restoreFullArsenal()
        phase = Phase.SCENE
    }

    /** Enter a specific day (0-based) fresh, with the full arsenal.
     *  Clamped to the commander's fate day — a commander can never be
     *  placed beyond the day the epic ordains their end. */
    fun restoreAt(dayIdx: Int) {
        val lastPlayable = warrior.fallsOnDay?.let { it - 1 } ?: (GameData.days.size - 1)
        dayIndex = dayIdx.coerceIn(0, lastPlayable.coerceAtMost(GameData.days.size - 1))
        dayScore = 0
        sceneIndex = 0
        lastDrawn = null
        lastWrong = null
        correctFlash = null
        restoreFullArsenal()
        phase = Phase.SCENE
    }

    /** Wipe lifetime points (death or victory reset). Arsenal is restored on restart. */
    fun resetPoints() {
        bankedScore = 0
        dayScore = 0
        lastDayScore = 0
    }

    // ---------------------------------------------------- mid-run persistence

    /**
     * Serialize the live mid-day state (RunStore): day, scene, scores, and
     * which of the commander's weapons survive. Restorable after process
     * death so the war resumes exactly where the player left it.
     */
    fun snapshot(): String = listOf(
        dayIndex, sceneIndex, dayScore, bankedScore,
        warrior.weapons.joinToString(",") { if (owned(it)) "1" else "0" },
    ).joinToString("|")

    /** Restore a [snapshot]. Returns false (state untouched) if invalid. */
    fun restoreSnapshot(s: String): Boolean {
        val p = s.split("|")
        if (p.size != 5) return false
        val d = p[0].toIntOrNull() ?: return false
        val sc = p[1].toIntOrNull() ?: return false
        val ds = p[2].toIntOrNull() ?: return false
        val bs = p[3].toIntOrNull() ?: return false
        val flags = p[4].split(",")
        if (flags.size != warrior.weapons.size) return false
        if (flags.any { it != "0" && it != "1" }) return false
        if (ds < 0 || bs < 0) return false
        if (d !in 0 until GameData.days.size) return false
        if (warrior.fallsOnDay != null && d + 1 > warrior.fallsOnDay) return false
        if (sc !in 0 until GameData.days[d].scenes.size) return false
        val kept = warrior.weapons.filterIndexed { i, _ -> flags[i] == "1" }
        if (kept.isEmpty()) return false // a disarmed snapshot is not a playable state
        dayIndex = d
        sceneIndex = sc
        dayScore = ds
        bankedScore = bs
        arsenal.clear()
        arsenal.addAll(kept.map { Armory.of(it) })
        lastDrawn = null
        lastWrong = null
        correctFlash = null
        phase = Phase.SCENE
        return true
    }

    private fun restoreFullArsenal() {
        arsenal.clear()
        arsenal.addAll(warrior.weapons.map { Armory.of(it) })
    }
}
