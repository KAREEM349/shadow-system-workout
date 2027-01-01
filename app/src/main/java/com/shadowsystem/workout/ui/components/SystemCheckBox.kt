package com.shadowsystem.workout.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.shadowsystem.workout.ui.theme.ShadowBackground
import com.shadowsystem.workout.ui.theme.SystemGreen

@Composable
fun SystemCheckBox(
    checked: Boolean,
    accentColor: Color,
    onToggle: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (checked) SystemGreen else Color.Transparent)
            .border(
                width = 2.dp,
                color = if (checked) SystemGreen else accentColor,
                shape = RoundedCornerShape(8.dp)
            )
            .clickable { onToggle() },
        contentAlignment = Alignment.Center
    ) {
        if (checked) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "تم",
                tint = ShadowBackground,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
