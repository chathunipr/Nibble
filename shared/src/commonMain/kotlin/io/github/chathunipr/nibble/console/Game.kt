package io.github.chathunipr.nibble.console

interface Game {
    /** Name and instructions shown on the how-to-play panel before the game starts. */
    val title: String get() = ""
    val help: List<String> get() = emptyList()

    /** A game sets this to true when it wants to go back to the menu. */
    val exitRequested: Boolean get() = false

    fun update(controls: Controls)
    fun draw(screen: Screen)
}