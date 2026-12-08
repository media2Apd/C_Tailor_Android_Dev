package com.cuso.tailor.view.composable

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import com.cuso.tailor.adaptive_screen.LocalAppTokens
import com.cuso.tailor.ui.theme.Primary
import com.cuso.tailor.ui.theme.TextSecondary
import com.cuso.tailor.ui.theme.primary_light
import com.cuso.tailor.ui.theme.sectionBorder
import com.cuso.tailor.ui.theme.whiteBg

data class TabItem(
    val label: String,
    val icon: ImageVector? = null,
    @param:DrawableRes val iconPainter: Int? = null,
    val badge: String? = null
)

@Composable
fun SettingsTabs(
    tabs: List<TabItem>,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    height: Dp? = null,
    containerColor: Color = whiteBg,
    selectedBackgroundColor: Color = primary_light,
    selectedTextColor: Color = Primary,
    unselectedTextColor: Color = TextSecondary,
    selectedIconColor: Color = Primary,
    unselectedIconColor: Color = TextSecondary,
    borderColor: Color = sectionBorder,
    cornerRadius: Dp? = null,
    selectedCornerRadius: Dp? = null
) {
    if (tabs.isEmpty()) return
    val tokens = LocalAppTokens.current

    val effectiveHeight = height ?: tokens.buttonHeight
    val effectiveCornerRadius = cornerRadius ?: (tokens.cardCornerRadius * 0.45f)
    val effectiveSelectedCornerRadius = selectedCornerRadius ?: (tokens.cardCornerRadius * 0.35f)

    val containerPadding = tokens.extraPadding * 0.3f
    val tabSpacing = tokens.extraPadding * 0.3f

    val containerShape = RoundedCornerShape(effectiveCornerRadius)
    val tabShape = RoundedCornerShape(effectiveSelectedCornerRadius)

    val scrollState = rememberScrollState()
    val density = LocalDensity.current

    val tabBounds = remember { mutableStateMapOf<Int, Pair<Int, Int>>() }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(effectiveHeight)
            .clip(containerShape)
            .background(containerColor, containerShape)
    ) {
        val equalTabWidth = (maxWidth - containerPadding * 2 - tabSpacing * (tabs.size - 1)) / tabs.size
        val viewportPx = with(density) { maxWidth.roundToPx() }

        val selectedBounds = tabBounds[selectedIndex]
        LaunchedEffect(selectedIndex, selectedBounds, viewportPx) {
            selectedBounds?.let { (left, width) ->
                val target = left - (viewportPx - width) / 2
                scrollState.animateScrollTo(target.coerceIn(0, scrollState.maxValue))
            }
        }

        Row(
            modifier = Modifier
                .fillMaxHeight()
                .horizontalScroll(scrollState)
                .padding(containerPadding),
            horizontalArrangement = Arrangement.spacedBy(tabSpacing)
        ) {
            tabs.forEachIndexed { index, tab ->
                val isSelected = selectedIndex == index
                val tint = if (isSelected) selectedIconColor else unselectedIconColor

                Row(
                    modifier = Modifier
                        .fillMaxHeight()
                        .widthIn(min = equalTabWidth)
                        .onGloballyPositioned { coordinates ->
                            tabBounds[index] = coordinates.positionInParent().x.toInt() to coordinates.size.width
                        }
                        .clip(tabShape)
                        .background(if (isSelected) selectedBackgroundColor else Color.Transparent, tabShape)
                        .clickable { onTabSelected(index) }
                        .padding(horizontal = tokens.cardPadding * 0.5f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    when {
                        tab.icon != null -> {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label,
                                tint = tint,
                                modifier = Modifier.size(tokens.iconSize)
                            )
                            Spacer(Modifier.width(tokens.extraPadding * 0.4f))
                        }
                        tab.iconPainter != null -> {
                            Icon(
                                painter = painterResource(id = tab.iconPainter),
                                contentDescription = tab.label,
                                tint = tint,
                                modifier = Modifier.size(tokens.iconSize)
                            )
                            Spacer(Modifier.width(tokens.extraPadding * 0.4f))
                        }
                    }

                    Text(
                        text = tab.label,
                        fontSize = tokens.bodySmall,
                        maxLines = 1,
                        softWrap = false,
                        fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal,
                        color = if (isSelected) selectedTextColor else unselectedTextColor
                    )

                    if (tab.badge != null) {
                        Spacer(Modifier.width(tokens.extraPadding * 0.3f))
                        Box(
                            modifier = Modifier
                                .background(
                                    if (isSelected) selectedTextColor else unselectedTextColor,
                                    CircleShape
                                )
                                .padding(horizontal = tokens.extraPadding * 0.45f, vertical = tokens.extraPadding * 0.15f)
                        ) {
                            Text(
                                text = tab.badge,
                                fontSize = tokens.label,
                                color = whiteBg,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}