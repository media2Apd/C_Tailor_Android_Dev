@file:Suppress("unused")

package com.cuso.tailor.view.composable

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.cuso.tailor.adaptive_screen.LocalAppTokens
import com.cuso.tailor.ui.theme.BorderGray
import com.cuso.tailor.ui.theme.Primary
import com.cuso.tailor.ui.theme.grey_border
import com.cuso.tailor.ui.theme.whiteBg

@Composable
fun MiniSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val tokens = LocalAppTokens.current

    // All sizes follow iconSize: 18dp phone, 20dp medium, 22dp expanded
    val trackHeight = tokens.iconSize
    val trackWidth = trackHeight * (5f / 3f)
    val gap = trackHeight / 9f
    val thumbSize = trackHeight - gap * 2

    // Animate the thumb position and track color
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) trackWidth - thumbSize - gap else gap,
        label = "thumbOffset"
    )
    val trackColor by animateColorAsState(
        targetValue = if (checked) Primary else grey_border,
        label = "trackColor"
    )

    Box(
        modifier = modifier
            .size(width = trackWidth, height = trackHeight)
            .alpha(if (enabled) 1f else 0.5f) // Fades the whole switch when disabled
            .clip(CircleShape)
            .background(trackColor)
            .border(1.dp, if (checked) Primary else BorderGray, CircleShape)
            // Announced as a switch by screen readers
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                onValueChange = onCheckedChange
            ),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(thumbSize)
                .background(whiteBg, CircleShape)
        )
    }
}