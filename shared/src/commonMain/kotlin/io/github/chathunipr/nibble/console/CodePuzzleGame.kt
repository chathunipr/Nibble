package io.github.chathunipr.nibble.console

private class Level(
    val name: String,
    val maxLines: Int,
    val startDir: Int, // 0 = up, 1 = right, 2 = down, 3 = left
    val rows: List<String>, // '#' wall, '.' floor, 'S' start, 'G' goal
) {
    val startX = rows.first { 'S' in it }.indexOf('S')
    val startY = rows.indexOfFirst { 'S' in it }

    /** Anything outside the map counts as a wall. */
    fun cell(x: Int, y: Int): Char = rows.getOrNull(y)?.getOrNull(x) ?: '#'
}

private val LEVELS = listOf(
    Level(
        name = "FIRST STEPS",
        maxLines = 5,
        startDir = 1,
        rows = listOf(
            ".......",
            ".......",
            ".......",
            "S...G..",
            ".......",
            ".......",
            ".......",
        ),
    ),
    Level(
        name = "TURNS",
        maxLines = 8,
        startDir = 0,
        rows = listOf(
            ".......",
            "..#....",
            "....G#.",
            "...#...",
            "..#....",
            ".S.....",
            ".......",
        ),
    ),
    Level(
        name = "LOOPS",
        maxLines = 8,
        startDir = 0,
        rows = listOf(
            "......G",
            ".......",
            "..#..#.",
            "...#...",
            "....#..",
            "...#...",
            "S......",
        ),
    ),
    Level(
        name = "STAIRS",
        maxLines = 7,
        startDir = 1,
        rows = listOf(
            "######G",
            "#####..",
            "####..#",
            "###..##",
            "##..###",
            "#..####",
            "S.#####",
        ),
    ),
    Level(
        name = "NESTING",
        maxLines = 7,
        startDir = 1,
        rows = listOf(
            "S......",
            "######.",
            ".#####.",
            "G#####.",
            ".#####.",
            ".#####.",
            ".......",
        ),
    ),
)

class CodePuzzleGame : Game {
    internal companion object {
        private const val GRID = 7
        private const val CELL = 9
        private const val MAP_X = 3
        private const val MAP_Y = 13
        private const val PANEL_X = 70
        private const val PANEL_Y = 13
        private const val PANEL_W = 56
        private const val ROW = 9
        private const val STEP_TICKS = 12 // updates per robot action (60 updates = 1 second)

        // The instruction set. A program line is just one of these numbers.
        const val NOP = 0
        const val FWD = 1
        const val TURN_LEFT = 2
        const val TURN_RIGHT = 3
        const val REPEAT_2 = 4 // REPEAT 2 to REPEAT 6 are the numbers 4 to 8
        const val REPEAT_6 = 8
        const val END = 9
        private const val OP_COUNT = 10

        private val NAMES = listOf(
            "-", "MOVE", "TURN L", "TURN R",
            "REPEAT 2", "REPEAT 3", "REPEAT 4", "REPEAT 5", "REPEAT 6", "END",
        )

        // Direction vectors: 0 = up, 1 = right, 2 = down, 3 = left
        private val DX = intArrayOf(0, 1, 0, -1)
        private val DY = intArrayOf(-1, 0, 1, 0)

        // Where the robot's "nose" dot sits inside its body for each direction
        private val NOSE_X = intArrayOf(3, 5, 3, 1)
        private val NOSE_Y = intArrayOf(1, 3, 5, 3)
    }

    internal enum class Mode { EDIT, RUN, FAILED, SOLVED, FINISHED }

    /** One open REPEAT: where its body starts and how many runs are left. */
    private class LoopFrame(val start: Int, var remaining: Int)

    override var exitRequested = false
        private set
    override val title = "LOOPY"
    override val help = listOf(
        "GUIDE THE ROBOT TO THE",
        "YELLOW GOAL BY WRITING A",
        "SHORT PROGRAM",
        "",
        "UP DOWN  PICK A LINE",
        "LEFT RIGHT  CHANGE IT",
        "Z  RUN THE PROGRAM",
        "",
        "MOVE GOES ONE STEP AHEAD",
        "REPEAT AND END MAKE A LOOP",
    )

    /** How many levels there are. */
    internal val levelCount: Int get() = LEVELS.size

    internal var levelIndex = 0
        private set
    private var level = LEVELS[0]
    private var program = IntArray(8)
    private var cursor = 0
    internal var mode = Mode.EDIT
        private set
    internal var message: String? = null
        private set

    // Robot and interpreter state
    private var rx = 0
    private var ry = 0
    private var dir = 0
    private var pc = 0 // program counter: the next line to look at
    private var ticks = 0
    private var activeLine = -1
    private val loops = ArrayList<LoopFrame>()

    init {
        loadLevel(0)
    }

    private fun loadLevel(index: Int) {
        levelIndex = index
        level = LEVELS[index]
        program = IntArray(8)
        cursor = 0
        resetRobot()
        mode = Mode.EDIT
        message = null
    }

    private fun resetRobot() {
        rx = level.startX
        ry = level.startY
        dir = level.startDir
        pc = 0
        ticks = 0
        activeLine = -1
        loops.clear()
    }

    private fun backToEdit() {
        resetRobot()
        mode = Mode.EDIT
        message = null
    }

    // ---------------------------------------------------------------- update

    override fun update(controls: Controls) {
        when (mode) {
            Mode.EDIT -> updateEdit(controls)
            Mode.RUN -> updateRun(controls)
            Mode.FAILED -> {
                if (controls.aPressed || controls.bPressed) backToEdit()
            }
            Mode.SOLVED -> {
                if (controls.aPressed) {
                    if (levelIndex < LEVELS.lastIndex) loadLevel(levelIndex + 1) else mode = Mode.FINISHED
                } else if (controls.bPressed) {
                    exitRequested = true
                }
            }
            Mode.FINISHED -> {
                if (controls.aPressed) loadLevel(0) else if (controls.bPressed) exitRequested = true
            }
        }
    }

    private fun updateEdit(controls: Controls) {
        val lines = level.maxLines
        if (controls.upPressed) cursor = (cursor + lines - 1) % lines
        if (controls.downPressed) cursor = (cursor + 1) % lines
        if (controls.leftPressed) {
            program[cursor] = (program[cursor] + OP_COUNT - 1) % OP_COUNT
            message = null
        }
        if (controls.rightPressed) {
            program[cursor] = (program[cursor] + 1) % OP_COUNT
            message = null
        }
        if (controls.aPressed) startRun()
        if (controls.bPressed) exitRequested = true
    }

    private fun startRun() {
        if (!isValid()) {
            message = "BAD LOOP"
            return
        }
        resetRobot()
        message = null
        mode = Mode.RUN
    }

    /** Every REPEAT needs a matching END, and no END may come before its REPEAT. */
    private fun isValid(): Boolean {
        var depth = 0
        for (i in 0 until level.maxLines) {
            val op = program[i]
            if (op in REPEAT_2..REPEAT_6) {
                depth++
            } else if (op == END) {
                depth--
                if (depth < 0) return false
            }
        }
        return depth == 0
    }

    private fun updateRun(controls: Controls) {
        if (controls.bPressed) {
            backToEdit()
            return
        }
        ticks += if (controls.a) 3 else 1 // hold Z to fast-forward
        if (ticks >= STEP_TICKS) {
            ticks = 0
            stepProgram()
        }
    }

    // ----------------------------------------------------------- interpreter

    /**
     * Runs the program until one action (FWD, LEFT or RIGHT) has happened.
     * Loop bookkeeping lines (-, REPEAT, END) are handled instantly on the way.
     */
    private fun stepProgram() {
        while (pc < level.maxLines) {
            val op = program[pc]
            when {
                op == NOP -> pc++

                op in REPEAT_2..REPEAT_6 -> {
                    loops.add(LoopFrame(start = pc + 1, remaining = op - 2))
                    pc++
                }

                op == END -> {
                    val frame = loops.last()
                    frame.remaining--
                    if (frame.remaining > 0) {
                        pc = frame.start // go round again
                    } else {
                        loops.removeAt(loops.lastIndex) // loop finished
                        pc++
                    }
                }

                else -> {
                    activeLine = pc
                    pc++
                    perform(op)
                    return
                }
            }
        }
        // The program ended and the robot never reached the goal
        mode = Mode.FAILED
        message = "NO GOAL"
    }

    private fun perform(op: Int) {
        when (op) {
            TURN_LEFT -> dir = (dir + 3) % 4
            TURN_RIGHT -> dir = (dir + 1) % 4
            FWD -> {
                val nx = rx + DX[dir]
                val ny = ry + DY[dir]
                if (level.cell(nx, ny) == '#') {
                    mode = Mode.FAILED
                    message = "CRASH!"
                } else {
                    rx = nx
                    ry = ny
                    if (level.cell(rx, ry) == 'G') mode = Mode.SOLVED
                }
            }
        }
    }

    // ------------------------------------------------------------------ draw

    override fun draw(screen: Screen) {
        screen.clear(0)

        if (mode == Mode.FINISHED) {
            screen.drawTextCentered("ALL CLEAR!", 36, 4, scale = 3)
            screen.drawTextCentered("YOU SOLVED ALL ${LEVELS.size} LEVELS", 66, 12)
            screen.drawTextCentered("Z AGAIN  X MENU", 100, 13)
            return
        }

        screen.drawText("${levelIndex + 1} ${level.name}", 3, 3, 4)
        drawMap(screen)
        drawProgram(screen)
        drawFooter(screen)
    }

    private fun drawMap(screen: Screen) {
        for (y in 0 until GRID) {
            for (x in 0 until GRID) {
                val px = MAP_X + x * CELL
                val py = MAP_Y + y * CELL
                when (level.cell(x, y)) {
                    '#' -> screen.fillRect(px, py, CELL, CELL, 14)
                    'G' -> {
                        screen.fillRect(px, py, CELL - 1, CELL - 1, 15)
                        screen.fillRect(px + 2, py + 2, CELL - 5, CELL - 5, 4)
                    }
                    else -> screen.fillRect(px, py, CELL - 1, CELL - 1, 15)
                }
            }
        }

        // The robot: a body plus a red "nose" showing which way it faces
        val px = MAP_X + rx * CELL
        val py = MAP_Y + ry * CELL
        screen.fillRect(px + 1, py + 1, CELL - 3, CELL - 3, 11)
        screen.fillRect(px + NOSE_X[dir], py + NOSE_Y[dir], 2, 2, 2)
    }

    private fun colorFor(op: Int): Int = when (op) {
        NOP -> 14
        FWD -> 11
        TURN_LEFT, TURN_RIGHT -> 3
        else -> 5 // REPEAT and END
    }

    private fun drawProgram(screen: Screen) {
        val panelH = level.maxLines * ROW + 2
        screen.fillRect(PANEL_X - 1, PANEL_Y - 1, PANEL_W + 2, panelH + 2, 14) // border
        screen.fillRect(PANEL_X, PANEL_Y, PANEL_W, panelH, 0)

        var depth = 0
        for (i in 0 until level.maxLines) {
            val op = program[i]
            if (op == END && depth > 0) depth--

            val rowY = PANEL_Y + 1 + i * ROW
            val editing = mode == Mode.EDIT && i == cursor
            val running = mode != Mode.EDIT && i == activeLine
            if (editing) screen.fillRect(PANEL_X + 1, rowY, PANEL_W - 2, ROW, 9)
            if (running) screen.fillRect(PANEL_X + 1, rowY, PANEL_W - 2, ROW, 6)

            val color = if (editing || running) 12 else colorFor(op)
            if (editing) screen.drawChar('>', PANEL_X + 2, rowY + 2, 4)
            screen.drawText(NAMES[op], PANEL_X + 8 + depth * 4, rowY + 2, color)

            if (op in REPEAT_2..REPEAT_6) depth++
        }
    }

    private fun drawFooter(screen: Screen) {
        screen.drawText("MAX ${level.maxLines} LINES", 3, 80, 14)

        when (mode) {
            Mode.EDIT -> {
                message?.let { screen.drawTextCentered(it, 90, 2, scale = 2) }
                screen.drawTextCentered("UP DOWN TO CHOOSE A LINE", 104, 13)
                screen.drawTextCentered("LEFT RIGHT TO PICK A CODE LINE", 112, 13)
                screen.drawTextCentered("Z RUN  X MENU", 120, 13)
            }
            Mode.RUN -> {
                screen.drawTextCentered("RUNNING", 94, 4, scale = 2)
                screen.drawTextCentered("HOLD Z FAST  X STOP", 112, 13)
            }
            Mode.FAILED -> {
                screen.drawTextCentered(message ?: "FAILED", 94, 2, scale = 2)
                screen.drawTextCentered("Z TRY AGAIN", 112, 13)
            }
            Mode.SOLVED -> {
                screen.drawTextCentered("SOLVED!", 94, 5, scale = 2)
                val next = if (levelIndex < LEVELS.lastIndex) "Z NEXT LEVEL" else "Z FINISH"
                screen.drawTextCentered("$next  X MENU", 112, 13)
            }
            Mode.FINISHED -> {}
        }
    }
}