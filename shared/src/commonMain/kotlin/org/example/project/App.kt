package org.example.project

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.tooling.preview.Preview
import console.Console
import console.ConsoleView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.ui.graphics.Color
import console.TouchControls

private const val STEP_NANOS = 1_000_000_000L / 60

@Composable
@Preview
fun App() {
    val machine = remember { Console() }
    val focusRequester = remember { FocusRequester() }
    var frame by remember { mutableStateOf(0) }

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
                while (accumulated >= STEP_NANOS && steps < 5) {
                    machine.update()
                    accumulated -= STEP_NANOS
                    steps++
                }
                if (steps == 5) accumulated = 0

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