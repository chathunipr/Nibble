package io.github.chathunipr.nibble.console

import kotlin.test.Test
import kotlin.test.assertEquals

class ScreenTest {

    @Test
    fun fillRectIsClippedToTheScreen() {
        val screen = Screen()
        screen.fillRect(SCREEN_SIZE - 2, -2, 10, 4, 7)

        assertEquals(7, screen.getPixel(SCREEN_SIZE - 1, 0))
        assertEquals(7, screen.getPixel(SCREEN_SIZE - 2, 1))
        assertEquals(0, screen.getPixel(SCREEN_SIZE - 3, 0))
        assertEquals(0, screen.getPixel(SCREEN_SIZE - 1, 2))
    }

    @Test
    fun clearPaintsEveryPixel() {
        val screen = Screen()
        screen.clear(3)

        assertEquals(3, screen.getPixel(0, 0))
        assertEquals(3, screen.getPixel(SCREEN_SIZE - 1, SCREEN_SIZE - 1))
    }

    @Test
    fun textWidthLeavesNoGapAfterTheLastLetter() {
        assertEquals(11, textWidth("ABC"))
        assertEquals(22, textWidth("ABC", scale = 2))
    }

    @Test
    fun drawCharPaintsTheGlyphAndSpacesDrawNothing() {
        val screen = Screen()
        screen.drawChar('-', 0, 0, 5) // the dash is the middle row of a 3 x 5 glyph
        screen.drawChar(' ', 10, 0, 5)

        assertEquals(listOf(5, 5, 5), (0..2).map { screen.getPixel(it, 2) })
        assertEquals(0, screen.getPixel(1, 0))
        assertEquals(0, screen.getPixel(11, 2))
    }
}
