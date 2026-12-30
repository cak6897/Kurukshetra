package com.kurukshetra.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Engine rules: the v1.1.0 contract, exactly as specified. */
class GameEngineTest {

    private fun correctWeapon(e: GameEngine): Weapon =
        e.arsenal.first { it.category == e.scene.required }

    private fun playSceneCorrectly(e: GameEngine) {
        e.draw(correctWeapon(e))
        assertEquals(Phase.CORRECT, e.phase)
        e.acknowledgeCorrect()
    }

    @Test
    fun `correct draw awards the weapon's complexity and re-arms it`() {
        val e = GameEngine(Warriors.of("Arjuna"))
        val w = correctWeapon(e)
        val before = e.dayScore
        val sizeBefore = e.arsenal.size
        e.draw(w)
        assertEquals(Phase.CORRECT, e.phase)
        assertEquals(before + w.points, e.dayScore)
        assertEquals(sizeBefore, e.arsenal.size) // re-armed (already owned)
    }

    @Test
    fun `wrong draw removes the weapon and offers restart or continue`() {
        val e = GameEngine(Warriors.of("Arjuna"))
        val wrong = e.arsenal.first { it.category != e.scene.required }
        val size = e.arsenal.size
        e.draw(wrong)
        assertEquals(Phase.WRONG_CHOICE, e.phase)
        assertEquals(0, e.dayScore) // no points for a wrong draw
        assertEquals(size - 1, e.arsenal.size)
        assertFalse(e.owned(wrong.id))
        e.continueWithoutWeapon()
        assertEquals(Phase.SCENE, e.phase)
    }

    @Test
    fun `draw rejects a weapon outside the arsenal`() {
        val e = GameEngine(Warriors.of("Arjuna"))
        val removed = e.arsenal.first { it.category != e.scene.required }
        e.draw(removed)
        e.continueWithoutWeapon()
        val size = e.arsenal.size
        e.draw(removed)
        assertEquals(Phase.SCENE, e.phase)
        assertEquals(size, e.arsenal.size)
        assertEquals(0, e.dayScore)
    }

    @Test
    fun `acknowledge correct requires the correct phase`() {
        val e = GameEngine(Warriors.of("Arjuna"))
        e.acknowledgeCorrect()
        assertEquals(Phase.SCENE, e.phase)
        assertEquals(0, e.sceneIndex)
        assertEquals(0, e.totalScore)
    }

    @Test
    fun `a commander never dies while any weapon remains`() {
        val e = GameEngine(Warriors.of("Arjuna"))
        // Lose weapons one by one while a wrong draw is available.
        while (e.phase == Phase.SCENE && e.arsenal.size > 1) {
            val wrong = e.arsenal.firstOrNull { it.category != e.scene.required }
            if (wrong == null) {
                // All remaining weapons answer this scene — advance until one doesn't.
                playSceneCorrectly(e)
            } else {
                e.draw(wrong)
                assertEquals(Phase.WRONG_CHOICE, e.phase)
                e.continueWithoutWeapon()
            }
        }
        // Now the fatal wrong draw (or the correct card until one appears).
        while (e.phase == Phase.SCENE) {
            val wrong = e.arsenal.firstOrNull { it.category != e.scene.required }
            if (wrong != null) {
                e.draw(wrong)
                assertEquals(Phase.DEAD, e.phase)
                return
            }
            playSceneCorrectly(e)
        }
        org.junit.Assert.fail("never reached DEAD")
    }

    @Test
    fun `day complete banks the day and never double-counts`() {
        val e = GameEngine(Warriors.of("Arjuna"))
        repeat(e.sceneCount - 1) { playSceneCorrectly(e) }
        e.draw(correctWeapon(e)) // last scene of day 1
        val afterDraw = e.totalScore
        e.acknowledgeCorrect()
        assertEquals(Phase.DAY_COMPLETE, e.phase)
        // banked + dayScore must equal the score at the moment of the draw —
        // the day's points are counted exactly once.
        assertEquals(afterDraw, e.totalScore)
        assertEquals(afterDraw, e.bankedScore)
        assertEquals(0, e.dayScore)
        assertEquals(afterDraw, e.lastDayScore) // the day's points, kept for display
    }

    @Test
    fun `fate day ends the run regardless of the quiver`() {
        val e = GameEngine(Warriors.of("Bhishma")) // falls on day 10
        e.restoreAt(9) // day 10
        repeat(e.sceneCount - 1) { playSceneCorrectly(e) }
        playSceneCorrectly(e)
        assertEquals(Phase.FALLEN, e.phase)
        assertTrue(e.totalScore > 0)
    }

    @Test
    fun `surviving all 18 days is victory`() {
        val e = GameEngine(Warriors.of("Arjuna"))
        e.restoreAt(17) // day 18
        repeat(e.sceneCount) { playSceneCorrectly(e) }
        assertEquals(Phase.VICTORY, e.phase)
        assertEquals(0, e.dayScore)
        assertEquals(e.totalScore, e.bankedScore)
    }

    @Test
    fun `restart day restores the full arsenal and forfeits the day`() {
        val e = GameEngine(Warriors.of("Arjuna"))
        playSceneCorrectly(e)
        val full = e.warrior.weapons.size
        e.draw(e.arsenal.first { it.category != e.scene.required })
        e.restartDay()
        assertEquals(Phase.SCENE, e.phase)
        assertEquals(0, e.sceneIndex)
        assertEquals(0, e.dayScore)
        assertEquals(full, e.arsenal.size)
    }

    @Test
    fun `snapshot and restore round-trip mid-day state`() {
        val e = GameEngine(Warriors.of("Arjuna"))
        playSceneCorrectly(e)
        e.draw(e.arsenal.first { it.category != e.scene.required })
        e.continueWithoutWeapon()
        val snap = e.snapshot()

        val fresh = GameEngine(Warriors.of("Arjuna"))
        assertTrue(fresh.restoreSnapshot(snap))
        assertEquals(e.dayIndex, fresh.dayIndex)
        assertEquals(e.sceneIndex, fresh.sceneIndex)
        assertEquals(e.dayScore, fresh.dayScore)
        assertEquals(e.arsenal.size, fresh.arsenal.size)
        assertEquals(Phase.SCENE, fresh.phase)
    }

    @Test
    fun `restore rejects corrupt or disarmed snapshots`() {
        val e = GameEngine(Warriors.of("Arjuna"))
        assertFalse(e.restoreSnapshot("garbage"))
        assertFalse(e.restoreSnapshot("1|2|x|4|1,1,1,1,1,1,1,1,1,1"))
        val allLost = "0|0|0|0|" + "0,".repeat(e.warrior.weapons.size).trimEnd(',')
        assertFalse(e.restoreSnapshot(allLost))
        val flags = "1,".repeat(e.warrior.weapons.size).trimEnd(',')
        assertFalse(e.restoreSnapshot("0|0|-1|0|$flags"))
        assertFalse(e.restoreSnapshot("0|0|0|-1|$flags"))
        assertFalse(e.restoreSnapshot("99|0|0|0|$flags"))
        assertFalse(e.restoreSnapshot("0|99|0|0|$flags"))
        val invalidFlags = List(e.warrior.weapons.size) { "1" }.toMutableList()
        invalidFlags[0] = "2"
        assertFalse(e.restoreSnapshot("0|0|0|0|" + invalidFlags.joinToString(",")))
    }

    @Test
    fun `maxPossible matches the warrior's computed ceiling`() {
        Warriors.ALL.forEach { w ->
            assertEquals(GameData.maxPossibleFor(w), GameEngine(w).maxPossible)
        }
    }
}
