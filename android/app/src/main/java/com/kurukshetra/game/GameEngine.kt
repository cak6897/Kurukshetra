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
        phase = Phase.SCENE
    }

    /** Acknowledge a correct answer and move to the next scene / day end. */
    fun acknowledgeCorrect() {
        correctFlash = null
        if (sceneIndex + 1 < sceneCount) {
            sceneIndex += 1
            phase = Phase.SCENE
        } else {
            bankedScore += dayScore
            val fateDay = warrior.fallsOnDay
            if (fateDay != null && fateDay == dayIndex + 1) {
                // The epic ordains this commander's end on this very day
                // (Bhishma on Day 10, Abhimanyu on Day 13, Karna on Day 17...).
                // The run ends here no matter how full the quiver is.
                dayScore = 0
                phase = Phase.FALLEN
            } else if (dayIndex + 1 < GameData.days.size) {
                phase = Phase.DAY_COMPLETE
            } else {
                dayScore = 0 // avoid double-counting in totalScore on the victory screen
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

    /** Enter a specific day (0-based) fresh, with the full arsenal. */
    fun restoreAt(dayIdx: Int) {
        dayIndex = dayIdx.coerceIn(0, GameData.days.size - 1)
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
    }

    private fun restoreFullArsenal() {
        arsenal.clear()
        arsenal.addAll(warrior.weapons.map { Armory.of(it) })
    }
}
