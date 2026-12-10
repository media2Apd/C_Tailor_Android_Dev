@file:Suppress("UNUSED_VALUE", "ASSIGNED_VALUE_IS_NEVER_READ", "VariableNeverRead")

package com.cuso.tailor.view.home.finance.finance_core.journal_entry

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cuso.tailor.model.finance.JournalEntryItem
import com.cuso.tailor.ui.theme.BorderGray
import com.cuso.tailor.ui.theme.Primary
import com.cuso.tailor.ui.theme.TextSecondary
import com.cuso.tailor.ui.theme.greenBg
import com.cuso.tailor.ui.theme.greentext
import com.cuso.tailor.ui.theme.orangeBg
import com.cuso.tailor.ui.theme.orangeText
import com.cuso.tailor.ui.theme.title_border
import com.cuso.tailor.view.composable.AppErrorState
import com.cuso.tailor.view.composable.DataCard
import com.cuso.tailor.view.composable.DeleteModel
import com.cuso.tailor.view.composable.FabConfig
import com.cuso.tailor.view.composable.FabScaffold
import com.cuso.tailor.view.composable.FilterDrawer
import com.cuso.tailor.view.composable.FilterOption
import com.cuso.tailor.view.composable.FilterSection
import com.cuso.tailor.view.composable.MenuAction
import com.cuso.tailor.view.composable.PaginatedDataList
import com.cuso.tailor.view.composable.SearchFilterBar
import com.cuso.tailor.view.composable.TitleBar
import com.cuso.tailor.view.composable.rememberFilterDrawerState
import com.cuso.tailor.viewmodel.BranchUiState
import com.cuso.tailor.viewmodel.BranchViewModel
import com.cuso.tailor.viewmodel.DeleteJournalState
import com.cuso.tailor.viewmodel.FinanceViewModel
import kotlinx.coroutines.delay

private val BluePrimary = Primary
private val GreenBg = greenBg
private val GreenText = greentext
private val OrangeBg = orangeBg
private val OrangeText = orangeText

private fun journalStatusColors(status: String): Pair<Color, Color> {
    val isPosted = status.equals("Posted", ignoreCase = true)
    return if (isPosted) GreenBg to GreenText else OrangeBg to OrangeText
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManualJournalEntryScreen(
    onClose: () -> Unit = {},
    financeViewModel: FinanceViewModel = hiltViewModel(),
    branchViewModel: BranchViewModel = hiltViewModel()
) {
    // Drives Create / View / Edit form mode
    var formMode by remember { mutableStateOf<String?>(null) }
    var selectedEntry by remember { mutableStateOf<JournalEntryItem?>(null) }
    var selectedEntryId by remember { mutableStateOf<String?>(null) }
    var deleteTarget by remember { mutableStateOf<JournalEntryItem?>(null) }

    val deleteJournalState by financeViewModel.deleteJournalState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    // Collect Journal Entry paginated state
    val journalPagingState by financeViewModel.journalEntriesPagingState.collectAsStateWithLifecycle()
    val errorMessage by financeViewModel.journalEntriesError.collectAsStateWithLifecycle()
    val branchUiState by branchViewModel.uiState.collectAsStateWithLifecycle()

    var searchQuery by remember { mutableStateOf("") }
    val filterDrawerState = rememberFilterDrawerState()

    // Selected filter values
    var selectedEntryStatuses by remember { mutableStateOf<Set<String>>(emptySet()) }
    var selectedBranches by remember { mutableStateOf<Set<String>>(emptySet()) }
    // Handle delete state feedback
    LaunchedEffect(deleteJournalState) {
        when (val s = deleteJournalState) {
            is DeleteJournalState.Success -> {
                deleteTarget = null
                financeViewModel.resetDeleteJournalState()
                snackbarHostState.showSnackbar(s.message)
            }

            is DeleteJournalState.Error -> {
                deleteTarget = null
                financeViewModel.resetDeleteJournalState()
                snackbarHostState.showSnackbar(s.message)
            }

            else -> {}
        }
    }

    // Initial fetch
    LaunchedEffect(Unit) {
        financeViewModel.fetchJournalEntries()
        branchViewModel.loadBranches()
    }

    val branchOptions = remember(branchUiState) {
        (branchUiState as? BranchUiState.Success)
            ?.branches
            ?.mapNotNull { it.name?.takeIf { name -> name.isNotBlank() } }
            .orEmpty()
    }

    val filterSections = remember(branchOptions, selectedEntryStatuses, selectedBranches) {
        listOf(
            FilterSection(
                title = "Entry Status",
                isMultiSelect = true,
                options = listOf("Draft", "Posted", "Voided").map { label ->
                    FilterOption(
                        id = label.lowercase(),
                        label = label,
                        isSelected = label in selectedEntryStatuses
                    )
                }
            ),
            FilterSection(
                title = "Branch / Cost Center",
                isMultiSelect = true,
                options = branchOptions.map { branchName ->
                    FilterOption(
                        id = branchName,
                        label = branchName,
                        isSelected = branchName in selectedBranches
                    )
                }
            )
        )
    }

    val activeFilterCount = selectedEntryStatuses.size + selectedBranches.size
    // Debounced search that resets pagination and calls API with search query
    LaunchedEffect(searchQuery) {
        delay(400)
        financeViewModel.fetchJournalEntries(search = searchQuery.trim().ifBlank { null })
    }

    // Navigate to form screen if create/view/edit is active
    if (formMode != null) {
        JournalEntryFormScreen(
            mode = formMode!!,
            entryId = selectedEntryId,
            onClose = {
                formMode = null
                selectedEntryId = null
                selectedEntry = null
            },
            onSaved = {
                formMode = null
                selectedEntryId = null
                selectedEntry = null
                financeViewModel.refreshJournalEntries()
            }
        )
        return
    }

    val manualJournalPagingState = remember(
        journalPagingState,
        selectedEntryStatuses,
        selectedBranches
    ) {
        journalPagingState.copy(
            items = journalPagingState.items.filter { entry ->
                val matchesManual = entry.isManual
                val matchesStatus = selectedEntryStatuses.isEmpty() ||
                        selectedEntryStatuses.any { selected ->
                            entry.status.equals(selected, ignoreCase = true) ||
                                    (selected == "Voided" && entry.status.equals(
                                        "Void",
                                        ignoreCase = true
                                    ))
                        }
                // Wire branch field from JournalEntryItem or server-side filter params in FinanceViewModel if available
                val matchesBranch = selectedBranches.isEmpty()

                matchesManual && matchesStatus && matchesBranch
            }
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0)
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(Color.Transparent)
            ) {
                // ── Title bar ──
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TitleBar(title = "Manual Journal Entry", onClose = onClose)
                }

                Column {
                    SearchFilterBar(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it },
                        placeholder = "Search Journals...",
                        filterCount = activeFilterCount,
                        accentColor = BluePrimary,
                        borderColor = BorderGray,
                        textSecondaryColor = TextSecondary,
                        onFilterClick = { filterDrawerState.open() }
                    )
                }
                HorizontalDivider(color = title_border)

                // ── Content ──
                FabScaffold(
                    modifier = Modifier.weight(1f),
                    fab = FabConfig(
                        label = "New Journal",
                        icon = Icons.Default.Add,
                        onClick = {
                            selectedEntry = null
                            selectedEntryId = null
                            formMode = "create"
                        }
                    )
                ) {
                    when {
                        errorMessage != null && manualJournalPagingState.items.isEmpty() && !manualJournalPagingState.isInitialLoading -> {
                            AppErrorState(
                                title = "Failed to load manual journal entry",
                                message = "Something went wrong. Please check your connection and try again.",
                                onRetry = {
                                    financeViewModel.fetchJournalEntries(
                                        search = searchQuery.trim().ifBlank { null })
                                }
                            )
                        }

                        !manualJournalPagingState.isInitialLoading && manualJournalPagingState.items.isEmpty() -> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("No journal entries found", color = TextSecondary)
                            }
                        }

                        else -> {
                            PaginatedDataList(
                                state = manualJournalPagingState,
                                onLoadMore = { financeViewModel.loadMoreJournalEntries() },
                                modifier = Modifier.fillMaxSize()
                            ) { entry ->
                                val (badgeBg, badgeFg) = journalStatusColors(entry.status)
                                val isDraft = entry.status.equals("Draft", ignoreCase = true)

                                val cardActions = buildList {
                                    add(
                                        MenuAction(
                                            label = "View",
                                            icon = Icons.Default.Visibility,
                                            onClick = {
                                                selectedEntry = entry
                                                selectedEntryId = entry.id
                                                formMode = "view"
                                            }
                                        )
                                    )
                                    if (isDraft) {
                                        add(
                                            MenuAction(
                                                label = "Edit",
                                                icon = Icons.Default.Edit,
                                                onClick = {
                                                    selectedEntry = entry
                                                    selectedEntryId = entry.id
                                                    formMode = "edit"
                                                }
                                            )
                                        )
                                        add(
                                            MenuAction(
                                                label = "Delete",
                                                icon = Icons.Default.Delete,
                                                tint = Color(0xFFDC2626),
                                                textColor = Color(0xFFDC2626),
                                                onClick = { deleteTarget = entry }
                                            )
                                        )
                                    }
                                }

                                DataCard(
                                    item = entry,
                                    title = entry.entryNumber,
                                    titleColor = Color(0xFF111827),
                                    subtitle = "${entry.primaryAccountName}   •   Code: ${entry.primaryAccountCode}   •   Type: ${entry.primaryAccountType}",
                                    topBadgeText = entry.status,
                                    topBadgeTextColor = badgeFg,
                                    topBadgeBgColor = badgeBg,
                                    topBadgeInline = true,
                                    actions = cardActions,
                                    onClick = {
                                        selectedEntry = entry
                                        selectedEntryId = entry.id
                                        formMode = if (isDraft) "edit" else "view"
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Reusable FilterDrawer overlay above FabScaffold
            FilterDrawer(
                state = filterDrawerState,
                title = "Filter Journals",
                sections = filterSections,
                onApply = { updatedSections ->
                    selectedEntryStatuses = updatedSections
                        .firstOrNull { it.title == "Entry Status" }
                        ?.options?.filter { it.isSelected }?.map { it.label }?.toSet()
                        ?: emptySet()
                    selectedBranches = updatedSections
                        .firstOrNull { it.title == "Branch / Cost Center" }
                        ?.options?.filter { it.isSelected }?.map { it.label }?.toSet()
                        ?: emptySet()
                },
                onClearAll = {
                    selectedEntryStatuses = emptySet()
                    selectedBranches = emptySet()
                }
            )
        }

        // Delete confirmation dialog
        deleteTarget?.let { entry ->
            DeleteModel(
                title = "Delete Journal Entry",
                message = "Are you sure you want to delete \"${entry.entryNumber}\"? This action cannot be undone.",
                onDismiss = {
                    deleteTarget = null
                },
                onDelete = {
                    financeViewModel.deleteJournalEntry(entry.id)
                    deleteTarget = null
                }
            )
        }
    }
}