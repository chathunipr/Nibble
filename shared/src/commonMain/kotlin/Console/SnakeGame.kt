package console

class SnakeGame : Game {
    private companion object {
        const val CELL = 8
        const val GRID = SCREEN_SIZE / CELL
        const val MOVE_EVERY = 8 // updates between moves (60 updates per second)
    }

    override var exitRequested = false

    private val body = ArrayDeque<Int>() // first element is the head
    private var dirX = 1
    private var dirY = 0
    private var nextX = 1
    private var nextY = 0
    private var food = -1
    private var score = 0
    private var dead = false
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
        if (controls.up && dirY == 0) { nextX = 0; nextY = -1 }
        else if (controls.down && dirY == 0) { nextX = 0; nextY = 1 }
        else if (controls.left && dirX == 0) { nextX = -1; nextY = 0 }
        else if (controls.right && dirX == 0) { nextX = 1; nextY = 0 }

        tick++
        if (tick < MOVE_EVERY) return
        tick = 0

        dirX = nextX
        dirY = nextY
        val head = body.first()
        val nx = head % GRID + dirX
        val ny = head / GRID + dirY

        if (nx !in 0 until GRID || ny !in 0 until GRID) {
            dead = true // hit a wall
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

    private fun cell(screen: Screen, index: Int, color: Int) {
        screen.fillRect((index % GRID) * CELL, (index / GRID) * CELL, CELL - 1, CELL - 1, color)
    }

    override fun draw(screen: Screen) {
        screen.clear(0)
        screen.drawNumber(score, 4, 4, 15, scale = 3) // big faint score behind the snake

        if (food >= 0) cell(screen, food, 2)
        body.forEachIndexed { i, c -> cell(screen, c, if (i == 0) 5 else 6) }

        if (dead) {
            screen.fillRect(10, 44, 108, 40, 0)
            screen.drawTextCentered("GAME OVER", 50, 2, scale = 2)
            screen.drawTextCentered("SCORE $score", 66, 12)
            screen.drawTextCentered("Z RETRY  X MENU", 74, 14)
        }
    }
}