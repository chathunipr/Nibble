package io.github.chathunipr.nibble.console

class PuzzleGame : Game {
    private companion object {
        const val N = 3
        const val TILE = 36
        const val ORIGIN = (SCREEN_SIZE - N * TILE) / 2
    }

    override var exitRequested = false
    override val title = "SLIDE"
    override val help = listOf(
        "PUT THE TILES IN ORDER",
        "1 TO 8 ROW BY ROW",
        "",
        "PRESS AN ARROW AND A TILE",
        "SLIDES THAT WAY INTO THE",
        "EMPTY SPACE",
        "",
        "GREEN TILES ARE CORRECT",
    )

    private val tiles = IntArray(N * N) // 0 means the empty space
    private var blank = N * N - 1
    private var moves = 0
    private var solved = false

    init {
        shuffle()
    }

    private fun neighbours(i: Int): List<Int> {
        val x = i % N
        val y = i / N
        val result = mutableListOf<Int>()
        if (x > 0) result += i - 1
        if (x < N - 1) result += i + 1
        if (y > 0) result += i - N
        if (y < N - 1) result += i + N
        return result
    }

    private fun swap(target: Int) {
        tiles[blank] = tiles[target]
        tiles[target] = 0
        blank = target
    }

    private fun shuffle() {
        for (i in tiles.indices) tiles[i] = (i + 1) % (N * N)
        blank = N * N - 1

        var previous = -1
        repeat(200) {
            val options = neighbours(blank).filter { it != previous }
            previous = blank
            swap(options.random())
        }
        moves = 0
        solved = false
    }

    private fun isSolved(): Boolean = (0 until N * N - 1).all { tiles[it] == it + 1 }

    override fun update(controls: Controls) {
        if (controls.bPressed) {
            exitRequested = true
            return
        }
        if (solved) {
            if (controls.aPressed) shuffle()
            return
        }

        val x = blank % N
        val y = blank / N
        var target = -1
        // Pressing a direction slides the neighbouring tile that way, into the gap
        if (controls.upPressed && y < N - 1) target = blank + N
        else if (controls.downPressed && y > 0) target = blank - N
        else if (controls.leftPressed && x < N - 1) target = blank + 1
        else if (controls.rightPressed && x > 0) target = blank - 1

        if (target >= 0) {
            swap(target)
            moves++
            solved = isSolved()
        }
    }

    override fun draw(screen: Screen) {
        screen.clear(0)

        for (i in tiles.indices) {
            val value = tiles[i]
            if (value == 0) continue
            val px = ORIGIN + (i % N) * TILE
            val py = ORIGIN + (i / N) * TILE
            val inPlace = value == i + 1
            screen.fillRect(px, py, TILE - 2, TILE - 2, if (inPlace) 6 else 9)
            screen.drawDigit(value, px + 11, py + 7, 12, scale = 4)
        }

        screen.drawText("MOVES $moves", ORIGIN, 119, 14)

        if (solved) {
            screen.fillRect(14, 46, 100, 36, 0)
            screen.drawTextCentered("SOLVED!", 52, 4, scale = 2)
            screen.drawTextCentered("Z SHUFFLE  X MENU", 70, 13)
        }
    }
}