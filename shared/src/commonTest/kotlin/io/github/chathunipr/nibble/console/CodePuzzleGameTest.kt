package io.github.chathunipr.nibble.console

import io.github.chathunipr.nibble.console.CodePuzzleGame.Companion.END
import io.github.chathunipr.nibble.console.CodePuzzleGame.Companion.FWD
import io.github.chathunipr.nibble.console.CodePuzzleGame.Companion.REPEAT_2
import io.github.chathunipr.nibble.console.CodePuzzleGame.Companion.TURN_LEFT
import io.github.chathunipr.nibble.console.CodePuzzleGame.Companion.TURN_RIGHT
import io.github.chathunipr.nibble.console.CodePuzzleGame.Mode
import kotlin.test.Test
import kotlin.test.assertEquals

/** The instruction for "REPEAT [times]". */
private fun loop(times: Int) = REPEAT_2 + times - 2

/** A working program for each level, in level order. */
private val SOLUTIONS = listOf(
    // FIRST STEPS: walk four tiles to the right
    listOf(loop(4), FWD, END),
    // TURNS: up three, then right three
    listOf(loop(3), FWD, END, TURN_RIGHT, loop(3), FWD, END),
    // LOOPS: up the left edge, then along the top
    listOf(loop(6), FWD, END, TURN_RIGHT, loop(6), FWD, END),
    // STAIRS: one step right, one step up, six times
    listOf(loop(6), FWD, TURN_LEFT, FWD, TURN_RIGHT, END),
    // NESTING: a loop inside a loop walks round the wall
    listOf(loop(4), loop(6), FWD, END, TURN_RIGHT, END),
)

class CodePuzzleGameTest {
    private val controls = Controls()
    private val game = CodePuzzleGame()

    /** Types [program] into the editor using only the arrow keys, like a player would. */
    private fun typeProgram(program: List<Int>) {
        for (op in program) {
            repeat(op) { game.tap(controls) { right = it } }
            game.tap(controls) { down = it }
        }
    }

    private fun runUntilDone() {
        game.tap(controls) { a = it }
        var updates = 0
        while (game.mode == Mode.RUN && updates < 10_000) {
            game.step(controls)
            updates++
        }
    }

    @Test
    fun everyLevelHasASolutionThatFitsItsLineLimit() {
        assertEquals(game.levelCount, SOLUTIONS.size)

        SOLUTIONS.forEachIndexed { index, program ->
            assertEquals(index, game.levelIndex)
            typeProgram(program)
            runUntilDone()
            assertEquals(Mode.SOLVED, game.mode, "level ${index + 1}")
            game.tap(controls) { a = it }
        }

        assertEquals(Mode.FINISHED, game.mode)
    }

    @Test
    fun walkingIntoAWallCrashes() {
        // Level 1 has no walls, but the edge of the map counts as one
        typeProgram(listOf(TURN_LEFT, loop(6), FWD, END))
        runUntilDone()

        assertEquals(Mode.FAILED, game.mode)
        assertEquals("CRASH!", game.message)
    }

    @Test
    fun stoppingShortOfTheGoalFails() {
        typeProgram(listOf(FWD))
        runUntilDone()

        assertEquals(Mode.FAILED, game.mode)
        assertEquals("NO GOAL", game.message)
    }

    @Test
    fun endWithoutRepeatIsRejectedBeforeRunning() {
        typeProgram(listOf(END))
        game.tap(controls) { a = it }

        assertEquals(Mode.EDIT, game.mode)
        assertEquals("BAD LOOP", game.message)
    }

    @Test
    fun failedRunGoesBackToTheEditor() {
        typeProgram(listOf(FWD))
        runUntilDone()
        game.tap(controls) { a = it }

        assertEquals(Mode.EDIT, game.mode)
    }
}
