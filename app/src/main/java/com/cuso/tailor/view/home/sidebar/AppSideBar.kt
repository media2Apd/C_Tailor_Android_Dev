@file:Suppress(
    "UNUSED_VALUE",
    "SpellCheckingInspection",
    "GrazieInspection",
    "AssignedValueIsNeverRead",
    "unused_variable",
    "unused_parameter",
    "UnusedMaterial3ScaffoldPaddingParameter", "VariableNeverRead", "SameParameterValue",
    "KotlinConstantConditions"
)
package com.cuso.tailor.view.home.sidebar

import android.annotation.SuppressLint
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import coil.compose.AsyncImage
import com.cuso.tailor.R
import com.cuso.tailor.adaptive_screen.LocalAppTokens
import com.cuso.tailor.model.login_forgotPassword_resetPassword.User
import com.cuso.tailor.ui.theme.Primary
import com.cuso.tailor.ui.theme.Primary_background
import com.cuso.tailor.ui.theme.blackTitle
import com.cuso.tailor.ui.theme.headerGrey
import com.cuso.tailor.ui.theme.light_grey
import com.cuso.tailor.ui.theme.quickaccessBg
import com.cuso.tailor.ui.theme.redText
import com.cuso.tailor.ui.theme.title_border
import com.cuso.tailor.ui.theme.title_color
import com.cuso.tailor.ui.theme.whiteBg
import com.cuso.tailor.view.composable.SheetValue
import com.cuso.tailor.view.composable.SmoothBottomSheet
import kotlinx.coroutines.launch
import com.cuso.tailor.model.permission.MyPermissionsData
// ─────────────────────────────────────────────────────────────
// Data Classes for Menu Configuration
// ─────────────────────────────────────────────────────────────

data class MenuItem(
    val icon: Int,
    val label: String,
    val enabled: Boolean = true,
    val isPanel: Boolean = false,
    val categories: List<String> = emptyList(),
    val subItems: Map<String, List<String>> = emptyMap()
)

// ─────────────────────────────────────────────────────────────
// Navigation Key Builder
// ─────────────────────────────────────────────────────────────

fun buildNavigationKey(menu: String, subItem: String, category: String? = null): String {
    if (menu == "Sales") {
        return when (subItem) {
            "Sales Dashboard"      -> "sales_dashboard"
            "Opportunity Pipeline" -> "sales_opportunity_pipeline"
            "Opportunities"        -> "sales_opportunities"
            "Opportunity"          -> "sales_opportunities"
            "Lead Management"      -> "sales_lead"
            "Customer"             -> "sales_customers"
            "Measurements"         -> "sales_measurements"
            "Batch Measurements"   -> "sales_batch_measurements"
            "Sales & Orders"       -> "sales_sales_orders"
            "Pricing Overview"     -> "sales_pricing_overview"
            "Quotation"            -> "sales_pricing_quotation"
            "Payment & Billing"    -> "sales_payment_and_billing"
            "Product Scanner"      -> "sales_product_scanner"
            else -> "sales_${subItem.lowercase().replace(" ", "_").replace("&", "and")}"
        }
    }
    if (menu == "Home") {
        return when (subItem) {
            "Organization Profile" -> "home_organization_profile"
            "Branch Management"    -> "home_branch_management"
            "Department & Teams"   -> "home_department_teams"
            "Designation"          -> "home_designation"
            else -> "home_${subItem.lowercase().replace(" ", "_").replace("&", "and")}"
        }
    }
    if (menu == "Marketing") {
        val cleanSubItem = subItem.trim().lowercase()
        val cleanCategory = category?.trim()?.lowercase()

        // 1. Advertising Category check (First priority)
        if (cleanCategory == "advertising" || cleanSubItem == "advertising") {
            return "marketing_advertising_overview"
        }

        // 2. Campaigns Category check
        if (cleanCategory == "campaigns" && (cleanSubItem == "overview" || cleanSubItem == "all campaigns")) {
            return "marketing_all_campaigns"
        }

        return when (cleanSubItem) {
            "campaigns", "all campaigns" -> "marketing_all_campaigns"
            "overview", "dashboard" -> "marketing_dashboard"
            "channels" -> "marketing_channels"
            "social media", "social" -> "marketing_social_overview"
            "website" -> "marketing_website_overview"
            else -> "marketing_${cleanSubItem.replace(" ", "_").replace("&", "and")}"
        }
    }
    if (menu == "Finance") {
        val cleanSubItem = subItem.trim().lowercase()

        //  1. Purchase Return check (First priority)
        if (cleanSubItem == "purchase return" || cleanSubItem == "purchase returns" || cleanSubItem == "return" || cleanSubItem == "returns") {
            return "finance_purchase_returns"
        }

        //  Supplier Credit / Vendor Credit under Purchase
        if ((category?.equals("Purchase", ignoreCase = true) == true || category?.contains("Supplier", ignoreCase = true) == true) &&
            (cleanSubItem == "credit" || cleanSubItem == "credits" || cleanSubItem == "supplier credit" || cleanSubItem == "vendor credit")
        ) {
            return "finance_vendor_credits"
        }

        return when (cleanSubItem) {
            "finance dashboard"    -> "finance_dashboard"
            "bank accounts", "bank account" -> "finance_bank_accounts"
            "bank statements", "bank statement" -> "finance_bank_statements"
            "customers", "customer"-> "finance_customers"
            "orders", "order"      -> "finance_sales_orders"
            "invoice", "invoices"  -> "finance_sales_invoices"
            "receipts", "receipt"  -> "finance_receipts"
            "credit", "credits"    -> if (category?.equals("Purchase", ignoreCase = true) == true) "finance_vendor_credits" else "finance_credits"
            "supplier credit", "supplier credits", "vendor credit", "vendor credits" -> "finance_vendor_credits"
            "suppliers", "supplier"-> "finance_suppliers"
            "purchase list"        -> "finance_purchase_orders"
            "purchase receive"     -> "finance_purchase_receive"
            "purchase bills"       -> "finance_bills_list"
            "purchase return", "purchase returns" -> "finance_purchase_returns"
            "payments made"        -> "finance_payments_made"
            "expense management"   -> "finance_expenses"
            "chart of accounts"    -> "finance_chart_of_accounts"
            "journal entries"      -> "finance_journal_screen"
            "cash book", "cash books" -> "finance_cash_book"
            "approvals"            -> "inventory_approvals"
            else -> "finance_${subItem.lowercase().replace(" ", "_").replace("&", "and")}"
        }
    }

    if (menu == "Inventory") {
        return when (subItem) {
            "Inventory Dashboard", "Dashboard" -> "inventory_dashboard"
            "Pricing", "Pricing List", "Price List" -> "inventory_pricing_list"
            "All Items"           -> "inventory_all_items"
            "Item Groups"         -> "inventory_item_groups"
            "Bulk"                -> "inventory_bulk"
            "Adjustment"          -> "inventory_adjustment"
            "Transfer Order"      -> "inventory_transfer_order"
            "Billing", "Bills"    -> "inventory_billing"
            "Picklist"            -> "inventory_picklist"
            "Packages"            -> "inventory_packages"
            "Suppliers"           -> "inventory_suppliers"
            "Return", "Returns"   -> "inventory_returns"
            "Purchase Request"    -> "inventory_procurement_purchase_request"
            "Purchase Order"      -> "inventory_procurement_purchase_order"
            "Purchase Receive"    -> "inventory_procurement_purchase_receive"
            "Bill List", "Bills List" -> "inventory_all_bills"
            // Match any casing of "Barcode List"
            "Barcode List", "Barcode LIST", "Barcode", "Barcodes" -> "inventory_procurement_barcode_list"
            "Location Management" -> "inventory_location_management"
            "Low Stock Alert"     -> "inventory_low_stock_alert"
            "Auto Reorder"        -> "inventory_auto_reorder"
            "Safety Stock"        -> "inventory_safety_stock"
            "Payments Made"       -> "inventory_payments_made"
            "Credits", "Supplier Credit", "Vendor Credit" -> "finance_vendor_credits"
            "Basic Info"          -> "inventory_multichannel_basic_info"
            "Allocation List"     -> "inventory_multichannel_allocation_list"
            "Category Listing"    -> "inventory_multichannel_category_listing"
            "Approvals"           -> "inventory_approvals"
            else -> "inventory_${subItem.lowercase().replace(" ", "_").replace("&", "and")}"
        }
    }

    if (menu == "Services") {
        return when (subItem) {
            "Services Dashboard", "Dashboard" -> "services_dashboard"
            "Production Orders", "Service Order", "Service Orders" -> "services_service_order"
            "Service Status"        -> "services_service_status"
            "Production Works", "Production Work" -> "services_production_works"
            "Delay and Rework"      -> "services_delay_rework"
            "Service Delivery"      -> "services_service_delivery"
            "Service Request"       -> "services_service_request"
            "Alteration Management" -> "services_alteration_management"
            "Customer Complaints"   -> "services_customer_complaints"
            "Customer Feedback"     -> "services_customer_feedback"
            else -> "services_${subItem.lowercase().replace(" ", "_").replace("&", "and")}"
        }
    }

    if (menu == "HR") {
        return when (subItem) {
            "HR Dashboard", "Dashboard" -> "hr_dashboard"

            "Employee Management"        -> "hr_employee_management"
            "Organization Structure"    -> "hr_organization_structure"
            "All Employees"             -> "hr_organization_structure"
            "Production Team"           -> "hr_production_team"
            "Daily Attendance"           -> "hr_daily_attendance"
            "Leave Dashboard"            -> "hr_leave_dashboard"
            "Apply for Leave"            -> "hr_apply_leave"
            "Manual Entry"               -> "hr_attendance_manual_entry"
            "Monthly Attendance"         -> "hr_monthly_attendance"
            "Shift Management"           -> "hr_attendance_shift_management"
            "Leave Balance",
            "Leave Balances"             -> "hr_leave_balance"
            "Leave Approval"             -> "hr_leave_approval"
            "Leave Policies", "Leave Policy" -> "hr_leave_policies"
            "Salary Components"          -> "hr_payroll_salary_components"
            "Salary Templates",
            "Salary Structure Master"    -> "hr_payroll_salary_templates"
            "Employee Salary Assignment" -> "hr_payroll_salary_assignment"
            "Payroll Processing"         -> "hr_payroll_processing"
            "Payslip Management"         -> "hr_payroll_payslip"
            "Statutory Compliance"       -> "hr_payroll_statutory_compliance"
            "Reimbursements & Bonus"     -> "hr_payroll_reimbursements_bonus"
            "Loans & Advances"           -> "hr_payroll_loans_advances"
            "Approvals"                  -> if (category == "Expense Management") "hr_expense_claims" else "hr_expense_approvals"
            "New Claim", "New Claims"    -> "hr_expense_new_claim"
            "Expense Type"               -> "hr_expense_type"
            "Finance Reimbursement"      -> "hr_expense_finance_reimbursement"
            "Training Management"        -> "hr_training_management"
            "Training Program"           -> "hr_training_management"
            "Assign Management",
            "Assigning Management",
            "Training Assignment"        -> "hr_training_assignment_list"
            "Document Management"        -> "hr_document_management"
            // Map Exit Management sidebar items to their routes
            "All Requests"               -> "hr_exit_management"
            "Clearance"                  -> "hr_exit_clearance"
            "Settlements"                -> "hr_exit_settlements"
            "Document Categories"        -> "hr_document_categories"
            "Employee Document Upload"   -> "hr_employee_document_upload"
            else -> "hr_${subItem.lowercase().replace(" ", "_").replace("&", "and")}"
        }
    }

    if (menu == "Legal") {
        return when (subItem) {
            "Legal Dashboard", "Dashboard" -> "legal_dashboard"
            "Contracts & Agreements", "Contracts" -> "legal_contracts"
            "Compliance Management", "Compliance" -> "legal_compliance"
            "Legal Documents", "Documents" -> "legal_documents"
            "License & Registerations", "License & Registrations", "Licenses", "License" -> "legal_licenses"
            "Customer Legal" -> "legal_customer"
            "Employee & Labour Legal" -> "legal_employee"
            // Vendor & Supplier Legal mapping
            "Vendor & Supplier Legal", "Vendor & Supplier", "Vendor Legal", "Vendors", "Vendor" -> "legal_vendor"
            // Legal Notices & Dispute mapping
            "Legal Notices & Dispute", "Legal Notices", "Notices" -> "legal_notice"
            // Audit & Legal Calendar mapping
            "Audit & Legal Calendar", "Legal Calendar", "Audit Calendar", "Calendar" -> "legal_calendar"
            else -> "legal_${subItem.lowercase().replace(" ", "_").replace("&", "and")}"
        }
    }
    // Add Logistics navigation key mapping
    // In SidebarConfig.kt -> buildNavigationKey()
    if (menu == "Logistics") {
        val cleanSubItem = subItem.trim().lowercase()
        return when (cleanSubItem) {
            "logistics dashboard", "dashboard" -> "logistics_dashboard"
            "orders", "order list", "orders list" -> "logistics_orders"
            "delivery" -> "logistics_delivery"
            "dispatched" -> "logistics_dispatched"
            "shipment", "shipments" -> "logistics_shipments" // Maps sidebar category to route
            "courier management" -> "logistics_courier_management"
            "courier partner list", "courier partner" -> "logistics_courier_partner_list"
// In buildNavigationKey() for Logistics:
            "tracking events", "tracking event" -> "logistics_tracking_events"
            "order tracking" -> "logistics_order_tracking"
            "returns management", "returns", "return" -> "logistics_returns"
            "cod orders dashboard", "cod orders", "cod dashboard", "all cod" -> "logistics_cod_screen"
            else -> "logistics_${cleanSubItem.replace(" ", "_").replace("&", "and")}"
        }
    }
    if (menu == "IT") {
        val cleanSubItem = subItem.trim().lowercase()
        return when (cleanSubItem) {
            "dashboard", "it dashboard" -> "it_dashboard"
            "device management", "devices" -> "it_device_management"
            "pos & billing technology", "pos & billing", "pos and billing" -> "it_pos_billing"
            "integrations" -> "it_integrations"
            "backup & recovery", "backup and recovery" -> "it_backup_recovery"
            "it asset management", "it assets", "assets" -> "it_asset_management"
            "it service desk", "service desk", "support & triage", "tickets" -> "it_service_desk"
            else -> "it_${cleanSubItem.replace(" ", "_").replace("&", "and")}"
        }
    }
    // Map Security menu & sub-items directly to their router keys
    if (menu == "Security") {
        val cleanSubItem = subItem.trim().lowercase()
        val cleanCategory = category?.trim()?.lowercase()

        // Handle category level click or sub-item click for User & Role
        if (cleanCategory == "user & role" || cleanCategory == "user and role") {
            if (cleanSubItem == "user management" || cleanSubItem == "users") {
                return "security_users"
            }
            if (cleanSubItem == "roles management" || cleanSubItem == "roles") {
                return "security_roles"
            }
        }

        return when (cleanSubItem) {
            "security dashboard", "dashboard" -> "security_dashboard"
            "user management", "user & role", "user and role", "users" -> "security_users"
            "roles management", "roles"       -> "security_roles"
            "data backup", "backup"           -> "security_data_backup"
            "recovery"                        -> "security_recovery"
            "api integration"                 -> "security_api_integration"
            "api logs"                        -> "security_api_logs"
            "mobile device", "mobile access"  -> "security_mobile_security"
            "help center"                     -> "security_help_center"
            "support ticket"                  -> "security_support_ticket"
            "audit logs"                      -> "security_audit_logs"
            else -> "security_${cleanSubItem.replace(" ", "_").replace("&", "and")}"
        }
    }

    if (menu == "Reports") {
        return when (subItem) {
            "Sales"                  -> "reports_sales"
            "Marketing"              -> "reports_marketing"
            "Finance"                -> "reports_finance"
            "Inventory"              -> "reports_inventory"
            "Logistics"              -> "reports_logistics"
            "Services"               -> "reports_services"
            "Human Resource", "HR"   -> "reports_human_resource"
            "IT"                     -> "reports_it"
            "Security"               -> "reports_security"
            "Legal"                  -> "reports_legal"
            else -> "reports_${subItem.lowercase().replace(" ", "_").replace("&", "and")}"
        }
    }

    val menuKey = menu.lowercase().replace(" ", "_").replace("&", "and")
    val subItemKey = subItem.lowercase().replace(" ", "_").replace("&", "and")
    return "${menuKey}_${subItemKey}"
}



// ─────────────────────────────────────────────────────────────
// Sidebar Configuration
// ─────────────────────────────────────────────────────────────

object SidebarConfig {

    fun getFullMenuItems(): List<MenuItem> {
        return listOf(
            MenuItem(
                R.drawable.home, "Home",
                isPanel = false,
                categories = emptyList(),
                subItems = emptyMap()
            ),
            MenuItem(
                icon = R.drawable.sales,
                label = "Sales",
                isPanel = true,
                categories = listOf(
                    "Sales Dashboard",
                    "Lead Management",
                    "Customer",
                    "Opportunity",
                    "Measurements",
                    "Batch Measurements",
                    "Sales & Orders",
                    "Quotation",
                    "Payment & Billing",
                    "Product Scanner"
                ),
                subItems = mapOf(
                    "Opportunity" to listOf("Opportunity Pipeline", "Opportunities")
                )
            ),
//            MenuItem(
//                icon = R.drawable.marketing,
//                label = "Marketing",
//                isPanel = true,
//                categories = listOf(
//                    "Dashboard",
//                    "Campaigns",
//                    "Advertising",
//                    "Social Media",
//                    "Promotions",
//                    "Customers",
//                    "Website / Digital",
//                    "Marketing Channels",
//                    "Marketing Calendar",
//                    "Marketing Insights"
//                ),
//                subItems = mapOf(
//                    "Campaigns" to listOf("Overview", "All Campaigns"),
//                    "Advertising" to listOf("Overview", "Advertising"),
//                    "Social Media" to listOf("Overview", "Social Media"),
//                    "Promotions" to listOf("Overview", "All Promotions"),
//                    "Customers" to listOf("Overview", "All Customers"),
//                    "Website / Digital" to listOf(
//                        "Overview",
//                        "Traffic & Engagement",
//                        "Pages",
//                        "Sources"
//                    )
//                )
//            ),
            MenuItem(
                icon = R.drawable.finance,
                label = "Finance",
                isPanel = true,
                categories = listOf(
                    "Finance Dashboard",
                    "Sales",
                    "Purchase",
                    "Expense Management",
                    "General Ledger",
                    "Funds",
                    "Approvals"
                ),
                subItems = mapOf(
                    "Sales" to listOf(
                        "Customers",
                        "Orders",
                        "Invoice",
                        "Receipts",
                        "Credit"
                    ),
                    "Purchase" to listOf(
                        "Suppliers",
                        "Purchase List",
                        "Purchase Receive",
                        "Purchase Bills",
                        "Purchase Return",
                        "Payments Made",
                        "Supplier Credit"
                    ),
                    "General Ledger" to listOf(
                        "Chart Of Accounts",
                        "Journal Entries"
                    ),
                    "Funds" to listOf(
                        "Cash Book",
                        "Bank Accounts",
                        "Bank Statements"
                    )
                )
            ),
            MenuItem(
                icon = R.drawable.inventory,
                label = "Inventory",
                isPanel = true,
                categories = listOf(
                    "Inventory Dashboard",
                    "All Items",
                    "Item Groups",
                    "Bulk",
                    "Adjustment",
                    "Transfer Order",
                    "Inventory",
                    "Procurement",
                    "Location Management",
                    "Low Stock Alert",
                    "Auto Reorder",
                    "Safety Stock",
                    "Payments Made",
//                    "Billing",
                    "Pricing", // Added Pricing category
                    "Multi-Channel",
                    "Approvals"
                ),
                subItems = mapOf(
                    "Inventory" to listOf(
                        "Picklist",
                        "Packages"
                    ),
                    "Procurement" to listOf(
                        "Suppliers",
                        "Purchase Request",
                        "Purchase Order",
                        "Purchase Receive",
                        "Return",
                        "Bill List",
                        "Barcode List"
                    ),
                    "Multi-Channel" to listOf(
                        "Category Listing"
                    )
                )
            ),
            // In SidebarConfig.kt -> getFullMenuItems()
            MenuItem(
                icon = R.drawable.logistics,
                label = "Logistics",
                isPanel = true,
                categories = listOf(
                    "Dashboard",
                    "Order List",
                    "Delivery Management",
                    "Shipment",
                    "Courier Management",
                    "Courier Partner List",
                    "Tracking Events",
                    "Returns Management",
                    "COD Orders Dashboard"
                ),
                subItems = mapOf(
                    "Delivery Management" to listOf(
                        "Delivery",
                        "Dispatched"
                    )
                )
            ),
            MenuItem(
                R.drawable.services, "Services",
                isPanel = true,
                categories = listOf(
                    "Services Dashboard",
                    "Service & Orders",
                    "Service Request",
                    "Alteration Management",
                    "Customer Complaints",
                    "Customer Feedback"
                ),
                subItems = mapOf(
                    "Service & Orders" to listOf("Production Orders", "Production Works")
                )
            ),
            MenuItem(
                R.drawable.hr, "HR",
                isPanel = true,
                categories = listOf(
                    "HR Dashboard",
                    "Employee Management",
                    "Organization Structure",
                    "Attendance Management",
                    "Leave Management",
//                    "Payroll Management",
                    "Expense Management",
                    "Training Management",
                    "Document Management",
                    "Exit Management"
                ),
                subItems = mapOf(
                    // Organization Structure now has two sub-items
                    "Organization Structure" to listOf(
                        "All Employees",
                        "Production Team"
                    ),
                    "Attendance Management" to listOf(
                        "Daily Attendance",
                        "Monthly Attendance",
                        "Manual Entry",
                        "Shift Management"
                    ),
                    "Leave Management" to listOf(
                        "Leave Dashboard",
//                        "Apply for Leave",
                        "Leave Balance",
                        "Leave Approval"
                    ),
//                    "Payroll Management" to listOf(
//                        "Salary Templates",
//                        "Salary Components",
//                        "Reimbursements",
//                        "Bonus & Incentive",
//                        "Bonus Approval"
//                    ),
                    "Expense Management" to listOf(
                        "Approvals",
                        "New Claims",
                        "Expense Type",
                        "Finance Reimbursement"
                    ),
                    "Training Management" to listOf(
                        "Training Program",
                        "Assign Management"
                    ),
                    "Document Management" to listOf(
                        "Document Categories",
                        "Employee Document Upload"
                    ),
                    // Match Exit Management sub-items with the navigation menu
                    "Exit Management" to listOf(
                        "All Requests",
                        "Clearance",
                        "Settlements"
                    )
                )
            ),
            MenuItem(
                icon = R.drawable.it,
                label = "IT",
                isPanel = true,
                categories = listOf(
                    "Dashboard",
                    "Device Management",
                    "POS & Billing Technology",
                    "Integrations",
                    "Backup & Recovery",
                    "IT Asset Management",
                    "IT Service Desk"
                ),
                subItems = emptyMap()
            ),
            MenuItem(
                R.drawable.legal, "Legal",
                isPanel = true,
                categories = listOf(
                    "Legal Dashboard",
                    "Contracts & Agreements",
                    "Compliance Management",
                    "Legal Documents",
                    "License & Registerations",
                    "Customer Legal",
                    "Employee & Labour Legal",
                    "Vendor & Supplier Legal",
                    "Legal Notices & Dispute",
                    "Audit & Legal Calendar"
//                    "Approvals"
                )
            ),
            MenuItem(
                icon = R.drawable.security,
                label = "Security",
                isPanel = true,
                categories = listOf(
                    "Security Dashboard",
                    "User & Role",
                    "Backup & Recovery",
                    "API Integration",
                    "Mobile Access",
                    "Support",
                    "Audit Logs"
                ),
                subItems = mapOf(
                    "User & Role" to listOf("User Management", "Roles Management"),
                    "Backup & Recovery" to listOf("Data Backup", "Recovery"),
                    "API Integration" to listOf("API Integration", "API Logs"),
                    "Mobile Access" to listOf("Mobile Device"),
                    "Support" to listOf("Help Center", "Support Ticket")
                )
            ),
            MenuItem(
                R.drawable.reports, "Reports",
                isPanel = true,
                categories = listOf(
                    "Sales",
                    "Marketing",
                    "Finance",
                    "Inventory",
                    "Logistics",
                    "Services",
                    "Human Resource",
                    "IT",
                    "Security",
                    "Legal"
                )
            )
        )
    }

    fun getSalesMenuItems(): List<MenuItem> {
        return listOf(
            MenuItem(
                R.drawable.home, "Home",
                enabled = true,
                isPanel = true,
                categories = listOf("Organization Profile", "Branch Management", "Department & Teams", "Designation"),
                subItems = mapOf(
                    "Organization Profile" to listOf("Organization Profile"),
                    "Branch Management"    to listOf("Branch Management"),
                    "Department & Teams"   to listOf("Department & Teams"),
                    "Designation"          to listOf("Designation")
                )
            ),
            MenuItem(
                R.drawable.sales, "Sales",
                enabled = true,
                isPanel = true,
                categories = listOf("Garment Type"),
                subItems = mapOf("Garment Type" to listOf("Garment Type"))
            ),
            MenuItem(R.drawable.marketing, "Marketing", enabled = false, isPanel = true),
            MenuItem(R.drawable.finance,   "Finance",   enabled = false, isPanel = true),
            MenuItem(R.drawable.inventory, "Inventory", enabled = false, isPanel = true),
            MenuItem(R.drawable.logistics, "Logistics", enabled = false, isPanel = true),
            MenuItem(R.drawable.services,  "Services",  enabled = false, isPanel = true),
            MenuItem(R.drawable.hr,        "HR",        enabled = false, isPanel = true),
            MenuItem(R.drawable.it,        "IT",        enabled = false, isPanel = true),
            MenuItem(R.drawable.legal,     "Legal",     enabled = false, isPanel = true),
            MenuItem(R.drawable.security,  "Security",  enabled = false, isPanel = true),
            MenuItem(R.drawable.reports,   "Reports",   enabled = false, isPanel = true)
        )
    }
}

@Composable
fun FullSideBar(
    isOpen: Boolean,
    onClose: () -> Unit,
    onMenuItemClick: (String) -> Unit,
    onLogout: () -> Unit,
    user: User? = null,
    defaultSelectedMenu: String = "Home",
    myPermissions: MyPermissionsData? = null,
    getFeatureMapping: (String) -> Pair<String, String>? = { null },
    onBlurScrimChange: (radius: Dp, scrim: Float) -> Unit = { _, _ -> }
) {
    val visibleItems = remember(myPermissions) {
        filterMenuItemsByPermission(
            items = SidebarConfig.getFullMenuItems(),
            myPermissions = myPermissions,
            getFeatureMapping = getFeatureMapping
        )
    }
    AppSidebarContent(
        isOpen = isOpen,
        onClose = onClose,
        onMenuItemClick = onMenuItemClick,
        onLogout = onLogout,
        user = user,
        menuItems = visibleItems,
        defaultSelectedMenu = defaultSelectedMenu,
        isSalesMode = false,
        onBlurScrimChange = onBlurScrimChange
    )
}

@Composable
fun SalesSideBar(
    isOpen: Boolean,
    onClose: () -> Unit,
    onMenuItemClick: (String) -> Unit,
    onLogout: () -> Unit,
    user: User? = null,
    defaultSelectedMenu: String = "Sales",
    myPermissions: MyPermissionsData? = null,
    getFeatureMapping: (String) -> Pair<String, String>? = { null },
    onBlurScrimChange: (radius: Dp, scrim: Float) -> Unit = { _, _ -> }
) {
    val visibleItems = remember(myPermissions) {
        filterMenuItemsByPermission(
            items = SidebarConfig.getSalesMenuItems(),
            myPermissions = myPermissions,
            getFeatureMapping = getFeatureMapping
        )
    }
    AppSidebarContent(
        isOpen = isOpen,
        onClose = onClose,
        onMenuItemClick = onMenuItemClick,
        onLogout = onLogout,
        user = user,
        menuItems = visibleItems,
        defaultSelectedMenu = defaultSelectedMenu,
        isSalesMode = true,
        onBlurScrimChange = onBlurScrimChange
    )
}

@Composable
private fun AppSidebarContent(
    isOpen: Boolean,
    onClose: () -> Unit,
    onMenuItemClick: (String) -> Unit,
    onLogout: () -> Unit,
    user: User?,
    menuItems: List<MenuItem>,
    defaultSelectedMenu: String,
    isSalesMode: Boolean,
    onBlurScrimChange: (radius: Dp, scrim: Float) -> Unit = { _, _ -> }
) {
    var selectedMenu by remember { mutableStateOf(defaultSelectedMenu) }
    var expandedCategory by remember { mutableStateOf<String?>(null) }
    var selectedSubItem by remember { mutableStateOf<String?>(null) }
    var menuExpanded by remember { mutableStateOf(false) }
    var burgerMenuExpanded by remember { mutableStateOf(false) }

    val selectedMenuItem = menuItems.find { it.label == selectedMenu }
    val isPanelMode = selectedMenuItem?.isPanel == true && selectedMenuItem.categories.isNotEmpty()

    val activeCategories = selectedMenuItem?.categories ?: emptyList()
    val activeSubItems   = selectedMenuItem?.subItems   ?: emptyMap()

    val context = LocalContext.current

    val blurRadius by animateDpAsState(
        targetValue = if (isOpen) 12.dp else 0.dp,
        animationSpec = tween(durationMillis = 250),
        label = "sidebarBlurRadius"
    )
    val scrimAlpha by animateFloatAsState(
        targetValue = if (isOpen) 0.35f else 0f,
        animationSpec = tween(durationMillis = 250),
        label = "sidebarScrimAlpha"
    )
    LaunchedEffect(blurRadius, scrimAlpha) {
        onBlurScrimChange(blurRadius, scrimAlpha)
    }

    fun handleMenuClick(label: String) {
        val menuItem = menuItems.find { it.label == label }
        if (menuItem?.enabled == false) return

        ModuleUsageTracker.recordUsage(context, label)
        selectedMenu = label
        expandedCategory = null
        burgerMenuExpanded = false

        val hasPanel = menuItem?.isPanel == true && menuItem.categories.isNotEmpty()
        if (hasPanel) {
            val firstCategory = menuItem.categories.firstOrNull()
            val firstSubItem  = firstCategory?.let { menuItem.subItems[it]?.firstOrNull() }
            if (firstCategory != null && firstSubItem != null) {
                expandedCategory = firstCategory
                selectedSubItem  = "$firstCategory::$firstSubItem"
                onMenuItemClick(buildNavigationKey(label, firstSubItem, firstCategory))
            } else if (firstCategory != null) {
                onMenuItemClick(buildNavigationKey(label, firstCategory, null))
            }
        } else {
            onMenuItemClick(label.lowercase())
        }
    }

    fun handleCategoryClick(category: String) {
        expandedCategory = if (expandedCategory == category) null else category
    }

    fun handleSubItemClick(category: String, subItem: String) {
        selectedSubItem = "$category::$subItem"
        //  Passes parent category so "Supplier Credit" under Purchase navigates to vendor credits
        onMenuItemClick(buildNavigationKey(selectedMenu, subItem, category))
        onClose()
    }

    if (isOpen || scrimAlpha > 0f) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(blackTitle.copy(alpha = scrimAlpha))
                .clickable { onClose() }
                .zIndex(1f)
        )
    }

    AnimatedVisibility(
        visible = isOpen,
        enter = slideInVertically(initialOffsetY = { fullHeight -> fullHeight }),
        exit  = slideOutVertically(targetOffsetY = { fullHeight -> fullHeight }),
        modifier = Modifier.zIndex(2f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxHeight()
                .width(IntrinsicSize.Max)
        ) {
            SidebarIconRail(
                modifier = Modifier
                    .width(if (isPanelMode) 86.dp else 280.dp)
                    .fillMaxHeight()
                    .background(whiteBg)
                    .border(0.5.dp, Color(0xFFE0E0E0)),
                menuItems = menuItems,
                selectedMenu = selectedMenu,
                isPanelMode = isPanelMode,
                user = user,
                menuExpanded = menuExpanded,
                onMenuExpandedChange = { menuExpanded = it },
                onMenuItemClick = { handleMenuClick(it) },
                onLogout = onLogout
            )

            if (isPanelMode) {
                SidebarAccordionPanel(
                    modifier = Modifier
                        .width(220.dp)
                        .fillMaxHeight()
                        .background(whiteBg),
                    selectedMenu = selectedMenu,
                    activeCategories = activeCategories,
                    activeSubItems = activeSubItems,
                    expandedCategory = expandedCategory,
                    selectedSubItem = selectedSubItem,
                    burgerMenuExpanded = burgerMenuExpanded,
                    isHomeMenu = selectedMenu == "Home",
                    onCategoryClick = { handleCategoryClick(it) },
                    onSubItemClick  = { category, subItem -> handleSubItemClick(category, subItem) },
                    onClose = onClose
                )
            }
        }
    }
}

@Composable
private fun SidebarIconRail(
    modifier: Modifier = Modifier,
    menuItems: List<MenuItem>,
    selectedMenu: String,
    isPanelMode: Boolean,
    user: User?,
    menuExpanded: Boolean,
    onMenuExpandedChange: (Boolean) -> Unit,
    onMenuItemClick: (String) -> Unit,
    onLogout: () -> Unit
) {
    Column(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp),
            contentAlignment = if (isPanelMode) Alignment.Center else Alignment.CenterStart
        ) {
            if (isPanelMode) {
                Icon(
                    painter = painterResource(id = R.drawable.cuso_logo),
                    contentDescription = "Logo",
                    modifier = Modifier.size(48.dp),
                    tint = Color.Unspecified
                )
            } else {
                Icon(
                    painter = painterResource(R.drawable.logo),
                    contentDescription = "Logo",
                    tint = Color.Unspecified
                )
            }
        }

        HorizontalDivider(color = title_border)
        Spacer(Modifier.height(8.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            menuItems.forEach { item ->
                val isSelected = selectedMenu == item.label

                if (isPanelMode) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                            .clickable(enabled = item.enabled) { onMenuItemClick(item.label) }
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    when {
                                        isSelected    -> Color(0xFFE3E0FB)
                                        !item.enabled -> Color(0xFFF5F5F5)
                                        else          -> Color.Transparent
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = item.icon),
                                contentDescription = item.label,
                                tint = when {
                                    !item.enabled -> Color(0xFFD1D5DB)
                                    isSelected    -> Color(0xFF4338CA)
                                    else          -> Color(0xFF6B7280)
                                },
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Text(
                            text = item.label,
                            fontSize = 10.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            color = when {
                                !item.enabled -> Color(0xFFD1D5DB)
                                isSelected    -> Color(0xFF4338CA)
                                else          -> Color(0xFF6B7280)
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) Color(0xFF3B3BF9) else Color.Transparent)
                            .clickable(enabled = item.enabled) { onMenuItemClick(item.label) }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = item.icon),
                            contentDescription = item.label,
                            tint = when {
                                !item.enabled -> Color(0xFFD1D5DB)
                                isSelected    -> whiteBg
                                else          -> Color(0xFF6B7280)
                            },
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = item.label,
                            fontSize = 15.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            color = when {
                                !item.enabled -> Color(0xFFD1D5DB)
                                isSelected    -> whiteBg
                                else          -> Color(0xFF111827)
                            }
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = title_border)

        SidebarUserProfile(
            user = user,
            isPanelMode = isPanelMode,
            menuExpanded = menuExpanded,
            onMenuExpandedChange = onMenuExpandedChange,
            onLogout = onLogout
        )
    }
}

@Composable
fun SidebarUserProfile(
    user: User?,
    isPanelMode: Boolean,
    menuExpanded: Boolean,
    onMenuExpandedChange: (Boolean) -> Unit,
    onLogout: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = if (isPanelMode) 14.dp else 16.dp)
            .clickable { onMenuExpandedChange(true) },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (isPanelMode) Arrangement.Center else Arrangement.spacedBy(12.dp)
    ) {
        val profilePicture = user?.profilePicture
        if (!profilePicture.isNullOrBlank()) {
            AsyncImage(
                model = profilePicture,
                contentDescription = "Profile picture",
                modifier = Modifier
                    .size(if (isPanelMode) 38.dp else 42.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
        } else {
            val initials = buildString {
                user?.firstName?.firstOrNull()?.let { append(it.uppercaseChar()) }
                user?.lastName?.firstOrNull()?.let { append(it.uppercaseChar()) }
            }
            Box(
                modifier = Modifier
                    .size(if (isPanelMode) 38.dp else 42.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF3B3BF9)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initials,
                    color = whiteBg,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        }

        if (!isPanelMode) {
            Column {
                Text(
                    text = "${user?.firstName.orEmpty()} ${user?.lastName.orEmpty()}".trim().ifBlank { "—" },
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = blackTitle
                )
                Text(
                    text = user?.email.orEmpty(),
                    fontSize = 12.sp,
                    color = Color.Gray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }

    DropdownMenu(
        expanded = menuExpanded,
        onDismissRequest = { onMenuExpandedChange(false) },
        offset = DpOffset(x = 10.dp, y = (-90).dp),
        shape = RoundedCornerShape(8.dp),
        containerColor = whiteBg,
        tonalElevation = 8.dp,
        shadowElevation = 12.dp
    ) {
        DropdownMenuItem(
            text = { Text("Logout", color = Color.Red) },
            onClick = {
                onMenuExpandedChange(false)
                onLogout()
            }
        )
    }
}

@Composable
private fun SidebarAccordionPanel(
    modifier: Modifier = Modifier,
    selectedMenu: String,
    activeCategories: List<String>,
    activeSubItems: Map<String, List<String>>,
    expandedCategory: String?,
    selectedSubItem: String?,
    burgerMenuExpanded: Boolean,
    isHomeMenu: Boolean,
    onCategoryClick: (String) -> Unit,
    onSubItemClick: (String, String) -> Unit,
    onClose: () -> Unit
) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 16.dp, top = 22.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (isHomeMenu && activeCategories.isNotEmpty()) {
                    Icon(
                        imageVector = Icons.Default.Menu,
                        contentDescription = "Menu",
                        tint = Color(0xFF374151),
                        modifier = Modifier
                            .size(24.dp)
                            .clickable { onCategoryClick("Settings") }
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                }
                Text(
                    text = selectedMenu,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1F2937)
                )
            }
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Close sidebar",
                tint = Color(0xFF374151),
                modifier = Modifier
                    .size(20.dp)
                    .clickable { onClose() }
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            activeCategories.forEach { category ->
                val isExpanded         = expandedCategory == category
                val isSettingsCategory = category == "Settings"
                val hasSubItems        = activeSubItems[category]?.isNotEmpty() == true
                val shouldShowCategory = !isSettingsCategory || burgerMenuExpanded

                if (shouldShowCategory) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (isHomeMenu) {
                                        onSubItemClick(category, category)
                                    } else {
                                        val subItemsForCategory = activeSubItems[category].orEmpty()
                                        val isSingleSameNamed = subItemsForCategory.size == 1 &&
                                                subItemsForCategory[0] == category

                                        if (hasSubItems && !isSingleSameNamed) {
                                            onCategoryClick(category)
                                        } else {
                                            onSubItemClick(category, subItemsForCategory.firstOrNull() ?: category)
                                        }
                                    }
                                }
                                .padding(vertical = 18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "•",
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1F2937),
                                    modifier = Modifier.padding(end = 12.dp)
                                )
                                Text(
                                    text = category,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF1F2937)
                                )
                            }

                            if (hasSubItems && !isHomeMenu) {
                                Icon(
                                    imageVector = if (isExpanded) Icons.Filled.KeyboardArrowUp
                                    else Icons.Filled.KeyboardArrowDown,
                                    contentDescription = null,
                                    tint = Color(0xFF9CA3AF),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        HorizontalDivider(color = title_border, thickness = 0.6.dp)

                        if (isExpanded && !isHomeMenu) {
                            val subItems = activeSubItems[category].orEmpty()
                            Column(modifier = Modifier.fillMaxWidth().padding(start = 34.dp)) {
                                subItems.forEach { subItem ->
                                    val isSubSelected = selectedSubItem == "$category::$subItem"
                                    Text(
                                        text = subItem,
                                        fontSize = 15.sp,
                                        fontWeight = if (isSubSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSubSelected) Color(0xFF3B3BF9) else Color(0xFF6B7280),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onSubItemClick(category, subItem) }
                                            .padding(vertical = 12.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private val moduleAccentColors = mapOf(
    "Sales"      to Primary,
    "Inventory"  to Color(0xFF10B981),
    "Finance"    to Color(0xFFF97316),
    "Marketing"  to Color(0xFFEC4899),
    "Logistics"  to Color(0xFF0EA5E9),
    "Services"   to Color(0xFF8B5CF6),
    "HR"         to redText,
    "IT"         to Color(0xFF6366F1),
    "Legal"      to headerGrey,
    "Security"   to Color(0xFF14B8A6),
    "Reports"    to Color(0xFFF97316)
)
private val fallbackAccentColor = Color(0xFF6B7280)

private data class FrequentModule(
    val label: String,
    val icon: Int,
    val bg: Color,
    val tint: Color = whiteBg
)

private fun buildFrequentlyUsed(context: Context, menuItems: List<MenuItem>): List<FrequentModule> {
    val candidateLabels = menuItems.map { it.label }
    val recentlyUsed = ModuleUsageTracker.getRecentlyUsed(context, candidateLabels, limit = 3)

    val labelsToShow = recentlyUsed.ifEmpty {
        candidateLabels.take(3)
    }

    return labelsToShow.mapNotNull { label ->
        val menuItem = menuItems.find { it.label == label } ?: return@mapNotNull null
        FrequentModule(
            label = menuItem.label,
            icon = menuItem.icon,
            bg = moduleAccentColors[menuItem.label] ?: fallbackAccentColor
        )
    }
}

private const val FULL_FRACTION = 0.96f

@Composable
fun ModulesPanel(
    isOpen: Boolean,
    onClose: () -> Unit,
    initialExpandedModule: String? = null,
    initialExpandedCategory: String? = null,
    initialActiveSubItem: String? = null,
    myPermissions: MyPermissionsData? = null,
    getFeatureMapping: (String) -> Pair<String, String>? = { null },
    onModuleCategoryClick: (menu: String, category: String, subItem: String?) -> Unit // 👈 3 parameters
) {
    val visibleModules = remember(myPermissions) {
        filterMenuItemsByPermission(
            items = SidebarConfig.getFullMenuItems().filter { it.label != "Home" },
            myPermissions = myPermissions,
            getFeatureMapping = getFeatureMapping
        )
    }
    ModulesPanelContent(
        isOpen = isOpen,
        onClose = onClose,
        onModuleCategoryClick = onModuleCategoryClick,
        menuItems = visibleModules,
        showFrequentlyUsed = true,
        initialExpandedModule = initialExpandedModule,
        initialExpandedCategory = initialExpandedCategory,
        initialActiveSubItem = initialActiveSubItem
    )
}

private data class QuickAccessItem(
    val label: String,
    val icon: Int,
    val route: String
)

private val quickAccessIconTint = Color(0xFF4338CA)

@Composable
fun QuickAccessPanel(
    isOpen: Boolean,
    onClose: () -> Unit,
    myPermissions: MyPermissionsData? = null,
    onItemClick: (String) -> Unit,
    onBlurScrimChange: (radius: Dp, scrim: Float) -> Unit = { _, _ -> }
) {
    val tokens = LocalAppTokens.current
    var sheetState by remember { mutableStateOf(SheetValue.Hidden) }

    LaunchedEffect(isOpen) {
        sheetState = if (isOpen) SheetValue.Collapsed else SheetValue.Hidden
    }

    val items = remember {
        listOf(
            QuickAccessItem("Create Order", R.drawable.ic_document, "create_order"),
            QuickAccessItem("Add Customer", R.drawable.ic_user, "create_customer"),
            QuickAccessItem("Receive Payment", R.drawable.ic_close_circle, "finance_payments_received"),
            QuickAccessItem("Adjust Stock", R.drawable.ic_ticket, "inventory_items"),
            QuickAccessItem("Delivery", R.drawable.ic_delivery, "logistics_delivery"),
            QuickAccessItem("Employee ", R.drawable.ic_users, "hr_all_employees"),
            QuickAccessItem("Inventory", R.drawable.ic_clip_pad, "inventory_items"),
            QuickAccessItem("View Reports", R.drawable.ic_report, "reports_sales"),
            QuickAccessItem("Add", R.drawable.ic_add, "quick_add")
        )
    }

    val columns = tokens.gridColumns.coerceIn(3, 4)

    SmoothBottomSheet(
        state = sheetState,
        onStateChange = { sheetState = it },
        collapsedFraction = 0.55f,
        expandedFraction = FULL_FRACTION,
        dragCloseEnabled = false,
        scrollableContent = false,
        sheetBackgroundColor = whiteBg,
        onDismissRequest = onClose,
        onBlurScrimChange = onBlurScrimChange
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(whiteBg)
        ) {
            Text(
                "QUICK ACCESS",
                fontSize = tokens.bodyMedium,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp,
                color = title_color,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = tokens.screenPadding * 0.9f, bottom = tokens.screenPadding * 1.4f)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = tokens.screenPadding),
                verticalArrangement = Arrangement.spacedBy(tokens.screenPadding * 1.2f)
            ) {
                items.chunked(columns).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(tokens.extraPadding)
                    ) {
                        row.forEach { item ->
                            val isCreateAllowed = when (item.route) {
                                "create_order" -> myPermissions == null || myPermissions.isOwner || myPermissions.canCreate("sales", "orders")
                                "create_customer" -> myPermissions == null || myPermissions.isOwner || myPermissions.canCreate("sales", "customers")
                                else -> true
                            }
                            QuickAccessGridItem(
                                item = item,
                                enabled = isCreateAllowed,
                                modifier = Modifier.weight(1f)
                            ) {
                                onClose()
                                onItemClick(item.route)
                            }
                        }
                        repeat(columns - row.size) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
                Spacer(Modifier.height(tokens.screenPadding * 2.5f))
            }
        }
    }
}

@Composable
private fun QuickAccessGridItem(
    modifier: Modifier = Modifier,
    item: QuickAccessItem,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val tokens = LocalAppTokens.current

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clickable(
                enabled = enabled,
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(tokens.iconSize * 3f)
                .clip(CircleShape)
                .background(if (enabled) quickaccessBg else Color(0xFFF3F4F6)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(item.icon),
                contentDescription = item.label,
                tint = if (enabled) quickAccessIconTint else Color(0xFF9CA3AF),
                modifier = Modifier.size(tokens.iconSize * 1.3f)
            )
        }
        Spacer(Modifier.height(tokens.extraPadding * 0.4f))
        Text(
            item.label,
            fontSize = tokens.caption,
            color = if (enabled) Color(0xFF374151) else Color(0xFF9CA3AF),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun ModulesPanelHeader(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(whiteBg)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Modules",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF111827)
            )
        }

        HorizontalDivider(color = title_border, thickness = 2.dp)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
                .background(whiteBg)
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = Color(0xFF9CA3AF),
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            BasicTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                textStyle = TextStyle(fontSize = 14.sp, color = Color(0xFF374151)),
                cursorBrush = SolidColor(Color(0xFF3B3BF9)),
                decorationBox = { innerTextField ->
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "Search modules...",
                                fontSize = 14.sp,
                                color = Color(0xFF9CA3AF)
                            )
                        }
                        innerTextField()
                    }
                }
            )
        }
    }
}

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ModulesPanelContent(
    isOpen: Boolean,
    onClose: () -> Unit,
    onModuleCategoryClick: (menu: String, category: String, subItem: String?) -> Unit, // 👈 3 parameters
    menuItems: List<MenuItem>,
    showFrequentlyUsed: Boolean,
    initialExpandedModule: String? = null,
    initialExpandedCategory: String? = null,
    initialActiveSubItem: String? = null
) {
    var modulesPanelBlur by remember { mutableStateOf(0.dp) }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var searchQuery by remember { mutableStateOf("") }
    var expandedModule by remember { mutableStateOf(menuItems.firstOrNull()?.label) }
    var activeCategory by remember { mutableStateOf<String?>(null) }
    var activeSubItem by remember { mutableStateOf<String?>(null) }
    var expandedSubCategory by remember { mutableStateOf<String?>(null) }

    var sheetState by remember { mutableStateOf(SheetValue.Hidden) }

    val listState = androidx.compose.foundation.lazy.rememberLazyListState()
    val filteredModules = if (searchQuery.isBlank()) {
        menuItems
    } else {
        menuItems.filter { it.label.contains(searchQuery, ignoreCase = true) }
    }
    val candidateLabels = remember(menuItems) { menuItems.map { it.label } }

    val hasUsageHistory by remember(menuItems) {
        derivedStateOf {
            ModuleUsageTracker.getRecentlyUsed(context, candidateLabels, limit = 3).isNotEmpty()
        }
    }
    val frequentlyUsed by remember(menuItems) {
        derivedStateOf { buildFrequentlyUsed(context, menuItems).take(3) }
    }

    LaunchedEffect(isOpen, initialExpandedModule, initialExpandedCategory, initialActiveSubItem) {
        if (isOpen) {
            sheetState = SheetValue.Collapsed
            searchQuery = ""
            val target = initialExpandedModule?.takeIf { label -> menuItems.any { it.label == label } }
                ?: menuItems.firstOrNull()?.label
            expandedModule = target
            activeCategory = initialExpandedCategory
            activeSubItem = initialActiveSubItem

            if (target != null) {
                val idx = filteredModules.indexOfFirst { it.label == target }
                if (idx >= 0) {
                    val headerOffset = (if (showFrequentlyUsed) 1 else 0) + 1
                    scope.launch {
                        listState.animateScrollToItem((headerOffset + idx).coerceAtLeast(0))
                    }
                }
            }
        } else {
            sheetState = SheetValue.Hidden
        }
    }

    SmoothBottomSheet(
        state = sheetState,
        onStateChange = { sheetState = it },
        collapsedFraction = 0.55f,
        expandedFraction = FULL_FRACTION,
        dragCloseEnabled = false,
        scrollableContent = false,
        sheetBackgroundColor = Color(0xFFFAFAFB),
        onDismissRequest = onClose,
        onBlurScrimChange = { blur, _ ->
            modulesPanelBlur = blur
        }
    ) {
        Scaffold(
            containerColor = whiteBg,
            topBar = {
                ModulesPanelHeader(
                    searchQuery = searchQuery,
                    onSearchQueryChange = { searchQuery = it },
                    onClose = onClose
                )
            },
            contentWindowInsets = WindowInsets(0, 0, 0, 0)
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(Primary_background)
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp)
                ) {
                    if (searchQuery.isBlank() && showFrequentlyUsed) {
                        item {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    if (hasUsageHistory) "FREQUENTLY USED" else "EXPLORE",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = title_color
                                )
                                if (!hasUsageHistory) {
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        "Modules you haven't tried yet",
                                        fontSize = 11.sp,
                                        color = Color(0xFFC1C5CC)
                                    )
                                }
                                Spacer(Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    frequentlyUsed.forEach { fm ->
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .background(whiteBg, RoundedCornerShape(24.dp))
                                                .border(
                                                    1.dp,
                                                    title_border,
                                                    RoundedCornerShape(14.dp)
                                                )
                                                .clickable(
                                                    indication = null,
                                                    interactionSource = remember { MutableInteractionSource() }
                                                ) {
                                                    ModuleUsageTracker.recordUsage(
                                                        context,
                                                        fm.label
                                                    )
                                                    val menu =
                                                        menuItems.find { it.label == fm.label }
                                                    val firstCat = menu?.categories?.firstOrNull()
                                                    if (menu != null && firstCat != null) {
                                                        onModuleCategoryClick(menu.label, firstCat, null)
                                                    }
                                                }
                                                .padding(vertical = 16.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(44.dp)
                                                    .clip(RoundedCornerShape(16.dp))
                                                    .background(fm.bg),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    painter = painterResource(id = fm.icon),
                                                    contentDescription = fm.label,
                                                    tint = fm.tint,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            }
                                            Spacer(Modifier.height(8.dp))
                                            Text(
                                                fm.label,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = Color(0xFF111827)
                                            )
                                        }
                                    }
                                }
                                Spacer(Modifier.height(24.dp))
                            }
                        }
                    }

                    item {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                "ALL MODULES",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = title_color
                            )
                            Spacer(Modifier.height(10.dp))
                        }
                    }

                    items(filteredModules) { module ->
                        val isExpanded = expandedModule == module.label

                        val arrowRotation by animateFloatAsState(
                            targetValue = if (isExpanded) 180f else 0f,
                            animationSpec = tween(
                                durationMillis = 250,
                                easing = FastOutSlowInEasing
                            ),
                            label = "arrowRotation_${module.label}"
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp)
                                .shadow(
                                    elevation = if (isExpanded) 1.dp else 1.dp,
                                    shape = RoundedCornerShape(24.dp),
                                    clip = false
                                )
                                .clip(RoundedCornerShape(24.dp))
                                .background(whiteBg)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(
                                        indication = null,
                                        interactionSource = remember { MutableInteractionSource() }
                                    ) {
                                        expandedModule = if (isExpanded) null else module.label
                                    }
                                    .padding(horizontal = 10.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(light_grey),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        painter = painterResource(id = module.icon),
                                        contentDescription = module.label,
                                        tint = Color(0xFF111827),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        module.label,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color(0xFF111827)
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowDown,
                                    contentDescription = null,
                                    tint = Color(0xFF9CA3AF),
                                    modifier = Modifier
                                        .size(20.dp)
                                        .rotate(arrowRotation)
                                )
                            }

                            AnimatedVisibility(
                                visible = isExpanded && module.categories.isNotEmpty(),
                                enter = expandVertically(
                                    animationSpec = tween(
                                        durationMillis = 300,
                                        easing = FastOutSlowInEasing
                                    )
                                ) + fadeIn(
                                    animationSpec = tween(durationMillis = 250, delayMillis = 50)
                                ),
                                exit = shrinkVertically(
                                    animationSpec = tween(
                                        durationMillis = 250,
                                        easing = FastOutSlowInEasing
                                    )
                                ) + fadeOut(
                                    animationSpec = tween(durationMillis = 150)
                                )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 48.dp, end = 16.dp, bottom = 16.dp)
                                ) {
                                    module.categories.forEach { category ->
                                        val categorySubItems = module.subItems[category].orEmpty()
                                        val hasSubItems = categorySubItems.isNotEmpty()
                                        val categoryKey = "${module.label}::$category"
                                        val isDropdownOpen = expandedSubCategory == categoryKey
                                        val isCategoryActive = category == activeCategory

                                        val subArrowRotation by animateFloatAsState(
                                            targetValue = if (isDropdownOpen) 180f else 0f,
                                            animationSpec = tween(
                                                durationMillis = 250,
                                                easing = FastOutSlowInEasing
                                            ),
                                            label = "subArrowRotation_$categoryKey"
                                        )

                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(Color.Transparent)
                                                .clickable(
                                                    indication = null,
                                                    interactionSource = remember { MutableInteractionSource() }
                                                ) {
                                                    if (hasSubItems) {
                                                        expandedSubCategory =
                                                            if (isDropdownOpen) null else categoryKey
                                                    } else {
                                                        ModuleUsageTracker.recordUsage(
                                                            context,
                                                            module.label
                                                        )
                                                        activeCategory = category
                                                        activeSubItem = null
                                                        onModuleCategoryClick(
                                                            module.label,
                                                            category,
                                                            null
                                                        )
                                                    }
                                                }
                                                .padding(vertical = 14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "•  $category",
                                                fontSize = 16.sp,
                                                fontWeight = if (isDropdownOpen || isCategoryActive) FontWeight.SemiBold else FontWeight.Normal,
                                                color = Color(0xFF374151)
                                            )

                                            if (hasSubItems) {
                                                Icon(
                                                    imageVector = Icons.Default.KeyboardArrowDown,
                                                    contentDescription = if (isDropdownOpen) "Collapse" else "Expand",
                                                    tint = Color(0xFF9CA3AF),
                                                    modifier = Modifier
                                                        .size(18.dp)
                                                        .rotate(subArrowRotation)
                                                )
                                            }
                                        }

                                        AnimatedVisibility(
                                            visible = isDropdownOpen && hasSubItems,
                                            enter = expandVertically(
                                                animationSpec = tween(
                                                    250,
                                                    easing = FastOutSlowInEasing
                                                )
                                            ) +
                                                    fadeIn(
                                                        animationSpec = tween(
                                                            200,
                                                            delayMillis = 50
                                                        )
                                                    ),
                                            exit = shrinkVertically(
                                                animationSpec = tween(
                                                    200,
                                                    easing = FastOutSlowInEasing
                                                )
                                            ) +
                                                    fadeOut(animationSpec = tween(150))
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(
                                                    start = 14.dp,
                                                    top = 2.dp,
                                                    bottom = 4.dp
                                                )
                                            ) {
                                                categorySubItems.forEach { subItem ->
                                                    val isSubActive =
                                                        activeCategory == category && activeSubItem == subItem

                                                    Text(
                                                        "  $subItem",
                                                        fontSize = 15.sp,
                                                        fontWeight = if (isSubActive) FontWeight.SemiBold else FontWeight.Normal,
                                                        color = if (isSubActive) Color(0xFF4338CA) else Color(
                                                            0xFF6B7280
                                                        ),
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .background(
                                                                color = if (isSubActive) Color(
                                                                    0xFFEDEBFF
                                                                ) else Color.Transparent,
                                                                shape = RoundedCornerShape(6.dp)
                                                            )
                                                            .clickable(
                                                                indication = null,
                                                                interactionSource = remember { MutableInteractionSource() }
                                                            ) {
                                                                ModuleUsageTracker.recordUsage(
                                                                    context,
                                                                    module.label
                                                                )
                                                                activeCategory = category
                                                                activeSubItem = subItem
                                                                onModuleCategoryClick(
                                                                    module.label,
                                                                    category, // 👈 Parent category ("Advertising")
                                                                    subItem   // 👈 Sub-item ("Overview")
                                                                )
                                                            }
                                                            .padding(vertical = 8.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    item { Spacer(Modifier.height(100.dp)) }
                }
            }
        }
    }
}

fun filterMenuItemsByPermission(
    items: List<MenuItem>,
    myPermissions: MyPermissionsData?,
    getFeatureMapping: (String) -> Pair<String, String>? = { null }
): List<MenuItem> {
    if (myPermissions == null || myPermissions.isOwner) return items

    return items.mapNotNull { menu ->
        val moduleKey = menu.label.lowercase()

        // 1. Module-level "hidden": true -> hide entire module from Sidebar & ModulesPanel
        if (myPermissions.isModuleHidden(moduleKey)) {
            return@mapNotNull null
        }

        // Home without sub-categories stays visible when not hidden
        if (menu.categories.isEmpty()) {
            return@mapNotNull menu
        }

        // 2. Filter out only sub-items/categories that have "hidden": true
        //    (Keep "hidden": false && "view": false visible so clicking triggers AccessRestrictedDialog)
        val filteredSubItems = mutableMapOf<String, List<String>>()
        val visibleCategories = menu.categories.filter { category ->
            val rawSubs = menu.subItems[category]
            if (!rawSubs.isNullOrEmpty()) {
                val visibleSubs = rawSubs.filter { sub ->
                    val navKey = buildNavigationKey(menu.label, sub, category)
                    val mapping = getFeatureMapping(navKey)
                    if (mapping != null) {
                        !myPermissions.isFeatureHidden(mapping.first, mapping.second)
                    } else {
                        val subKey = sub.lowercase().replace(" ", "").replace("&", "")
                        !myPermissions.isFeatureHidden(moduleKey, subKey)
                    }
                }
                if (visibleSubs.isNotEmpty()) {
                    filteredSubItems[category] = visibleSubs
                    true
                } else {
                    false
                }
            } else {
                val navKey = buildNavigationKey(menu.label, category, null)
                val mapping = getFeatureMapping(navKey)
                if (mapping != null) {
                    !myPermissions.isFeatureHidden(mapping.first, mapping.second)
                } else {
                    val catKey = category.lowercase().replace(" ", "").replace("&", "")
                    !myPermissions.isFeatureHidden(moduleKey, catKey)
                }
            }
        }

        if (visibleCategories.isEmpty() && menu.label != "Home") {
            null
        } else {
            menu.copy(
                categories = visibleCategories,
                subItems = filteredSubItems
            )
        }
    }
}