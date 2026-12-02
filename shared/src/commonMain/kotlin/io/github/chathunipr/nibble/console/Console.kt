package io.github.chathunipr.nibble.console

class Console {
    val screen = Screen()
    val controls = Controls()
    private var game: Game = MenuGame()
    private var showingHelp = false

    fun update() {
        if (showingHelp) {
            if (controls.aPressed) {
                showingHelp = false
            } else if (controls.bPressed) {
                game = MenuGame()
                showingHelp = false
            }
            controls.endFrame()
            return
        }

        game.update(controls)

        val current = game
        if (current is MenuGame) {
            current.chosen?.let {
                game = createGame(it)
                showingHelp = true
            }
        } else if (current.exitRequested) {
            game = MenuGame()
        }

        controls.endFrame()
    }

    fun draw() {
        game.draw(screen)
        if (showingHelp) drawHelp(game.title, game.help)
    }

    private fun drawHelp(title: String, lines: List<String>) {
        screen.fillRect(3, 3, 122, 122, 14) // border
        screen.fillRect(4, 4, 120, 120, 0)
        screen.drawTextCentered(title, 10, 4, scale = 2)
        lines.forEachIndexed { i, line -> screen.drawText(line, 10, 28 + i * 8, 13) }
        screen.drawTextCentered("Z START  X MENU", 112, 5)
    }

    private fun createGame(index: Int): Game = when (index) {
        0 -> PongGame()
        1 -> SnakeGame()
        2 -> PuzzleGame()
        else -> CodePuzzleGame()
    }
}