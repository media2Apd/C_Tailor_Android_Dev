package com.cuso.tailor.view.composable

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.*
import androidx.compose.material3.SecondaryScrollableTabRow
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.cuso.tailor.adaptive_screen.LocalAppTokens
import com.cuso.tailor.ui.theme.*

/**
 * Clean, enterprise-grade reusable Underline Tab Row.
 *
 * @param tabs List of tab title strings
 * @param selectedIndex Currently selected tab index
 * @param onTabSelected Callback invoked when a tab is clicked
 * @param indicatorHeight Height of the bottom underline indicator (default 2.5.dp)
 * @param isScrollable True for scrollable tabs, false for equal-width fixed tabs
 * @param trailingContent Optional trailing composable rendered next to each tab title
 */
@Composable
fun AppUnderlineTabRow(
    tabs: List<String>,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    isScrollable: Boolean = false,
    indicatorHeight: Dp = 2.5.dp,
    trailingContent: (@Composable (index: Int, isSelected: Boolean) -> Unit)? = null
) {
    val tokens = LocalAppTokens.current

    val tabContent: @Composable () -> Unit = {
        tabs.forEachIndexed { index, title ->
            val isSelected = selectedIndex == index
            Tab(
                selected = isSelected,
                onClick = { onTabSelected(index) },
                text = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = title,
                            fontSize = tokens.bodySmall,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (isSelected) Primary else close_color,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )

                        // Render optional trailing action (e.g., dropdown menu icon)
                        if (trailingContent != null) {
                            Spacer(Modifier.width(4.dp))
                            trailingContent(index, isSelected)
                        }
                    }
                }
            )
        }
    }

    if (isScrollable) {
        SecondaryScrollableTabRow(
            selectedTabIndex = selectedIndex,
            edgePadding = tokens.screenPadding,
            containerColor = whiteBg,
            contentColor = Primary,
            indicator = {
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(selectedIndex),
                    color = Primary,
                    height = indicatorHeight
                )
            },
            divider = {
                HorizontalDivider(color = dividerColor)
            },
            modifier = modifier,
            tabs = tabContent
        )
    } else {
        SecondaryTabRow(
            selectedTabIndex = selectedIndex,
            containerColor = whiteBg,
            contentColor = Primary,
            indicator = {
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(selectedIndex),
                    color = Primary,
                    height = indicatorHeight
                )
            },
            divider = {
                HorizontalDivider(color = dividerColor)
            },
            modifier = modifier,
            tabs = tabContent
        )
    }
}