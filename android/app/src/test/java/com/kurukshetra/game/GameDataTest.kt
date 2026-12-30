package com.kurukshetra.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Data-integrity guards: the war's data must never drift out of spec. */
class GameDataTest {

    @Test
    fun `18 days with 432 scenes`() {
        assertEquals(18, GameData.days.size)
        assertEquals(432, GameData.days.sumOf { it.scenes.size })
        assertEquals((1..18).toList(), GameData.days.map { it.day })
    }

    @Test
    fun `25 commanders, 13 Pandava and 12 Kaurava`() {
        assertEquals(25, Warriors.ALL.size)
        assertEquals(13, Warriors.ALL.count { it.army == Army.PANDAVA })
        assertEquals(12, Warriors.ALL.count { it.army == Army.KAURAVA })
    }

    @Test
    fun `every commander's arsenal covers all 8 categories`() {
        val all = Category.values().toSet()
        Warriors.ALL.forEach { w ->
            val cats = w.weapons.map { Armory.of(it).category }.toSet()
            assertEquals("arsenal of ${w.name}", all, cats)
        }
    }

    @Test
    fun `every scene's historic weapon exists and matches the required category`() {
        GameData.days.forEach { day ->
            day.scenes.forEach { scene ->
                val w = Armory.of(scene.historic) // throws if unknown id
                assertEquals("day ${day.day} scene '${scene.opponent}'", scene.required, w.category)
            }
        }
    }

    @Test
    fun `Arjuna alone holds the strict maximum`() {
        val scores = Warriors.ALL.associate { it.name to GameData.maxPossibleFor(it) }
        val arjuna = scores.getValue("Arjuna")
        assertTrue("Arjuna must be strictly first", scores.values.count { it == arjuna } == 1)
        assertTrue(scores.values.all { it <= arjuna })
    }

    @Test
    fun `exactly 10 survivors and every survivor outscores every faller`() {
        val survivors = Warriors.ALL.filter { it.fallsOnDay == null }
        val fallers = Warriors.ALL.filter { it.fallsOnDay != null }
        assertEquals(10, survivors.size)
        val minSurvivor = survivors.minOf { GameData.maxPossibleFor(it) }
        val maxFaller = fallers.maxOf { GameData.maxPossibleFor(it) }
        assertTrue("min survivor $minSurvivor must beat max faller $maxFaller", minSurvivor > maxFaller)
    }

    @Test
    fun `later-fated fallers have higher ceilings`() {
        val byFate = Warriors.ALL.filter { it.fallsOnDay != null }
            .groupBy({ it.fallsOnDay!! }, { GameData.maxPossibleFor(it) })
        val days = byFate.keys.sorted()
        for (i in 1 until days.size) {
            assertTrue(
                "day ${days[i]} fallers must outscore day ${days[i - 1]} fallers",
                byFate.getValue(days[i]).max() > byFate.getValue(days[i - 1]).max(),
            )
        }
    }

    @Test
    fun `all 23 weapons carry a positive complexity value`() {
        assertEquals(23, Armory.ALL.size)
        assertTrue(Armory.ALL.all { it.points in 550..2500 })
    }
}
