package io.github.chathunipr.nibble.console

class SnakeGame : Game {
    private companion object {
        const val CELL = 8
        const val GRID = 14 // 14 x 14 cells = 112 x 112 pixels
        const val OFFSET_X = 8 // left margin: leaves room for the border
        const val OFFSET_Y = 12 // top margin: leaves room for the score and the border
        const val BORDER = 1

        const val START_EVERY = 20 // updates per move at the start (60 updates = 1 second)
        const val MIN_EVERY = 10 // the fastest the snake will ever go
        const val FOODS_PER_SPEEDUP = 2 // eat this many to go one step faster
    }

    override var exitRequested = false
        private set
    override val title = "SNAKE"
    override val help = listOf(
        "STEER THE SNAKE WITH THE",
        "ARROWS",
        "",
        "EAT RED FOOD TO GROW",
        "STAY INSIDE THE BORDER",
        "AND AVOID YOUR TAIL",
    )

    private val body = ArrayDeque<Int>() // first element is the head
    private var dirX = 1
    private var dirY = 0
    private var nextX = 1
    private var nextY = 0
    private var food = -1
    internal var score = 0
        private set
    internal var dead = false
        private set
    private var tick = 0

    init {
        reset()
    }

    private fun reset() {
        body.clear()
        val startX = GRID / 2
        val startY = GRID / 2
        body.addLast(startY * GRID + startX)
        body.addLast(startY * GRID + startX - 1)
        body.addLast(startY * GRID + startX - 2)
        dirX = 1
        dirY = 0
        nextX = 1
        nextY = 0
        score = 0
        dead = false
        tick = 0
        placeFood()
    }

    private fun placeFood() {
        val free = (0 until GRID * GRID).filter { it !in body }
        if (free.isEmpty()) {
            food = -1
            dead = true // the snake filled the board
        } else {
            food = free.random()
        }
    }

    private fun turn(x: Int, y: Int) {
        nextX = x
        nextY = y
    }

    override fun update(controls: Controls) {
        if (controls.bPressed) {
            exitRequested = true
            return
        }
        if (dead) {
            if (controls.aPressed) reset()
            return
        }

        // Remember the requested direction, but never allow a 180-degree turn
        when {
            controls.up && dirY == 0 -> turn(0, -1)
            controls.down && dirY == 0 -> turn(0, 1)
            controls.left && dirX == 0 -> turn(-1, 0)
            controls.right && dirX == 0 -> turn(1, 0)
        }

        // The snake starts slow and speeds up a little as you eat
        val moveEvery = (START_EVERY - score / FOODS_PER_SPEEDUP).coerceAtLeast(MIN_EVERY)
        tick++
        if (tick < moveEvery) return
        tick = 0

        dirX = nextX
        dirY = nextY
        val head = body.first()
        val nx = head % GRID + dirX
        val ny = head / GRID + dirY

        if (nx !in 0 until GRID || ny !in 0 until GRID) {
            dead = true // hit the border
            return
        }

        val newHead = ny * GRID + nx
        val eating = newHead == food
        if (!eating) body.removeLast() // the tail moves out of the way
        if (newHead in body) {
            dead = true // hit itself
            return
        }

        body.addFirst(newHead)
        if (eating) {
            score++
            placeFood()
        }
    }

    private fun drawCell(screen: Screen, index: Int, color: Int) {
        screen.fillRect(
            OFFSET_X + (index % GRID) * CELL,
            OFFSET_Y + (index / GRID) * CELL,
            CELL - 1,
            CELL - 1,
            color,
        )
    }

    private fun drawBorder(screen: Screen) {
        val size = GRID * CELL
        val left = OFFSET_X - BORDER
        val top = OFFSET_Y - BORDER
        val outer = size + BORDER * 2
        screen.fillRect(left, top, outer, BORDER, 12) // top
        screen.fillRect(left, OFFSET_Y + size, outer, BORDER, 12) // bottom
        screen.fillRect(left, top, BORDER, outer, 12) // left
        screen.fillRect(OFFSET_X + size, top, BORDER, outer, 12) // right
    }

    override fun draw(screen: Screen) {
        screen.clear(0)
        screen.drawText("SCORE $score", OFFSET_X, 3, 13)

        // Playing field, then its border, then the food and snake on top
        screen.fillRect(OFFSET_X, OFFSET_Y, GRID * CELL, GRID * CELL, 15)
        drawBorder(screen)

        if (food >= 0) drawCell(screen, food, 2)
        body.forEachIndexed { i, c -> drawCell(screen, c, if (i == 0) 5 else 6) }

        if (dead) {
            screen.fillRect(10, 44, 108, 40, 12)
            screen.fillRect(11, 45, 106, 38, 0)
            screen.drawTextCentered("GAME OVER", 50, 2, scale = 2)
            screen.drawTextCentered("SCORE $score", 66, 12)
            screen.drawTextCentered("Z RETRY  X MENU", 74, 14)
        }
    }
}