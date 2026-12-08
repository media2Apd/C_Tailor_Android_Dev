package com.cuso.tailor.view.composable

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.cuso.tailor.adaptive_screen.LocalAppTokens
import com.cuso.tailor.model.sales.JsonCountry
import com.cuso.tailor.ui.theme.Primary
import com.cuso.tailor.ui.theme.TextLog
import com.cuso.tailor.ui.theme.TextSecondary
import com.cuso.tailor.ui.theme.blackTitle
import com.cuso.tailor.ui.theme.disabledbox
import com.cuso.tailor.ui.theme.grey_border
import com.cuso.tailor.ui.theme.iconMuted
import com.cuso.tailor.ui.theme.light_grey
import com.cuso.tailor.ui.theme.mutedText
import com.cuso.tailor.ui.theme.sectionBorder
import com.cuso.tailor.ui.theme.whiteBg
import com.cuso.tailor.utils.loadJsonFromAssets
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun CountryAndStatePicker(
    selectedCountry: String,
    selectedState: String,
    enabled: Boolean = true,
    onCountryChange: (String) -> Unit,
    onStateChange: (String) -> Unit
) {
    val tokens = LocalAppTokens.current
    val context = LocalContext.current
    var allCountriesData by remember { mutableStateOf(emptyList<JsonCountry>()) }
    val countryList = remember(allCountriesData) { allCountriesData.map { it.name }.sorted() }
    var stateList by remember { mutableStateOf(emptyList<String>()) }

    LaunchedEffect(Unit) {
        loadJsonFromAssets(context, "countries_data.json")?.let {
            allCountriesData = it
        }
    }

    LaunchedEffect(selectedCountry, allCountriesData) {
        val match = allCountriesData.find { it.name == selectedCountry }
        stateList = match?.states?.map { it.name }?.sorted() ?: emptyList()
    }

    Column {
        // Country Picker Label
        Text(
            text = "Country/Region",
            color = if (enabled) TextLog else mutedText,
            fontSize = tokens.bodySmall,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(bottom = tokens.extraPadding * 0.4f)
        )
        SearchableDropdownContents(
            items = countryList,
            selected = selectedCountry,
            placeholder = "Select Country",
            enabled = enabled,
            onSelect = {
                onCountryChange(it)
                onStateChange("")
            }
        )

        Spacer(Modifier.height(tokens.extraPadding))

        // State Picker Label
        Text(
            text = "State/Province",
            color = if (enabled) TextLog else mutedText,
            fontSize = tokens.bodySmall,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(bottom = tokens.extraPadding * 0.4f)
        )
        SearchableDropdownContents(
            items = stateList,
            selected = selectedState,
            placeholder = if (selectedCountry.isEmpty()) "Select Country First" else "Select State",
            enabled = enabled && stateList.isNotEmpty(),
            onSelect = { onStateChange(it) }
        )
    }
}

@Composable
fun SearchableDropdownContents(
    items: List<String>,
    selected: String,
    placeholder: String = "Select",
    enabled: Boolean = true,
    onSelect: (String) -> Unit
) {
    val tokens = LocalAppTokens.current
    var expanded by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }

    val arrowRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        label = "DropdownArrowRotation"
    )

    val filteredItems = remember(searchQuery, items) {
        if (searchQuery.isEmpty()) items
        else items.filter { it.contains(searchQuery, ignoreCase = true) }
    }

    Column {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(tokens.fieldHeight)
                .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.45f))
                .border(
                    width = 1.dp,
                    color = if (enabled) sectionBorder else sectionBorder.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(tokens.cardCornerRadius * 0.45f)
                )
                .background(
                    if (enabled) whiteBg else light_grey,
                    RoundedCornerShape(tokens.cardCornerRadius * 0.45f)
                )
                .clickable(enabled = enabled) { expanded = !expanded }
                .padding(horizontal = tokens.cardPadding * 0.5f),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = selected.ifEmpty { placeholder },
                    color = when {
                        !enabled -> mutedText
                        selected.isEmpty() -> iconMuted
                        else -> TextLog
                    },
                    fontSize = tokens.bodySmall,
                    fontWeight = FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = if (enabled) iconMuted else disabledbox,
                    modifier = Modifier
                        .size(tokens.iconSize)
                        .graphicsLayer { rotationZ = arrowRotation }
                )
            }
        }

        // Dropdown Card Menu
        AnimatedVisibility(visible = expanded && enabled) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = tokens.fieldHeight * 6f),
                shape = RoundedCornerShape(tokens.cardCornerRadius * 0.4f),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                colors = CardDefaults.cardColors(containerColor = whiteBg)
            ) {
                Column {
                    // Search Bar inside dropdown
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = tokens.extraPadding * 0.6f, vertical = tokens.extraPadding * 0.4f)
                            .height(tokens.fieldHeight * 0.85f)
                            .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.35f))
                            .border(1.dp, sectionBorder, RoundedCornerShape(tokens.cardCornerRadius * 0.35f))
                            .background(whiteBg)
                            .padding(horizontal = tokens.extraPadding * 0.6f),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = iconMuted,
                                modifier = Modifier.size(tokens.iconSize)
                            )

                            Spacer(Modifier.width(tokens.extraPadding * 0.5f))

                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = "Search...",
                                        color = mutedText,
                                        fontSize = tokens.bodySmall,
                                        fontWeight = FontWeight.Normal
                                    )
                                }
                                BasicTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    singleLine = true,
                                    textStyle = TextStyle(
                                        color = TextLog,
                                        fontSize = tokens.bodySmall,
                                        fontWeight = FontWeight.Normal
                                    ),
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .focusRequester(focusRequester)
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = grey_border, thickness = 1.dp)

                    // Results Items List
                    LazyColumn {
                        if (filteredItems.isEmpty()) {
                            item {
                                Text(
                                    text = "No results found",
                                    color = mutedText,
                                    fontSize = tokens.bodySmall,
                                    fontWeight = FontWeight.Normal,
                                    modifier = Modifier.padding(tokens.screenPadding)
                                )
                            }
                        } else {
                            items(filteredItems) { item ->
                                val isSelected = item.equals(selected, ignoreCase = true)
                                Text(
                                    text = item,
                                    color = if (isSelected) Primary else blackTitle,
                                    fontSize = tokens.bodySmall,
                                    fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            onSelect(item)
                                            expanded = false
                                            searchQuery = ""
                                        }
                                        .padding(
                                            horizontal = tokens.screenPadding,
                                            vertical = tokens.extraPadding * 0.6f
                                        )
                                )
                                HorizontalDivider(color = grey_border.copy(alpha = 0.5f), thickness = 0.8.dp)
                            }
                        }
                    }
                }
            }
        }

        // Auto Focus Search Input When Opened
        LaunchedEffect(expanded) {
            if (expanded) {
                delay(10.milliseconds)
                focusRequester.requestFocus()
            } else {
                searchQuery = ""
            }
        }
    }
}