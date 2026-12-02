package io.github.chathunipr.nibble.console

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size

@Composable
fun ConsoleView(screen: Screen, frame: Int, modifier: Modifier = Modifier) {
    Canvas(modifier.aspectRatio(1f)) {
        @Suppress("UNUSED_EXPRESSION")
        frame // reading it makes the canvas redraw each new frame

        val cell = size.width / SCREEN_SIZE
        drawRect(PALETTE[0]) // colour 0 is the background, so it needs no further drawing

        for (y in 0 until SCREEN_SIZE) {
            var x = 0
            while (x < SCREEN_SIZE) {
                val color = screen.getPixel(x, y)
                var end = x + 1
                while (end < SCREEN_SIZE && screen.getPixel(end, y) == color) end++
                if (color != 0) {
                    drawRect(
                        color = PALETTE[color],
                        topLeft = Offset(x * cell, y * cell),
                        size = Size((end - x) * cell + 0.5f, cell + 0.5f),
                    )
                }
                x = end
            }
        }
    }
}