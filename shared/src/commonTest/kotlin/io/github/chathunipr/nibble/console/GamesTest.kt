package io.github.chathunipr.nibble.console

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class GamesTest {
    private fun allGames(): List<Game> = listOf(PongGame(), SnakeGame(), PuzzleGame(), CodePuzzleGame())

    @Test
    fun everyGameGoesBackToTheMenuWhenXIsPressed() {
        for (game in allGames()) {
            assertFalse(game.exitRequested, game.title)
            game.tap(Controls()) { b = it }
            assertTrue(game.exitRequested, game.title)
        }
    }

    @Test
    fun everyGameHasAHelpScreen() {
        for (game in allGames()) {
            assertTrue(game.title.isNotBlank())
            assertTrue(game.help.isNotEmpty(), game.title)
        }
    }

    @Test
    fun snakeCannotTurnBackOnItself() {
        val snake = SnakeGame()
        val controls = Controls()
        controls.left = true // the snake starts moving right, so this must be ignored

        snake.step(controls, times = 25) // long enough for one move

        assertFalse(snake.dead)
    }

    @Test
    fun snakeDiesWhenItLeavesTheBoard() {
        val snake = SnakeGame()

        snake.step(Controls(), times = 60 * 10)

        assertTrue(snake.dead)
    }

    @Test
    fun shuffledSlidePuzzleIsAlwaysSolvable() {
        repeat(20) {
            val board = PuzzleGame().board()
            assertEquals((0..8).toList(), board.sorted())

            // On a 3 x 3 board, a position can be solved only if the tiles have an even number of inversions
            val tiles = board.filter { it != 0 }
            val inversions = tiles.indices.sumOf { i -> (i + 1 until tiles.size).count { tiles[i] > tiles[it] } }
            assertEquals(0, inversions % 2, "unsolvable board $board")
        }
    }

    @Test
    fun shuffledSlidePuzzleIsNeverAlreadySolved() {
        val solvedBoard = (1..8).toList() + 0
        repeat(200) {
            val puzzle = PuzzleGame()
            assertTrue(puzzle.board() != solvedBoard)
            assertFalse(puzzle.solved)
        }
    }

    @Test
    fun slidePuzzleCountsOnlyRealMoves() {
        val puzzle = PuzzleGame()
        val before = puzzle.board()

        puzzle.tap(Controls()) { up = it }

        val canMove = before.indexOf(0) / 3 < 2 // only a tile below the gap can slide up
        assertEquals(if (canMove) 1 else 0, puzzle.moves)
        assertEquals(canMove, before != puzzle.board())
    }
}
