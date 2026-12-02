package io.github.chathunipr.nibble.console

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class MenuGameTest {

    @Test
    fun nothingIsChosenUntilZIsPressed() {
        val menu = MenuGame()
        val controls = Controls()
        menu.tap(controls) { down = it }

        assertNull(menu.chosen)
        menu.tap(controls) { a = it }
        assertEquals(1, menu.chosen)
    }

    @Test
    fun selectionWrapsAroundFromTheTop() {
        val menu = MenuGame()
        val controls = Controls()
        menu.tap(controls) { up = it }
        menu.tap(controls) { a = it }

        assertEquals(3, menu.chosen)
    }
}
