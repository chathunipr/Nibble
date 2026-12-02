package io.github.chathunipr.nibble.console

/** Runs console updates the same way [Console.update] does. */
internal fun Game.step(controls: Controls, times: Int = 1) {
    repeat(times) {
        update(controls)
        controls.endFrame()
    }
}

/** Presses a button for one update, then releases it for one update. */
internal fun Game.tap(controls: Controls, button: Controls.(Boolean) -> Unit) {
    controls.button(true)
    step(controls)
    controls.button(false)
    step(controls)
}
