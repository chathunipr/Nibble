package io.github.chathunipr.nibble.console

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type

/**
 * One button. A tap that starts and ends between two updates is still seen once, and so is a quick
 * release-and-press of a held button that happens between two updates.
 */
private class Button {
    private var held = false
    private var tapped = false
    private var newPress = false

    val down: Boolean get() = held || tapped
    val pressed: Boolean get() = newPress

    fun set(value: Boolean) {
        if (value && !held) newPress = true // key repeat (down while already held) is not a new press
        held = value
        if (value) tapped = true
    }

    fun endFrame() {
        tapped = false
        newPress = false
    }
}

class Controls {
    private val upButton = Button()
    private val downButton = Button()
    private val leftButton = Button()
    private val rightButton = Button()
    private val aButton = Button()
    private val bButton = Button()

    var up: Boolean
        get() = upButton.down
        set(value) = upButton.set(value)
    var down: Boolean
        get() = downButton.down
        set(value) = downButton.set(value)
    var left: Boolean
        get() = leftButton.down
        set(value) = leftButton.set(value)
    var right: Boolean
        get() = rightButton.down
        set(value) = rightButton.set(value)
    var a: Boolean
        get() = aButton.down
        set(value) = aButton.set(value)
    var b: Boolean
        get() = bButton.down
        set(value) = bButton.set(value)

    val upPressed: Boolean get() = upButton.pressed
    val downPressed: Boolean get() = downButton.pressed
    val leftPressed: Boolean get() = leftButton.pressed
    val rightPressed: Boolean get() = rightButton.pressed
    val aPressed: Boolean get() = aButton.pressed
    val bPressed: Boolean get() = bButton.pressed

    /** Call once after every game update. */
    fun endFrame() {
        upButton.endFrame()
        downButton.endFrame()
        leftButton.endFrame()
        rightButton.endFrame()
        aButton.endFrame()
        bButton.endFrame()
    }

    /** Returns true if the key was one we handle. */
    fun onKey(event: KeyEvent): Boolean {
        val pressed = when (event.type) {
            KeyEventType.KeyDown -> true
            KeyEventType.KeyUp -> false
            else -> return false
        }
        when (event.key) {
            Key.DirectionUp, Key.W -> up = pressed
            Key.DirectionDown, Key.S -> down = pressed
            Key.DirectionLeft, Key.A -> left = pressed
            Key.DirectionRight, Key.D -> right = pressed
            Key.Z, Key.Spacebar -> a = pressed
            Key.X -> b = pressed
            else -> return false
        }
        return true
    }
}