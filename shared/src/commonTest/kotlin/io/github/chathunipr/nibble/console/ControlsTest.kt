package io.github.chathunipr.nibble.console

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ControlsTest {

    @Test
    fun heldButtonIsPressedOnlyOnTheFirstUpdate() {
        val controls = Controls()
        controls.a = true

        assertTrue(controls.aPressed)
        controls.endFrame()
        assertTrue(controls.a)
        assertFalse(controls.aPressed)
    }

    @Test
    fun shortTapBetweenTwoUpdatesIsStillSeen() {
        val controls = Controls()
        controls.up = true
        controls.up = false

        assertTrue(controls.up)
        assertTrue(controls.upPressed)
        controls.endFrame()
        assertFalse(controls.up)
        assertFalse(controls.upPressed)
    }

    @Test
    fun releasingAndPressingAgainCountsAsANewPress() {
        val controls = Controls()
        controls.b = true
        controls.endFrame()
        controls.b = false
        controls.endFrame()
        controls.b = true

        assertTrue(controls.bPressed)
    }
}
