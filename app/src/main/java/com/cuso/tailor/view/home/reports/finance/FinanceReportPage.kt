@file:Suppress("unused")

package com.cuso.tailor.view.home.reports.finance

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Star
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.cuso.tailor.view.composable.FilterOption
import com.cuso.tailor.view.composable.FilterSection
import com.cuso.tailor.view.composable.FilterSectionType
import com.cuso.tailor.view.home.reports.ReportCategory
import com.cuso.tailor.view.home.reports.ReportItem
import com.cuso.tailor.view.home.reports.ReportsScreenTemplate

@Composable
fun FinanceReportsScreen(
    onClose: () -> Unit,
    onBreadCrumbClick: () -> Unit = {},
    onReportClick: (ReportItem) -> Unit = {}
) {
    // Categories and reports configured exactly matching the web dashboard
    val categories = remember {
        listOf(
            // Category 1: GST Reports (8 Reports)
            ReportCategory(
                id = "gst_reports",
                title = "GST Reports",
                reports = listOf(
                    ReportItem(
                        id = "reports_fin_gstr1",
                        title = "GSTR-1 Sales Report",
                        description = "Detailed report of outward supplies, including taxable sales, exempt supplies, and GST tax details.",
                        isFavorite = true
                    ),
                    ReportItem(
                        id = "reports_fin_gstr3b",
                        title = "GSTR-3B Summary Report",
                        description = "Summary of outward and inward supplies, eligible input tax credit, tax liability, and tax payment details.",
                        isFavorite = true
                    ),
                    ReportItem(
                        id = "reports_fin_input_gst",
                        title = "Input GST Report",
                        description = "Details of GST paid on purchases and expenses, including eligible and ineligible input tax credit.",
                        isFavorite = false
                    ),
                    ReportItem(
                        id = "reports_fin_output_gst",
                        title = "Output GST Report",
                        description = "Details of GST collected on sales and other outward supplies, including tax liabilities.",
                        isFavorite = false
                    ),
                    ReportItem(
                        id = "reports_fin_gst_breakup",
                        title = "GST Tax Breakup Report",
                        description = "GST breakdown by CGST, SGST, and IGST across sales and purchase transactions.",
                        isFavorite = false
                    ),
                    ReportItem(
                        id = "reports_fin_gst_summary",
                        title = "GST Tax Summary Report",
                        description = "Consolidated summary of taxable values, GST rates, and total tax amounts across transactions.",
                        isFavorite = true
                    ),
                    ReportItem(
                        id = "reports_fin_gst_sales",
                        title = "GST-wise Sales Report",
                        description = "Sales transactions grouped by GST tax rates, taxable values, and applicable GST components.",
                        isFavorite = false
                    ),
                    ReportItem(
                        id = "reports_fin_gst_purchase",
                        title = "GST-wise Purchase Report",
                        description = "Purchase transactions grouped by GST tax rates, taxable values, and input tax components.",
                        isFavorite = false
                    )
                )
            ),

            // Category 2: Financial Overview & P&L (2 Reports)
            ReportCategory(
                id = "financial_overview_pnl",
                title = "Financial Overview & P&L",
                reports = listOf(
                    ReportItem(
                        id = "reports_fin_revenue_expense",
                        title = "Revenue & Expense Summary Report",
                        description = "Top-level financial KPIs (Total Revenue, Total Expense, Net Profit) and grouped account ledgers",
                        isFavorite = true
                    ),
                    ReportItem(
                        id = "reports_fin_cash_flow",
                        title = "Cash Flow Statement (Indirect Method)",
                        description = "Tracks operating, investing, and financing cash movements across business periods",
                        isFavorite = true
                    )
                )
            ),

            // Category 3: Receivables & Payables Aging (2 Reports)
            ReportCategory(
                id = "receivables_payables_aging",
                title = "Receivables & Payables Aging",
                reports = listOf(
                    ReportItem(
                        id = "reports_fin_receivables_aging",
                        title = "Receivables Aging Report (AR)",
                        description = "Buckets outstanding customer balances by overdue days (Current, 1-30, 31-60, 61-90, 90+)",
                        isFavorite = true
                    ),
                    ReportItem(
                        id = "reports_fin_payables_aging",
                        title = "Payables Aging Report (AP)",
                        description = "Buckets outstanding supplier bills by overdue days to manage cash disbursements effectively",
                        isFavorite = false
                    )
                )
            ),

            // Category 4: Taxation & GST Compliance (1 Report)
            ReportCategory(
                id = "taxation_gst_compliance",
                title = "Taxation & GST Compliance",
                reports = listOf(
                    ReportItem(
                        id = "reports_fin_tax_summary",
                        title = "GST / Tax Summary Report",
                        description = "GSTR-3B audit register tracking output tax, input tax credit (ITC), and net tax payable",
                        isFavorite = true
                    )
                )
            ),

            // Category 5: Payments & Collections (3 Reports)
            ReportCategory(
                id = "payments_collections",
                title = "Payments & Collections",
                reports = listOf(
                    ReportItem(
                        id = "reports_fin_payment_collection",
                        title = "Payment Collection Report",
                        description = "Tracks customer payments, invoice settlements, and mode-wise breakdown (Cash, UPI, Card, Bank)",
                        isFavorite = true
                    ),
                    ReportItem(
                        id = "reports_fin_advance_payment",
                        title = "Advance Payment Report",
                        description = "Monitors customer advances against sales orders and remaining unallocated balances",
                        isFavorite = false
                    ),
                    ReportItem(
                        id = "reports_fin_payment_mode",
                        title = "Payment Mode Breakdown Report",
                        description = "Comprehensive breakdown of all incoming collections and outgoing payments grouped by mode",
                        isFavorite = false
                    )
                )
            ),

            // Category 6: Outstanding & Overdue Audits (2 Reports)
            ReportCategory(
                id = "outstanding_overdue_audits",
                title = "Outstanding & Overdue Audits",
                reports = listOf(
                    ReportItem(
                        id = "reports_fin_balance_pending",
                        title = "Balance Pending Report",
                        description = "Lists all unpaid or partially paid sales invoices with pending balances due",
                        isFavorite = true
                    ),
                    ReportItem(
                        id = "reports_fin_overdue_payment",
                        title = "Overdue Payment Report",
                        description = "Actionable audit of receivables and payables past their statutory due dates",
                        isFavorite = false
                    )
                )
            )
        )
    }

    // Filter drawer options configured for finance reports
    val filterSections = remember {
        listOf(
            FilterSection(
                title = "Accounting Type",
                icon = Icons.Filled.Category,
                type = FilterSectionType.CHIP_ROW,
                isMultiSelect = true,
                options = listOf(
                    FilterOption("all", "All Records", isSelected = true),
                    FilterOption("ar", "Receivables"),
                    FilterOption("ap", "Payables"),
                    FilterOption("tax", "Tax & GST")
                )
            ),
            FilterSection(
                title = "Favorite Status",
                icon = Icons.Filled.Star,
                type = FilterSectionType.CHIP_ROW,
                options = listOf(
                    FilterOption("all", "All", isSelected = true),
                    FilterOption("starred", "Starred Only")
                )
            )
        )
    }

    // Render using the common reusable reports template
    ReportsScreenTemplate(
        title = "Finance & Accounts Reports",
        searchPlaceholder = "Search finance reports by name, module or author...",
        categories = categories,
        filterSections = filterSections,
        initialSelectedDateRange = "Last 30 Days",
        onClose = onClose,
        onReportClick = { report ->
            onReportClick(report)
        },
        onExportExcel = { report -> /* Handle Excel export */ },
        onExportPdf = { report -> /* Handle PDF export */ }
    )
}