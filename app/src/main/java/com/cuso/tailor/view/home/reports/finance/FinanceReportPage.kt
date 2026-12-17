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
    // Categories and reports configured exactly matching the web dashboard and screenshots
    val categories = remember {
        listOf(
            // Category 1: GST Reports (7 Reports from Screenshots)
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
                        title = "GST-wise Register",
                        description = "Sales & Purchase transactions grouped by GST tax rates, taxable values, and applicable GST components.",
                        isFavorite = false
                    )
                )
            ),

            // Category 2: Branch-wise Financial Reports (6 Reports from Screenshots)
            ReportCategory(
                id = "branch_wise_financial_reports",
                title = "Branch-wise Financial Reports",
                reports = listOf(
                    ReportItem(
                        id = "reports_fin_branch_sales",
                        title = "Branch-wise Sales & Revenue Report",
                        description = "Branch-level sales performance, revenue generated, and sales contribution across branches.",
                        isFavorite = true
                    ),
                    ReportItem(
                        id = "reports_fin_branch_expenses",
                        title = "Branch-wise Expenses Report",
                        description = "Detailed breakdown of operating expenses, administrative costs, and other expenditures across branches.",
                        isFavorite = false
                    ),
                    ReportItem(
                        id = "reports_fin_branch_pnl",
                        title = "Branch-wise Profit & Loss Report",
                        description = "Branch-level income, expenses, gross profit, net profit, and overall financial performance.",
                        isFavorite = true
                    ),
                    ReportItem(
                        id = "reports_fin_branch_outstanding",
                        title = "Branch-wise Outstanding Payments Report",
                        description = "Details of pending customer receivables, supplier payables, overdue balances, and outstanding payment status across branches.",
                        isFavorite = false
                    ),
                    ReportItem(
                        id = "reports_fin_branch_collection",
                        title = "Branch-wise Collection Summary Report",
                        description = "Summary of payments collected through cash, bank, and other payment methods, including collection totals across branches.",
                        isFavorite = true
                    ),
                    ReportItem(
                        id = "reports_fin_performance_comparison",
                        title = "Monthly & Yearly Financial Performance Comparison",
                        description = "Comparative analysis of monthly and yearly sales, revenue, expenses, profit, and financial growth across branches.",
                        isFavorite = false
                    )
                )
            ),

            // Category 3: Bank & Cash Reports (7 Reports)
            ReportCategory(
                id = "bank_cash_reports",
                title = "Bank & Cash Reports",
                reports = listOf(
                    ReportItem(
                        id = "reports_fin_bank_cash_book",
                        title = "Bank Book & Cash Book",
                        description = "Consolidated record of all bank and cash transactions, including receipts, payments, deposits, withdrawals, transfers, and running balances.",
                        isFavorite = true
                    ),
                    ReportItem(
                        id = "reports_fin_bank_wise_transactions",
                        title = "Bank-wise Transaction Report",
                        description = "Detailed bank account-wise transaction history, including deposits, withdrawals, transfers, and transaction balances.",
                        isFavorite = false
                    ),
                    ReportItem(
                        id = "reports_fin_cash_collection",
                        title = "Cash Collection Report",
                        description = "Summary of cash collections from sales, customer payments, invoices, and other receipts with date-wise and user-wise collection details.",
                        isFavorite = true
                    ),
                    ReportItem(
                        id = "reports_fin_bank_reconciliation",
                        title = "Bank Reconciliation Statement",
                        description = "Comparison of bank book balances with bank statement balances, including matched, unmatched, pending, and unreconciled transactions.",
                        isFavorite = true
                    ),
                    ReportItem(
                        id = "reports_fin_daily_cash_balance",
                        title = "Daily Cash Balance Report",
                        description = "Day-wise cash position showing opening balance, total cash receipts, cash payments, and closing cash balance.",
                        isFavorite = false
                    ),
                    ReportItem(
                        id = "reports_fin_bank_balance_summary",
                        title = "Bank Balance Summary Report",
                        description = "Consolidated summary of all bank accounts showing opening balances, total credits, total debits, and closing balances.",
                        isFavorite = true
                    ),
                    ReportItem(
                        id = "reports_fin_digital_collections",
                        title = "UPI, Card & Other Digital Payment Collection Reports",
                        description = "Payment collection summary through UPI, debit cards, credit cards, payment gateways, net banking, and other digital payment methods.",
                        isFavorite = false
                    )
                )
            ),

            // Category 4: Additional Finance Reports and Functionalities (6 Reports)
            ReportCategory(
                id = "additional_finance_reports",
                title = "Additional Finance Reports",
                reports = listOf(
                    ReportItem(
                        id = "reports_fin_additional_sales_collection",
                        title = "Sales & Collection",
                        description = "Daily, weekly, and monthly sales collection reports showing sales performance, total collections, received payments, and pending collection details.",
                        isFavorite = true
                    ),
                    ReportItem(
                        id = "reports_fin_additional_purchase_expenses",
                        title = "Purchase & Expenses",
                        description = "Supplier bills, purchase register, and expense reports showing supplier-wise purchases, purchase transactions, expense categories, and total expenditure.",
                        isFavorite = true
                    ),
                    ReportItem(
                        id = "reports_fin_additional_accounts_receivable",
                        title = "Accounts Receivable",
                        description = "Customer outstanding, pending payment, and ageing reports showing unpaid invoices, received payments, overdue balances, and customer-wise receivables.",
                        isFavorite = true
                    ),
                    ReportItem(
                        id = "reports_fin_additional_accounts_payable",
                        title = "Accounts Payable",
                        description = "Supplier outstanding and payment due reports showing unpaid supplier bills, pending balances, upcoming payment dates, and overdue payables.",
                        isFavorite = true
                    ),
                    ReportItem(
                        id = "reports_fin_additional_payment_management",
                        title = "Payment Management",
                        description = "Cash, UPI, debit card, credit card, and bank transfer tracking with payment-wise transaction details, collection summaries, and payment status.",
                        isFavorite = true
                    ),
                    ReportItem(
                        id = "reports_fin_additional_petty_cash",
                        title = "Petty Cash",
                        description = "Petty cash transaction and branch-wise expense reports showing cash allocations, daily expenses, reimbursements, and available balances.",
                        isFavorite = false
                    ),
                    ReportItem(
                        id = "reports_fin_balance_sheet",
                        title = "Balance Sheet",
                        description = "Financial position statement showing assets, liabilities, owner's capital, and equity with current and non-current financial balances.",
                        isFavorite = true
                    ),
                    ReportItem(
                        id = "reports_fin_trial_balance",
                        title = "Trial Balance",
                        description = "Ledger-wise debit and credit summary showing opening balances, total debit, total credit, and closing balances for accounting verification.",
                        isFavorite = true
                    ),
                    ReportItem(
                        id = "reports_fin_salary_payroll",
                        title = "Salary & Payroll",
                        description = "Employee salary, salary advances, deductions, and incentive payment reports showing employee-wise earnings, recoveries, and payment status.",
                        isFavorite = false
                    ),
                    ReportItem(
                        id = "reports_fin_audit_trail",
                        title = "Audit Trail",
                        description = "User-wise financial transaction and modification history showing created, updated, deleted, and approved records with timestamps and change details.",
                        isFavorite = true
                    )
                )
            ),

            // Category 5: Financial Overview & P&L (2 Reports)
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

            // Category 4: Receivables & Payables Aging (2 Reports)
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

//            // Category 5: Taxation & GST Compliance (1 Report)
//            ReportCategory(
//                id = "taxation_gst_compliance",
//                title = "Taxation & GST Compliance",
//                reports = listOf(
//                    ReportItem(
//                        id = "reports_fin_tax_summary",
//                        title = "GST / Tax Summary Report",
//                        description = "GSTR-3B audit register tracking output tax, input tax credit (ITC), and net tax payable",
//                        isFavorite = true
//                    )
//                )
//            ),

            // Category 6: Payments & Collections (3 Reports)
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

            // Category 7: Outstanding & Overdue Audits (2 Reports)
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