@file:Suppress("AssignedValueIsNeverRead")
package com.cuso.tailor.view.home.finance.funds.bankAccounts


import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.cuso.tailor.adaptive_screen.LocalAppTokens
import com.cuso.tailor.model.finance.BankAccountItemDto
import com.cuso.tailor.ui.theme.*
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cuso.tailor.utils.PagingUiState
import com.cuso.tailor.utils.formatCurrency
import com.cuso.tailor.view.composable.*
import com.cuso.tailor.viewmodel.BranchUiState
import com.cuso.tailor.viewmodel.BranchViewModel
import com.cuso.tailor.viewmodel.FinanceViewModel
import java.util.Locale

@Composable
fun BankAccountsListScreen(
    viewModel: FinanceViewModel,
    onBack: () -> Unit,
    onNavigateToCreate: () -> Unit,
    onNavigateToDetail: (String) -> Unit,
    branchViewModel: BranchViewModel = hiltViewModel()
) {
    val tokens = LocalAppTokens.current
    val context = LocalContext.current

    val bankAccountsPagingState by viewModel.bankAccountsPagingState.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val branchUiState by branchViewModel.uiState.collectAsStateWithLifecycle()

    var searchQuery by remember { mutableStateOf("") }
    val filterDrawerState = rememberFilterDrawerState()

    // Selected filter values
    var selectedAccountStatuses by remember { mutableStateOf<Set<String>>(emptySet()) }
    var selectedAccountTypes by remember { mutableStateOf<Set<String>>(emptySet()) }
    var selectedBranches by remember { mutableStateOf<Set<String>>(emptySet()) }

    var accountToArchive by remember { mutableStateOf<BankAccountItemDto?>(null) }

    LaunchedEffect(Unit) {
        viewModel.fetchBankAccounts()
        branchViewModel.loadBranches()
    }

    val branchOptions = remember(branchUiState) {
        (branchUiState as? BranchUiState.Success)
            ?.branches
            ?.mapNotNull { it.name?.takeIf { name -> name.isNotBlank() } }
            .orEmpty()
    }

    val filterSections = remember(
        branchOptions,
        selectedAccountStatuses,
        selectedAccountTypes,
        selectedBranches
    ) {
        listOf(
            FilterSection(
                title = "Account Status",
                isMultiSelect = true,
                options = listOf("Active", "Inactive", "Closed").map { label ->
                    FilterOption(
                        id = label.lowercase(),
                        label = label,
                        isSelected = label in selectedAccountStatuses
                    )
                }
            ),
            FilterSection(
                title = "Account Type",
                isMultiSelect = true,
                options = listOf(
                    "Checking",
                    "Savings",
                    "Cash Drawer",
                    "Credit Card",
                    "Treasury"
                ).map { label ->
                    FilterOption(
                        id = label.lowercase().replace(" ", "_"),
                        label = label,
                        isSelected = label in selectedAccountTypes
                    )
                }
            ),
            FilterSection(
                title = "Branch Jurisdiction",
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

    val activeFilterCount = selectedAccountStatuses.size +
            selectedAccountTypes.size +
            selectedBranches.size

    val filteredAccounts = remember(
        bankAccountsPagingState.items,
        selectedAccountStatuses,
        selectedAccountTypes,
        selectedBranches
    ) {
        bankAccountsPagingState.items.filter { item ->
            val matchesStatus = selectedAccountStatuses.isEmpty() ||
                    selectedAccountStatuses.any { it.equals(item.status, ignoreCase = true) }

            val matchesType = selectedAccountTypes.isEmpty() ||
                    selectedAccountTypes.any { selected ->
                        item.accountType.equals(selected, ignoreCase = true) ||
                                item.accountType.replace("_", " ")
                                    .equals(selected, ignoreCase = true)
                    }

            // Wire branch field from BankAccountItemDto or server-side filter params in FinanceViewModel if available
            val matchesBranch = selectedBranches.isEmpty()

            matchesStatus && matchesType && matchesBranch
        }
    }

    val displayPagingState = remember(bankAccountsPagingState, filteredAccounts) {
        PagingUiState(
            items = filteredAccounts,
            isInitialLoading = bankAccountsPagingState.isInitialLoading,
            isLoadingMore = bankAccountsPagingState.isLoadingMore,
            canLoadMore = bankAccountsPagingState.canLoadMore
        )
    }

    // Reusable Archive Confirmation Dialog
    if (accountToArchive != null) {
        ArchiveBankAccountDialog(
            account = accountToArchive!!,
            viewModel = viewModel,
            onDismiss = { accountToArchive = null },
            onArchiveSuccess = {
                accountToArchive = null
                viewModel.fetchBankAccounts()
            }
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        FabScaffold(
            modifier = Modifier.fillMaxSize(),
            fab = FabConfig(
                label = "Add Bank Account",
                icon = Icons.Default.Add,
                onClick = onNavigateToCreate
            )
        ) {
            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                topBar = {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        TitleBar(title = "Bank Accounts", onClose = onBack)
                    }
                }
            ) { padding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                ) {
                    // Reusable Search and Filter Bar with badge
                    SearchFilterBar(
                        query = searchQuery,
                        onQueryChange = {
                            searchQuery = it
                            viewModel.fetchBankAccounts(it.trim().ifBlank { null })
                        },
                        placeholder = "Search bank accounts...",
                        filterCount = activeFilterCount,
                        accentColor = Primary,
                        borderColor = grey_border,
                        textSecondaryColor = mutedText,
                        onFilterClick = { filterDrawerState.open() }
                    )

                    when {
                        errorMessage != null && displayPagingState.items.isEmpty() && !displayPagingState.isInitialLoading -> {
                            // AppErrorState with dynamic message and retry callback
                            AppErrorState(
                                title = "Failed to load bank accounts",
                                message = errorMessage?.ifBlank { "Something went wrong. Please check your connection and try again." }
                                    ?: "Something went wrong. Please check your connection and try again.",
                                onRetry = {
                                    viewModel.fetchBankAccounts(
                                        searchQuery.trim().ifBlank { null })
                                }
                            )
                        }

                        !displayPagingState.isInitialLoading && displayPagingState.items.isEmpty() -> {
                            // Empty state placeholder
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (searchQuery.isNotBlank()) "No matching bank accounts found" else "No bank accounts found",
                                    fontSize = tokens.bodyMedium,
                                    color = mutedText
                                )
                            }
                        }

                        else -> {
                            PaginatedDataList(
                                state = displayPagingState,
                                onLoadMore = { viewModel.loadMoreBankAccounts() },
                                modifier = Modifier.fillMaxSize()
                            ) { item ->
                                val isActive = item.status.equals("Active", ignoreCase = true)
                                val maskedNum = item.accountNumberMasked.ifBlank {
                                    if (item.accountNumber.length > 4) "****" + item.accountNumber.takeLast(
                                        4
                                    ) else item.accountNumber
                                }

                                // Reusing generic DataCard component
                                DataCard(
                                    item = item,
                                    title = item.accountDisplayName.ifBlank { item.bankName },
                                    titleColor = if (item.isDefault) Primary else TitleColor,
                                    titleFontWeight = if (item.isDefault) FontWeight.SemiBold else FontWeight.Medium,
                                    subtitle = item.bankName,
                                    topBadgeText = if (isActive) "Active" else "Inactive",
                                    topBadgeBgColor = if (isActive) greenBg else redBg,
                                    topBadgeTextColor = if (isActive) greentext else redText,
                                    topBadgeInline = true,
                                    showActionsInHeader = false,
                                    actions = listOf(
                                        MenuAction(
                                            "View Details",
                                            onClick = { onNavigateToDetail(item.id) }),
                                        MenuAction(
                                            "Edit Account",
                                            onClick = { onNavigateToDetail(item.id) }),
                                        MenuAction(
                                            label = "Set as Default",
                                            enabled = !item.isDefault,
                                            textColor = if (item.isDefault) mutedText else TitleColor,
                                            onClick = {
                                                viewModel.setBankAccountAsDefault(item.id) { msg ->
                                                    Toast.makeText(context, msg, Toast.LENGTH_SHORT)
                                                        .show()
                                                }
                                            }
                                        ),
                                        MenuAction(
                                            "Archive Account",
                                            textColor = redText,
                                            onClick = { accountToArchive = item })
                                    ),
                                    onClick = { onNavigateToDetail(item.id) },
                                    content = {
                                        Column(modifier = Modifier.fillMaxWidth()) {
                                            // Account Number Row
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "ACCOUNT NUMBER",
                                                    fontSize = tokens.label,
                                                    fontWeight = FontWeight.Medium,
                                                    color = mutedText
                                                )
                                                Text(
                                                    text = maskedNum,
                                                    fontSize = tokens.bodySmall,
                                                    fontWeight = FontWeight.Medium,
                                                    color = TitleColor
                                                )
                                            }

                                            Spacer(Modifier.height(tokens.extraPadding * 0.4f))

                                            // Last Synced Status Line
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Outlined.Sync,
                                                    contentDescription = null,
                                                    tint = mutedText,
                                                    modifier = Modifier.size(tokens.iconSize * 0.75f)
                                                )
                                                Spacer(Modifier.width(4.dp))
                                                Text(
                                                    text = "Last synced recently",
                                                    fontSize = tokens.label,
                                                    color = mutedText
                                                )
                                            }

                                            Spacer(Modifier.height(tokens.extraPadding * 0.8f))

                                            // Balance & Type Container
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(tokens.cardCornerRadius * 0.5f))
                                                    .background(Primary_background)
                                                    .padding(tokens.cardPadding * 0.6f)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Column {
                                                        Text(
                                                            text = "CURRENT BALANCE",
                                                            fontSize = tokens.label,
                                                            color = mutedText
                                                        )
                                                        Spacer(Modifier.height(tokens.extraPadding * 0.2f))
                                                        Text(
                                                            text = "${formatCurrency()}${
                                                                String.format(
                                                                    Locale.US,
                                                                    "%,.2f",
                                                                    item.chartOfAccountId?.openingBalance ?: 0.0
                                                                )
                                                            }",
                                                            fontSize = tokens.bodyMedium,
                                                            fontWeight = FontWeight.Medium,
                                                            color = TitleColor
                                                        )
                                                    }

                                                    Column(horizontalAlignment = Alignment.End) {
                                                        Text(
                                                            text = "TYPE",
                                                            fontSize = tokens.label,
                                                            color = mutedText
                                                        )
                                                        Spacer(Modifier.height(tokens.extraPadding * 0.2f))
                                                        Box(
                                                            modifier = Modifier
                                                                .clip(RoundedCornerShape(6.dp))
                                                                .background(primary_light)
                                                                .border(
                                                                    1.dp,
                                                                    light_blue_border,
                                                                    RoundedCornerShape(6.dp)
                                                                )
                                                                .padding(
                                                                    horizontal = 8.dp,
                                                                    vertical = 2.dp
                                                                )
                                                        ) {
                                                            Text(
                                                                text = item.accountType,
                                                                fontSize = tokens.label,
                                                                color = Primary,
                                                                fontWeight = FontWeight.Medium
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Reusable FilterDrawer overlay above FabScaffold
            FilterDrawer(
                state = filterDrawerState,
                title = "Filter Accounts",
                sections = filterSections,
                onApply = { updatedSections ->
                    selectedAccountStatuses = updatedSections
                        .firstOrNull { it.title == "Account Status" }
                        ?.options?.filter { it.isSelected }?.map { it.label }?.toSet()
                        ?: emptySet()
                    selectedAccountTypes = updatedSections
                        .firstOrNull { it.title == "Account Type" }
                        ?.options?.filter { it.isSelected }?.map { it.label }?.toSet()
                        ?: emptySet()
                    selectedBranches = updatedSections
                        .firstOrNull { it.title == "Branch Jurisdiction" }
                        ?.options?.filter { it.isSelected }?.map { it.label }?.toSet()
                        ?: emptySet()
                },
                onClearAll = {
                    selectedAccountStatuses = emptySet()
                    selectedAccountTypes = emptySet()
                    selectedBranches = emptySet()
                }
            )
        }
    }

/**
 * Reusable Confirmation Dialog for Archiving Bank Accounts
 */
@Composable
fun ArchiveBankAccountDialog(
    account: BankAccountItemDto,
    viewModel: FinanceViewModel,
    onDismiss: () -> Unit,
    onArchiveSuccess: () -> Unit
) {
    val tokens = LocalAppTokens.current
    val context = LocalContext.current
    val isSubmitting by viewModel.isSubmitting.collectAsState()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .wrapContentHeight(),
            shape = RoundedCornerShape(tokens.cardCornerRadius),
            colors = CardDefaults.cardColors(containerColor = whiteBg),
            border = BorderStroke(1.dp, BorderGray)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(tokens.cardPadding)
            ) {
                Text(
                    text = "Archive Bank Account",
                    fontSize = tokens.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = TitleColor
                )

                Spacer(Modifier.height(tokens.extraPadding * 0.8f))

                Text(
                    text = "Are you sure you want to archive this account? Accounts with posted general ledger entries cannot be purged.",
                    fontSize = tokens.bodySmall,
                    color = TextSecondary,
                    lineHeight = 18.sp
                )

                Spacer(Modifier.height(tokens.extraPadding * 1.5f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.height(tokens.buttonHeight * 0.9f),
                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.4f),
                        border = BorderStroke(1.dp, BorderGray),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = whiteBg)
                    ) {
                        Text(
                            text = "Cancel",
                            color = TitleColor,
                            fontSize = tokens.bodySmall,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Spacer(Modifier.width(tokens.extraPadding * 0.8f))

                    Button(
                        onClick = {
                            viewModel.archiveBankAccount(account.id) { successMsg ->
                                Toast.makeText(context, successMsg, Toast.LENGTH_SHORT).show()
                                onArchiveSuccess()
                            }
                        },
                        enabled = !isSubmitting,
                        modifier = Modifier.height(tokens.buttonHeight * 0.9f),
                        shape = RoundedCornerShape(tokens.cardCornerRadius * 0.4f),
                        colors = ButtonDefaults.buttonColors(containerColor = redText)
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(tokens.iconSize)
                            )
                        } else {
                            Text(
                                text = "Archive",
                                color = Color.White,
                                fontSize = tokens.bodySmall,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}