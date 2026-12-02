package io.github.chathunipr.nibble.console

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.BoxWithConstraints

/** A button that reports true while a finger or mouse button is held down on it. */
@Composable
private fun HoldButton(label: String, onHold: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    var pressed by remember { mutableStateOf(false) }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (pressed) Color(0xFF3B5DC9) else Color(0xFF333C57))
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown()
                    pressed = true
                    onHold(true)
                    waitForUpOrCancellation()
                    pressed = false
                    onHold(false)
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Text(label, color = Color.White, fontSize = 22.sp)
    }
}

@Composable
fun TouchControls(controls: Controls, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier.fillMaxWidth().padding(12.dp)) {
        // 5 buttons + the gap between X and Z (16dp) + a guaranteed gap between the groups (32dp)
        val key = ((maxWidth - 16.dp - 32.dp) / 5).coerceIn(40.dp, 60.dp)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Direction pad
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                HoldButton("^", { controls.up = it }, Modifier.size(key))
                Row {
                    HoldButton("<", { controls.left = it }, Modifier.size(key))
                    Spacer(Modifier.size(key))
                    HoldButton(">", { controls.right = it }, Modifier.size(key))
                }
                HoldButton("v", { controls.down = it }, Modifier.size(key))
            }

            // Action buttons: X goes back to the menu, Z selects or runs
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                HoldButton("X", { controls.b = it }, Modifier.size(key))
                HoldButton("Z", { controls.a = it }, Modifier.size(key))
            }
        }
    }
}