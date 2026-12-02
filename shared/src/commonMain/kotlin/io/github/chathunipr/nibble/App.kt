package io.github.chathunipr.nibble

import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.tooling.preview.Preview
import io.github.chathunipr.nibble.console.Console
import io.github.chathunipr.nibble.console.ConsoleView
import io.github.chathunipr.nibble.console.TouchControls

/** Length of one game update: the console runs at a fixed 60 updates per second. */
private const val STEP_NANOS = 1_000_000_000L / 60

/** Most updates run in one frame, so a long pause does not make the game jump ahead. */
private const val MAX_STEPS_PER_FRAME = 5

@Composable
@Preview
fun App() {
    val machine = remember { Console() }
    val focusRequester = remember { FocusRequester() }
    var frame by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
        var last = 0L
        var accumulated = 0L
        while (true) {
            withFrameNanos { now ->
                if (last == 0L) last = now
                accumulated += now - last
                last = now

                var steps = 0
                while (accumulated >= STEP_NANOS && steps < MAX_STEPS_PER_FRAME) {
                    machine.update()
                    accumulated -= STEP_NANOS
                    steps++
                }
                if (steps == MAX_STEPS_PER_FRAME) accumulated = 0

                machine.draw()
                frame++
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1A1C2C))
            .safeContentPadding(),
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .focusRequester(focusRequester)
                .focusable()
                .onKeyEvent { machine.controls.onKey(it) },
            contentAlignment = Alignment.Center,
        ) {
            ConsoleView(machine.screen, frame)
        }
        TouchControls(machine.controls)
    }
}
