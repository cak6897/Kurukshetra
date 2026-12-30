package com.kurukshetra.game

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

enum class Phase { SCENE, CORRECT, WRONG_CHOICE, DEAD, DAY_COMPLETE, VICTORY }

/**
 * The game state machine. Rules implemented exactly as specified:
 *  - Player starts the campaign with Arjuna's FULL arsenal.
 *  - Correct weapon: +1000 points; the weapon is re-added to the arsenal
 *    (so a weapon lost earlier is recovered only by using it correctly).
 *  - Wrong weapon: 0 points; the weapon is REMOVED from the arsenal. The
 *    player is prompted to restart the day or continue without it.
 *  - Arjuna never dies from a first strike — UNLESS the arsenal is empty
 *    (all weapons lost through wrong choices), in which case the wrong
 *    choice is fatal and the day must be restarted.
 */
class GameEngine {

    var dayIndex by mutableIntStateOf(0)          // 0..17
    var sceneIndex by mutableIntStateOf(0)
    var bankedScore by mutableIntStateOf(0)       // completed days
    var dayScore by mutableIntStateOf(0)
    var phase by mutableStateOf(Phase.SCENE)
    var lastWrong by mutableStateOf<Weapon?>(null)
    var correctFlash by mutableStateOf<String?>(null)

    val arsenal = mutableStateListOf<Weapon>().apply { addAll(Arsenal.ALL) }

    val totalScore: Int get() = bankedScore + dayScore
    val currentDay: Day get() = GameData.days[dayIndex]
    val sceneCount: Int get() = currentDay.scenes.size
    val scene: Scene get() = currentDay.scenes[sceneIndex]

    init {
        restoreFullArsenal()
    }

    private fun restoreFullArsenal() {
        arsenal.clear()
        arsenal.addAll(Arsenal.ALL)
    }

    fun owned(id: WeaponId): Boolean = arsenal.any { it.id == id }

    fun choose(weapon: Weapon) {
        if (phase != Phase.SCENE) return
        if (weapon.id == scene.answer) {
            // +1000 and the weapon returns to (or stays in) the arsenal.
            dayScore += 1000
            if (!owned(weapon.id)) arsenal.add(weapon)
            correctFlash = scene.lore
            phase = Phase.CORRECT
        } else {
            // 0 points; the weapon is lost.
            arsenal.removeAll { it.id == weapon.id }
            if (arsenal.isEmpty()) {
                // Disarmed: the opponent's first strike now finds no answer.
                lastWrong = weapon
                phase = Phase.DEAD
            } else {
                lastWrong = weapon
                phase = Phase.WRONG_CHOICE
            }
        }
    }

    /** Continue after a wrong choice — without the lost weapon. */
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
            if (dayIndex + 1 < GameData.days.size) {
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
        lastWrong = null
        correctFlash = null
        restoreFullArsenal()
        phase = Phase.SCENE
    }
}
