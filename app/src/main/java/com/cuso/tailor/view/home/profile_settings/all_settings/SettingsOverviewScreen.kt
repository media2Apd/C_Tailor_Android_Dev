@file:Suppress("unused", "AssignedValueIsNeverRead", "UnusedVariable")

package com.cuso.tailor.view.home.profile_settings.all_settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cuso.tailor.R
import com.cuso.tailor.adaptive_screen.LocalAppTokens
import com.cuso.tailor.ui.theme.Primary
import com.cuso.tailor.ui.theme.Primary_background
import com.cuso.tailor.ui.theme.TextPrimary
import com.cuso.tailor.ui.theme.TextSecondary
import com.cuso.tailor.ui.theme.background_light_purple
import com.cuso.tailor.ui.theme.grey_border
import com.cuso.tailor.ui.theme.mutedText
import com.cuso.tailor.ui.theme.primary_light
import com.cuso.tailor.ui.theme.sectionBorder
import com.cuso.tailor.ui.theme.title_color
import com.cuso.tailor.ui.theme.whiteBg
import com.cuso.tailor.view.composable.StatusBadge
import com.cuso.tailor.view.composable.StatusBadgeVariant
import com.cuso.tailor.view.composable.TitleBar

@Composable
fun SettingsOverviewScreen(
    onClose: () -> Unit,
    onNavigateToOrganizationSettings: () -> Unit,
    onNavigateToModuleSettings: () -> Unit,
    onNavigateToSubscriptionSettings: () -> Unit
) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Primary_background)
    ) {
        TitleBar(title = "Settings", onClose = onClose)
        HorizontalDivider(color = grey_border)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = tokens.screenPadding, vertical = tokens.screenPadding)
        ) {
            if (tokens.isTablet) {
                // Tablet header matching reference layout
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.4f))
                        .background(primary_light)
                        .padding(horizontal = gap * 0.75f, vertical = gap * 0.35f)
                ) {
                    Text(
                        text = "SYSTEM ADMINISTRATION",
                        fontSize = tokens.label,
                        fontWeight = FontWeight.SemiBold,
                        color = Primary
                    )
                }

                Spacer(Modifier.height(gap * 0.6f))

                Text(
                    text = "Manage organization-wide configurations and settings for individual CUSO modules.",
                    fontSize = tokens.bodySmall,
                    color = TextSecondary
                )

                Spacer(Modifier.height(tokens.screenPadding))

                Text(
                    text = "Settings Overview",
                    fontSize = tokens.h2,
                    fontWeight = FontWeight.SemiBold,
                    color = title_color
                )

                Spacer(Modifier.height(gap * 0.25f))

                Text(
                    text = "Choose the area you want to configure.",
                    fontSize = tokens.caption,
                    color = mutedText
                )

                Spacer(Modifier.height(tokens.screenPadding))

                // Two-column side-by-side cards on tablet
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(tokens.screenPadding)
                ) {
                    SettingsOverviewCard(
                        icon = R.drawable.home,
                        iconBg = background_light_purple,
                        iconTint = Primary,
                        title = "Organization Settings",
                        description = "Configure company-wide information, structure, access and regional preferences used across CUSO.",
                        tagsTitle = "APPLIES ACROSS CUSO",
                        tags = listOf("Organization Profile", "Branches & Locations", "Users & Access", "+ More"),
                        actionText = "Explore Organization Settings →",
                        onClick = onNavigateToOrganizationSettings,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )

                    SettingsOverviewCard(
                        icon = R.drawable.box,
                        iconBg = background_light_purple,
                        iconTint = Primary,
                        title = "Module Settings",
                        description = "Configure rules, preferences and operational behavior for each CUSO module individually.",
                        tagsTitle = "CONFIGURE BY MODULE",
                        tags = listOf("Sales", "Finance", "Inventory", "HR & Payroll", "+ More Modules"),
                        actionText = "Explore Module Settings →",
                        onClick = onNavigateToModuleSettings,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
            } else {
                // Mobile vertical stacked layout
                SettingsOverviewCard(
                    icon = R.drawable.home,
                    iconBg = background_light_purple,
                    iconTint = Primary,
                    title = "Organization Settings",
                    description = "Configure company-wide information, structures, access and regional preferences used across CUSO.",
                    tagsTitle = null,
                    tags = listOf("Organization Profile", "+ More"),
                    actionText = "Explore Organization Settings →",
                    onClick = onNavigateToOrganizationSettings
                )

                Spacer(Modifier.height(gap * 1.4f))

                SettingsOverviewCard(
                    icon = R.drawable.box,
                    iconBg = background_light_purple,
                    iconTint = Primary,
                    title = "Module Settings",
                    description = "Configure rules, preferences and operational behavior for each CUSO module individually.",
                    tagsTitle = null,
                    tags = listOf("Sales", "Finance", "Inventory", "+ More"),
                    actionText = "Explore Module Settings →",
                    onClick = onNavigateToModuleSettings
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SettingsOverviewCard(
    modifier: Modifier = Modifier,
    icon: Int,
    iconBg: Color,
    iconTint: Color,
    title: String,
    description: String,
    tagsTitle: String? = null,
    tags: List<String>,
    actionText: String,
    onClick: () -> Unit
) {
    val tokens = LocalAppTokens.current
    val gap = tokens.extraPadding
    val cardShape = RoundedCornerShape(tokens.cardCornerRadius)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, sectionBorder, cardShape)
            .clip(cardShape)
            .background(whiteBg)
            .clickable { onClick() }
            .padding(tokens.screenPadding)
    ) {
        if (tokens.isTablet) {
            // Tablet card layout matching reference image (icon above title)
            Box(
                modifier = Modifier
                    .size(tokens.fieldHeight)
                    .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.65f))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(icon),
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(tokens.iconSize)
                )
            }

            Spacer(Modifier.height(gap * 1.2f))

            Text(
                text = title,
                fontSize = tokens.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
        } else {
            // Mobile card layout (icon inline with title)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(tokens.fieldHeight)
                        .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.65f))
                        .background(iconBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(icon),
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(tokens.iconSize)
                    )
                }
                Spacer(Modifier.width(gap))
                Text(
                    text = title,
                    fontSize = tokens.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )
            }
        }

        Spacer(Modifier.height(gap))

        Text(
            text = description,
            fontSize = tokens.bodySmall,
            color = TextSecondary
        )

        Spacer(Modifier.height(gap * 1.2f))

        if (!tagsTitle.isNullOrBlank()) {
            Text(
                text = tagsTitle,
                fontSize = tokens.label,
                fontWeight = FontWeight.SemiBold,
                color = mutedText
            )
            Spacer(Modifier.height(gap * 0.6f))
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(gap * 0.7f),
            verticalArrangement = Arrangement.spacedBy(gap * 0.6f)
        ) {
            tags.forEach { tag ->
                StatusBadge(
                    text = tag,
                    variant = StatusBadgeVariant.DEFAULT
                )
            }
        }

        Spacer(Modifier.weight(1f, fill = true))
        Spacer(Modifier.height(tokens.screenPadding))

        Text(
            text = actionText,
            fontSize = tokens.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = Primary
        )
    }
}