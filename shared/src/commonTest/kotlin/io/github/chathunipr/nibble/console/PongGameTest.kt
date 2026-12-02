package io.github.chathunipr.nibble.console

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class PongGameTest {

    /** Lets the computer play against a paddle that never moves until somebody wins. */
    private fun playUntilSomebodyWins(): PongGame {
        val pong = PongGame()
        val controls = Controls()
        var steps = 0
        while (pong.playerWon == null && steps < 60 * 60 * 10) { // at most ten minutes of game time
            pong.step(controls)
            steps++
        }
        return pong
    }

    @Test
    fun matchEndsWhenSomebodyReachesSevenPoints() {
        val pong = playUntilSomebodyWins()

        // The player never moves, so the computer must be the one that wins
        assertEquals(false, pong.playerWon)
    }

    @Test
    fun finishedMatchWaitsForZ() {
        val pong = playUntilSomebodyWins()
        val screenBefore = Screen().also { pong.draw(it) }.pixels()

        pong.step(Controls(), times = 120) // two seconds with no input

        assertNotNull(pong.playerWon)
        assertEquals(screenBefore, Screen().also { pong.draw(it) }.pixels(), "the game kept running after the match ended")
    }

    @Test
    fun zStartsANewMatch() {
        val pong = playUntilSomebodyWins()

        pong.tap(Controls()) { a = it }

        assertNull(pong.playerWon)
        assertFalse(pong.exitRequested)
    }

    private fun Screen.pixels(): List<Int> =
        (0 until SCREEN_SIZE).flatMap { y -> (0 until SCREEN_SIZE).map { x -> getPixel(x, y) } }
}
