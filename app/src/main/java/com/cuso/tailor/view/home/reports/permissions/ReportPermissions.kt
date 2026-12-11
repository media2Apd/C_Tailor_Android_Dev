package com.cuso.tailor.view.home.reports.permissions

/**
 * Centralized report permission keys matching Web ReportPermissions and ReportRoutes.
 */
object ReportPermissions {

    val SALES_REPORT_KEYS = listOf(
        "leadMasterRegister",
        "leadSourcePerformance",
        "leadOverdueFollowups",
        "leadFollowupActivity",
        "oppMasterRegister",
        "oppStageFunnel",
        "oppClosingAlerts",
        "quoteMasterRegister",
        "quoteDiscountLeakage",
        "quoteExpiringAudit",
        "custMasterRegister",
        "custLtvRevenue",
        "custCreditReceivables",
        "custDormantWinback",
        "measMasterRegister",
        "measPopularity",
        "measStaleAudit",
        "orderMasterRegister",
        "orderProductStream",
        "orderDeliverySla",
        "branchWiseSales"
    )

    val MARKETING_REPORT_KEYS = listOf(
        "mktCampaignPerformance",
        "mktChannelPerformance"
    )

    val FINANCE_REPORT_KEYS = listOf(
        "revenueExpenseSummary",
        "cashFlow",
        "receivablesAging",
        "payablesAging",
        "gstSummary",
        "paymentCollections",
        "advancePayments",
        "paymentModes",
        "balancePending",
        "overduePayments",
        "reports_fin_gstr1",
        "reports_fin_gstr3b",
        "reports_fin_input_gst",
        "reports_fin_output_gst",
        "reports_fin_gst_breakup",
        "reports_fin_gst_summary",
        "reports_fin_revenue_expense",
        "reports_fin_receivables_aging",
        "reports_fin_payables_aging",
        "reports_fin_advance_payment",
        "reports_fin_payment_mode",
        "reports_fin_payment_collection",
        "reports_fin_balance_pending",
        "reports_fin_overdue_payment",
        "gstWiseRegister",
        "branchSalesRevenue",
        "branchExpenses",
        "branchProfitLoss",
        "branchOutstandingPayments",
        "branchCollectionSummary",
        "branchFinancialComparison",
        "bankCashBook",
        "bankWiseTransactions",
        "cashCollection",
        "bankReconciliation",
        "dailyCashBalance",
        "bankBalanceSummary",
        "digitalPaymentCollections",
        "salesCollection",
        "purchaseExpenses",
        "accountsReceivable",
        "accountsPayable",
        "paymentManagement",
        "pettyCash"
    )

    val INVENTORY_REPORT_KEYS = listOf(
        "invStockSummary",
        "invLowStockReorder",
        "invStockMovement",
        "invMaterialConsumption",
        "invValuation"
    )

    val LOGISTICS_REPORT_KEYS = listOf(
        "logDeliveryPerformance",
        "logShipmentTracking",
        "logReturnsRto",
        "logCodReconciliation"
    )

    val SERVICE_REPORT_KEYS = listOf(
        "customerFeedbackSummary",
        "complaintsEscalation",
        "servicePerformanceSla"
    )

    val HR_REPORT_KEYS = listOf(
        "hrAttendanceRegister",
        "hrPayrollRuns",
        "hrPieceRates",
        "hrReimbursements"
    )

    val IT_REPORT_KEYS = listOf(
        "itAssetRegister",
        "itServiceDesk",
        "itIntegrationSync",
        "itSystemBackup"
    )

    val SECURITY_REPORT_KEYS = listOf(
        "secIncidentsAlerts",
        "secAccessActivity",
        "secApiIntegrations"
    )

    val LEGAL_REPORT_KEYS = listOf(
        "legalContractsExpiry",
        "legalComplianceLicense",
        "legalCasesDisputes"
    )

    /**
     * Returns all permission keys belonging to a report hub route.
     */
    fun getCategoryKeysForRoute(route: String): List<String>? = when (route) {
        "reports_sales" -> SALES_REPORT_KEYS
        "reports_marketing" -> MARKETING_REPORT_KEYS
        "reports_finance" -> FINANCE_REPORT_KEYS
        "reports_inventory" -> INVENTORY_REPORT_KEYS
        "reports_logistics" -> LOGISTICS_REPORT_KEYS
        "reports_services" -> SERVICE_REPORT_KEYS
        "reports_human_resource" -> HR_REPORT_KEYS
        "reports_it" -> IT_REPORT_KEYS
        "reports_security" -> SECURITY_REPORT_KEYS
        "reports_legal" -> LEGAL_REPORT_KEYS
        else -> null
    }
}