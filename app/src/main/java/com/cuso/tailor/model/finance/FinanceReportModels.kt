@file:Suppress("unused")

package com.cuso.tailor.model.finance

import com.cuso.tailor.model.report.ReportPaginationDto
import com.cuso.tailor.model.sales.PaginationInfo
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// =============================================================================
// SHARED FINANCE SUB-MODELS
// =============================================================================

@Serializable
data class FinanceCustomerSummaryDto(
    val customerId: String = "",
    val customerCode: String = "",
    val customerName: String = "",
    val mobileNumber: String = ""
)

@Serializable
data class FinanceSupplierSummaryDto(
    val supplierId: String = "",
    val supplierCode: String = "",
    val supplierName: String = "",
    val mobileNumber: String = ""
)

@Serializable
data class FinanceLinkedDocumentDto(
    val invoiceId: String? = null,
    val invoiceNumber: String? = null,
    val salesOrderId: String? = null,
    val orderCode: String? = null
)

@Serializable
data class FinanceLinkedOrderDto(
    val salesOrderId: String? = null,
    val orderCode: String? = null
)

@Serializable
data class FinanceAgingBucketsDto(
    val days1To30: Double = 0.0,
    val days31To60: Double = 0.0,
    val days61To90: Double = 0.0,
    val daysOver90: Double = 0.0
)

// =============================================================================
// 1. REVENUE & EXPENSE SUMMARY REPORT (FINANCIAL OVERVIEW & P&L)
// =============================================================================

@Serializable
data class RevenueExpenseSummaryResponse(
    val success: Boolean = false,
    val message: String? = null,
    val data: List<RevenueExpenseItemDto> = emptyList(),
    val pagination: ReportPaginationDto? = null,
    val summary: RevenueExpenseSummaryDto? = null
)

@Serializable
data class RevenueExpenseItemDto(
    val accountId: String = "",
    val accountCode: String = "",
    val accountName: String = "",
    val accountType: String = "",
    val category: String = "",
    val netAmount: Double = 0.0,
    val currency: String = "INR"
)

@Serializable
data class RevenueExpenseSummaryDto(
    val totalRevenue: Double = 0.0,
    val totalExpense: Double = 0.0,
    val netProfit: Double = 0.0,
    val profitMargin: String = "0%",
    val currency: String = "INR"
)

// =============================================================================
// 2. RECEIVABLES AGING REPORT (AR AGING)
// =============================================================================

@Serializable
data class ReceivablesAgingResponse(
    val success: Boolean = false,
    val message: String? = null,
    val data: List<ReceivablesAgingItemDto> = emptyList(),
    val pagination: ReportPaginationDto? = null,
    val summary: ReceivablesAgingSummaryDto? = null
)

@Serializable
data class ReceivablesAgingItemDto(
    val customerId: String = "",
    val customerCode: String = "",
    val customerName: String = "",
    val mobileNumber: String = "",
    val status: String = "",
    val agingStatus: String = "",
    val totalReceivable: Double = 0.0,
    val totalOutstanding: Double = 0.0,
    val current: Double = 0.0,
    val days1To30: Double = 0.0,
    val days31To60: Double = 0.0,
    val days61To90: Double = 0.0,
    val daysOver90: Double = 0.0,
    val buckets: FinanceAgingBucketsDto? = null,
    val currency: String = "INR"
)

@Serializable
data class ReceivablesAgingSummaryDto(
    val totalReceivables: Double = 0.0,
    val totalCurrent: Double = 0.0,
    val totalOverdue: Double = 0.0,
    val buckets: FinanceAgingBucketsDto = FinanceAgingBucketsDto(),
    val currency: String = "INR",
    val asOfDate: String? = null
)

// =============================================================================
// 3. PAYABLES AGING REPORT (AP AGING)
// =============================================================================

@Serializable
data class PayablesAgingResponse(
    val success: Boolean = false,
    val message: String? = null,
    val data: List<PayablesAgingItemDto> = emptyList(),
    val pagination: ReportPaginationDto? = null,
    val summary: PayablesAgingSummaryDto? = null
)

@Serializable
data class PayablesAgingItemDto(
    val supplierId: String = "",
    val supplierCode: String = "",
    val supplierName: String = "",
    val mobileNumber: String = "",
    val status: String = "",
    val agingStatus: String = "",
    val totalPayable: Double = 0.0,
    val totalOutstanding: Double = 0.0,
    val current: Double = 0.0,
    val days1To30: Double = 0.0,
    val days31To60: Double = 0.0,
    val days61To90: Double = 0.0,
    val daysOver90: Double = 0.0,
    val buckets: FinanceAgingBucketsDto? = null,
    val currency: String = "INR"
)

@Serializable
data class PayablesAgingSummaryDto(
    val totalPayables: Double = 0.0,
    val totalCurrent: Double = 0.0,
    val totalOverdue: Double = 0.0,
    val buckets: FinanceAgingBucketsDto = FinanceAgingBucketsDto(),
    val currency: String = "INR",
    val asOfDate: String? = null
)

// =============================================================================
// 4. GST / TAX SUMMARY REPORT
// =============================================================================

@Serializable
data class GstSummaryResponse(
    val success: Boolean = false,
    val message: String? = null,
    val data: GstSummaryDataDto? = null
)

@Serializable
data class GstSummaryDataDto(
    val period: GstPeriodDto = GstPeriodDto(),
    val currency: String = "INR",
    val summary: GstOverviewSummaryDto = GstOverviewSummaryDto(),
    val outwardSupplies: GstOutwardSuppliesDto = GstOutwardSuppliesDto(),
    val inwardSupplies: GstInwardSuppliesDto = GstInwardSuppliesDto(),
    val rateBreakdown: List<GstRateBreakdownItemDto> = emptyList()
)

@Serializable
data class GstPeriodDto(
    val from: String = "",
    val to: String = ""
)

@Serializable
data class GstOverviewSummaryDto(
    val totalOutputTax: Double = 0.0,
    val totalInputTaxCredit: Double = 0.0,
    val netTaxPayable: Double = 0.0,
    val itcCarryForward: Double = 0.0
)

@Serializable
data class GstOutwardSuppliesDto(
    val grossSalesTax: Double = 0.0,
    val creditNotesAdjustment: Double = 0.0,
    val netOutputTax: Double = 0.0
)

@Serializable
data class GstInwardSuppliesDto(
    val purchaseBillsTax: Double = 0.0,
    val expensesTax: Double = 0.0,
    val vendorCreditsAdjustment: Double = 0.0,
    val netEligibleITC: Double = 0.0
)

@Serializable
data class GstRateBreakdownItemDto(
    val taxName: String = "",
    val ratePercent: Double = 0.0,
    val outputTaxable: Double = 0.0,
    val outputTax: Double = 0.0,
    val inputTaxable: Double = 0.0,
    val inputTax: Double = 0.0,
    val netTax: Double = 0.0,
    val taxType: String = "",
    val currency: String = "INR"
)

// =============================================================================
// 5. PAYMENT COLLECTION REPORT
// =============================================================================

@Serializable
data class PaymentCollectionReportResponse(
    val success: Boolean = false,
    val message: String? = null,
    val data: List<PaymentCollectionItemDto> = emptyList(),
    val pagination: ReportPaginationDto? = null,
    val summary: PaymentCollectionSummaryDto? = null
)

@Serializable
data class PaymentCollectionItemDto(
    val paymentId: String = "",
    val paymentNumber: String = "",
    val paymentDate: String? = null,
    val customer: FinanceCustomerSummaryDto = FinanceCustomerSummaryDto(),
    val paymentMode: String = "",
    val referenceNumber: String = "",
    val amount: Double = 0.0,
    val currency: String = "INR",
    val isAdvancePayment: Boolean = false,
    val unallocatedAmount: Double = 0.0,
    val linkedDocument: FinanceLinkedDocumentDto? = null,
    val depositedTo: String = "",
    val status: String = ""
)

@Serializable
data class PaymentCollectionSummaryDto(
    val totalCollected: Double = 0.0,
    val totalTransactions: Int = 0,
    val advanceCollected: Double = 0.0,
    val invoicePaymentsCollected: Double = 0.0,
    val currency: String = "INR",
    val byPaymentMode: List<FinancePaymentModeStatDto> = emptyList()
)

@Serializable
data class FinancePaymentModeStatDto(
    val mode: String = "",
    val totalAmount: Double = 0.0,
    val count: Int = 0
)

// =============================================================================
// 6. ADVANCE PAYMENT REPORT
// =============================================================================

@Serializable
data class AdvancePaymentReportResponse(
    val success: Boolean = false,
    val message: String? = null,
    val data: List<AdvancePaymentItemDto> = emptyList(),
    val pagination: ReportPaginationDto? = null,
    val summary: AdvancePaymentSummaryDto? = null
)

@Serializable
data class AdvancePaymentItemDto(
    val paymentId: String = "",
    val paymentNumber: String = "",
    val paymentDate: String? = null,
    val customer: FinanceCustomerSummaryDto = FinanceCustomerSummaryDto(),
    val amount: Double = 0.0,
    val unallocatedAmount: Double = 0.0,
    val currency: String = "INR",
    val paymentMode: String = "",
    val referenceNumber: String = "",
    val linkedOrder: FinanceLinkedOrderDto? = null,
    val status: String = ""
)

@Serializable
data class AdvancePaymentSummaryDto(
    val totalAdvanceCollected: Double = 0.0,
    val totalUnallocatedBalance: Double = 0.0,
    val totalTransactions: Int = 0,
    val currency: String = "INR"
)

// =============================================================================
// 7. PAYMENT MODE BREAKDOWN REPORT
// =============================================================================

@Serializable
data class PaymentModeReportResponse(
    val success: Boolean = false,
    val message: String? = null,
    val currency: String = "INR",
    val data: List<PaymentModeItemDto> = emptyList(),
    val collectionsByPaymentMode: List<PaymentModeBreakdownStatDto> = emptyList(),
    val paymentsByPaymentMode: List<PaymentModeBreakdownStatDto> = emptyList(),
    val pagination: ReportPaginationDto? = null,
    val summary: PaymentModeSummaryDto? = null
)

@Serializable
data class PaymentModeBreakdownStatDto(
    val paymentMode: String = "",
    val totalAmount: Double = 0.0,
    val transactionCount: Int = 0
)

@Serializable
data class PaymentModeItemDto(
    val paymentId: String = "",
    val paymentNumber: String = "",
    val paymentDate: String? = null,
    val paymentMode: String = "",
    val amount: Double = 0.0,
    val referenceNumber: String = "",
    val customer: FinanceCustomerSummaryDto? = null,
    val depositedTo: String = ""
)

@Serializable
data class PaymentModeSummaryDto(
    val totalIncomingCollections: Double = 0.0,
    val totalIncomingTransactions: Int = 0,
    val totalOutgoingPayments: Double = 0.0,
    val totalOutgoingTransactions: Int = 0,
    val netCashFlowFromPayments: Double = 0.0
)

// =============================================================================
// 8. BALANCE PENDING REPORT
// =============================================================================

@Serializable
data class BalancePendingReportResponse(
    val success: Boolean = false,
    val message: String? = null,
    val data: List<BalancePendingItemDto> = emptyList(),
    val pagination: ReportPaginationDto? = null,
    val summary: BalancePendingSummaryDto? = null
)

@Serializable
data class BalancePendingItemDto(
    val invoiceId: String = "",
    val invoiceNumber: String = "",
    val invoiceDate: String? = null,
    val dueDate: String? = null,
    val daysOverdue: Int = 0,
    val customer: FinanceCustomerSummaryDto = FinanceCustomerSummaryDto(),
    val grandTotal: Double = 0.0,
    val amountPaid: Double = 0.0,
    val balanceDue: Double = 0.0,
    val status: String = "",
    val currency: String = "INR"
)

@Serializable
data class BalancePendingSummaryDto(
    val totalPendingAmount: Double = 0.0,
    val totalUnpaidInvoices: Int = 0,
    val currency: String = "INR"
)

// =============================================================================
// 9. OVERDUE PAYMENT REPORT
// =============================================================================

@Serializable
data class OverduePaymentReportResponse(
    val success: Boolean = false,
    val message: String? = null,
    val currency: String = "INR",
    val data: List<OverduePaymentItemDto> = emptyList(),
    val supplierOverdueBills: List<OverduePaymentItemDto> = emptyList(),
    val pagination: ReportPaginationDto? = null,
    val summary: OverduePaymentSummaryDto? = null
)

@Serializable
data class OverduePaymentItemDto(
    val id: String = "",
    val invoiceId: String = "",
    val invoiceNumber: String = "",
    val invoiceDate: String? = null,
    val billId: String = "",
    val billNumber: String = "",
    val supplierBillReference: String = "",
    val billDate: String? = null,
    val documentId: String = "",
    val documentNumber: String = "",
    val partyType: String = "",
    val partyName: String = "",
    val partyCode: String = "",
    val mobileNumber: String = "",
    val customer: FinanceCustomerSummaryDto? = null,
    val supplier: FinanceSupplierSummaryDto? = null,
    val dueDate: String? = null,
    val daysOverdue: Int = 0,
    val grandTotal: Double = 0.0,
    val balanceDue: Double = 0.0,
    val status: String = "",
    val currency: String = "INR"
)

@Serializable
data class OverduePaymentSummaryDto(
    val totalCustomerOverdueAmount: Double = 0.0,
    val totalCustomerOverdueInvoices: Int = 0,
    val totalSupplierOverdueAmount: Double = 0.0,
    val totalSupplierOverdueBills: Int = 0,
    val netOverdueBalance: Double = 0.0
)

// =============================================================
// GST REPORTS DATA CLASSES
// =============================================================

data class GstItemDto(
    val hsnCode: String? = null,
    val description: String? = null,
    val unit: String? = null,
    val quantity: Double = 0.0,
    val rate: Double = 0.0,
    val taxableAmount: Double = 0.0,
    val cgst: Double = 0.0,
    val sgst: Double = 0.0,
    val igst: Double = 0.0,
    val totalTax: Double = 0.0,
    val lineTotal: Double = 0.0,
    val lineType: String? = null,
    val itcEligibility: String? = null
)

data class Gstr1ItemDto(
    val _id: String = "",
    val invoiceNumber: String = "",
    val invoiceDate: String = "",
    val customerName: String = "",
    val customerGstin: String = "",
    val placeOfSupply: String = "",
    val supplyType: String = "",
    val isReverseCharge: String = "",
    val taxableValue: Double = 0.0,
    val cgstAmount: Double = 0.0,
    val sgstAmount: Double = 0.0,
    val igstAmount: Double = 0.0,
    val totalTax: Double = 0.0,
    val invoiceValue: Double = 0.0,
    val items: List<GstItemDto> = emptyList()
)

data class Gstr1SummaryDto(
    val totalInvoices: Int = 0,
    val totalTaxableValue: Double = 0.0,
    val totalTaxAmount: Double = 0.0,
    val totalInvoiceValue: Double = 0.0,
    val b2bCount: Int = 0,
    val b2clCount: Int = 0,
    val b2csCount: Int = 0,
    val creditNotesCount: Int = 0
)

data class Gstr1Response(
    val success: Boolean = false,
    val message: String? = null,
    val data: List<Gstr1ItemDto> = emptyList(),
    val pagination: PaginationInfo? = null,
    val summary: Gstr1SummaryDto? = null
)

// GSTR-3B & Breakup & Tax Summary Shared Models
data class GstKpiDto(
    val totalOutputTax: Double? = null,
    val outputTaxGrowth: String? = null,
    val eligibleItc: Double? = null,
    val itcGrowth: String? = null,
    val netGstLiability: Double? = null,
    val liabilityGrowth: String? = null,
    val taxPaid: Double? = null,
    val taxPaidGrowth: String? = null,
    val totalCashPayable: Double? = null,
    val totalCgst: Double? = null,
    val cgstGrowth: String? = null,
    val totalSgst: Double? = null,
    val sgstGrowth: String? = null,
    val totalIgst: Double? = null,
    val igstGrowth: String? = null,
    val totalGst: Double? = null,
    val gstGrowth: String? = null,
    val totalSalesGst: Double? = null,
    val salesGstGrowth: String? = null,
    val totalPurchaseGst: Double? = null,
    val purchaseGstGrowth: String? = null,
    val outputGst: Double? = null,
    val outputGstGrowth: String? = null
)

data class GstSummaryTableRow(
    val particulars: String = "",
    val taxableValue: Double? = null,
    val igst: Double = 0.0,
    val cgst: Double = 0.0,
    val sgst: Double = 0.0,
    val totalGst: Double? = null
)

data class TaxPaymentDetailRow(
    val taxType: String = "",
    val totalLiability: Double = 0.0,
    val itcUtilized: Double = 0.0,
    val cashPayable: Double = 0.0,
    val taxPaid: Double = 0.0,
    val paymentDate: String? = null,
    val paymentStatus: String = ""
)

data class Gstr3bData(
    val success: Boolean = false,
    val kpis: GstKpiDto? = null,
    val gstSummaryTable: List<GstSummaryTableRow> = emptyList(),
    val taxPaymentDetailsTable: List<TaxPaymentDetailRow> = emptyList()
)

data class Gstr3bResponse(
    val success: Boolean = false,
    val message: String? = null,
    val data: Gstr3bData? = null
)

// Input GST Report
data class InputGstItemDto(
    val _id: String = "",
    val billNumber: String = "",
    val supplierBillReference: String = "",
    val billDate: String = "",
    val supplierInvoiceDate: String = "",
    val supplierName: String = "",
    val supplierGstin: String = "",
    val placeOfSupply: String = "",
    val taxType: String = "",
    val isReverseCharge: String = "",
    val taxableValue: Double = 0.0,
    val cgstAmount: Double = 0.0,
    val sgstAmount: Double = 0.0,
    val igstAmount: Double = 0.0,
    val totalTax: Double = 0.0,
    val billValue: Double = 0.0,
    val items: List<GstItemDto> = emptyList()
)

data class InputGstSummaryDto(
    val totalBills: Int = 0,
    val totalPurchaseValue: Double = 0.0,
    val totalTaxableValue: Double = 0.0,
    val totalCgst: Double = 0.0,
    val totalSgst: Double = 0.0,
    val totalIgst: Double = 0.0,
    val grossInputGst: Double = 0.0,
    val vendorCreditTaxReversal: Double = 0.0,
    val ineligibleItc17_5: Double = 0.0,
    val netEligibleItc: Double = 0.0
)

data class InputGstResponse(
    val success: Boolean = false,
    val message: String? = null,
    val data: List<InputGstItemDto> = emptyList(),
    val pagination: PaginationInfo? = null,
    val summary: InputGstSummaryDto? = null
)

// Output GST Report
data class OutputGstItemDto(
    val _id: String = "",
    val invoiceNumber: String = "",
    val invoiceDate: String = "",
    val customerName: String = "",
    val customerGstin: String = "",
    val placeOfSupply: String = "",
    val taxType: String = "",
    val isReverseCharge: String = "",
    val taxableValue: Double = 0.0,
    val cgstAmount: Double = 0.0,
    val sgstAmount: Double = 0.0,
    val igstAmount: Double = 0.0,
    val totalTax: Double = 0.0,
    val invoiceValue: Double = 0.0,
    val items: List<GstItemDto> = emptyList()
)

data class OutputGstSummaryDto(
    val totalInvoices: Int = 0,
    val totalInvoiceValue: Double = 0.0,
    val totalTaxableValue: Double = 0.0,
    val totalCgst: Double = 0.0,
    val totalSgst: Double = 0.0,
    val totalIgst: Double = 0.0,
    val totalOutputGst: Double = 0.0,
    val creditNoteTaxReversal: Double = 0.0,
    val netOutputGstPayable: Double = 0.0
)

data class OutputGstResponse(
    val success: Boolean = false,
    val message: String? = null,
    val data: List<OutputGstItemDto> = emptyList(),
    val pagination: PaginationInfo? = null,
    val summary: OutputGstSummaryDto? = null
)

// Tax Breakup Report
data class GstDistributionSlice(
    val label: String = "",
    val amount: Double = 0.0,
    val percentage: Double = 0.0,
    val color: String = ""
)

data class GstRateComparisonDto(
    val slab: String = "",
    val cgst: Double = 0.0,
    val sgst: Double = 0.0,
    val igst: Double = 0.0
)

data class GstBreakupByTypeDto(
    val gstType: String = "",
    val taxableValue: Double = 0.0,
    val gstAmount: Double = 0.0,
    val transactionCount: Int = 0,
    val percentageContribution: String = ""
)

data class GstBreakupTotalsDto(
    val taxableValue: Double = 0.0,
    val gstAmount: Double = 0.0,
    val transactionCount: Int = 0
)

data class GstBreakupData(
    val success: Boolean = false,
    val kpis: GstKpiDto? = null,
    val distribution: List<GstDistributionSlice> = emptyList(),
    val rateComparison: List<GstRateComparisonDto> = emptyList(),
    val breakupByType: List<GstBreakupByTypeDto> = emptyList(),
    val totals: GstBreakupTotalsDto? = null,
    val taxPaymentTable: List<TaxPaymentDetailRow> = emptyList()
)

data class GstBreakupResponse(
    val success: Boolean = false,
    val message: String? = null,
    val data: GstBreakupData? = null
)

// Tax Summary Report
data class TaxSummaryRateComparisonDto(
    val slab: String = "",
    val salesGst: Double = 0.0,
    val purchaseGst: Double = 0.0
)

data class RateWiseSummaryRow(
    val gstRate: String = "",
    val salesTaxableValue: Double = 0.0,
    val salesGstAmount: Double = 0.0,
    val purchaseTaxableValue: Double = 0.0,
    val purchaseGstAmount: Double = 0.0,
    val netGstDifference: Double = 0.0
)

data class RateWiseTotalsDto(
    val salesTaxableValue: Double = 0.0,
    val salesGstAmount: Double = 0.0,
    val purchaseTaxableValue: Double = 0.0,
    val purchaseGstAmount: Double = 0.0,
    val netGstDifference: Double = 0.0
)

data class TaxSummaryData(
    val success: Boolean = false,
    val kpis: GstKpiDto? = null,
    val distribution: List<GstDistributionSlice> = emptyList(),
    val rateComparison: List<TaxSummaryRateComparisonDto> = emptyList(),
    val rateWiseSummaryTable: List<RateWiseSummaryRow> = emptyList(),
    val rateWiseTotals: RateWiseTotalsDto? = null,
    val overallSummaryTable: List<GstSummaryTableRow> = emptyList()
)

data class TaxSummaryResponse(
    val success: Boolean = false,
    val message: String? = null,
    val data: TaxSummaryData? = null
)

data class GstBreakupResponseDto(
    val success: Boolean,
    val message: String,
    val data: GstBreakupData?
)

//data class GstBreakupData(
//    val success: Boolean,
//    val kpis: GstBreakupKpis?,
//    val distribution: List<GstDistributionItem>?,
//    val rateComparison: List<GstRateComparisonItem>?,
//    val breakupByType: List<GstBreakupByTypeItem>?,
//    val totals: GstBreakupTotals?,
//    val taxPaymentTable: List<GstTaxPaymentItem>?
//)

data class GstBreakupKpis(
    val totalCgst: Double?,
    val cgstGrowth: String?,
    val totalSgst: Double?,
    val sgstGrowth: String?,
    val totalIgst: Double?,
    val igstGrowth: String?,
    val totalGst: Double?,
    val gstGrowth: String?
)

data class GstDistributionItem(
    val label: String,
    val amount: Double,
    val percentage: Int,
    val color: String
)

data class GstRateComparisonItem(
    val slab: String,
    val cgst: Double,
    val sgst: Double,
    val igst: Double
)

data class GstBreakupByTypeItem(
    val gstType: String,
    val taxableValue: Double,
    val gstAmount: Double,
    val transactionCount: Int,
    val percentageContribution: String
)

data class GstBreakupTotals(
    val taxableValue: Double,
    val gstAmount: Double,
    val transactionCount: Int
)

data class GstTaxPaymentItem(
    val taxType: String,
    val totalLiability: Double,
    val itcUtilized: Double,
    val cashPayable: Double,
    val taxPaid: Double,
    val paymentDate: String?,
    val paymentStatus: String
)


data class GstTaxSummaryResponseDto(
    val success: Boolean,
    val message: String,
    val data: GstTaxSummaryData?
)

data class GstTaxSummaryData(
    val success: Boolean,
    val kpis: GstTaxSummaryKpis?,
    val distribution: List<GstDistributionItem>?,
    val rateComparison: List<GstTaxSummaryRateComp>?,
    val rateWiseSummaryTable: List<GstRateWiseSummaryItem>?,
    val rateWiseTotals: GstRateWiseTotals?,
    val overallSummaryTable: List<GstOverallSummaryItem>?
)

data class GstTaxSummaryKpis(
    val totalSalesGst: Double?,
    val salesGstGrowth: String?,
    val totalPurchaseGst: Double?,
    val purchaseGstGrowth: String?,
    val outputGst: Double?,
    val outputGstGrowth: String?,
    val eligibleItc: Double?,
    val itcGrowth: String?,
    val netGstLiability: Double?,
    val liabilityGrowth: String?
)

data class GstTaxSummaryRateComp(
    val slab: String,
    val salesGst: Double,
    val purchaseGst: Double
)

data class GstRateWiseSummaryItem(
    val gstRate: String,
    val salesTaxableValue: Double,
    val salesGstAmount: Double,
    val purchaseTaxableValue: Double,
    val purchaseGstAmount: Double,
    val netGstDifference: Double
)

data class GstRateWiseTotals(
    val salesTaxableValue: Double,
    val salesGstAmount: Double,
    val purchaseTaxableValue: Double,
    val purchaseGstAmount: Double,
    val netGstDifference: Double
)

data class GstOverallSummaryItem(
    val particulars: String,
    val taxableValue: Double?,
    val igst: Double,
    val cgst: Double,
    val sgst: Double,
    val totalGst: Double
)

data class ReportKpisDto(
    val totalValue: Double? = null,
    val totalSales: Double? = null,
    val salesGrowth: String? = null,
    val totalRevenue: Double? = null,
    val revenueGrowth: String? = null,
    val totalExpenses: Double? = null,
    val netProfit: Double? = null,
    val averageGrowth: String? = null,
    val totalOutstanding: Double? = null,
    val totalCollection: Double? = null,
    val cashCollection: Double? = null,
    val bankCollection: Double? = null,
    val upiCardCollection: Double? = null,
    val pendingCollection: Double? = null,
    val totalInvoices: Int? = null,
    val invoicesGrowth: String? = null,
    val highestRevenueBranch: String? = null,
    val highestBranchGrowth: String? = null
)

// You can map the JSON responses to these DTOs following the exact structure you provided.
// Example:
@Serializable
data class GstSalesPurchaseKpisDto(
    val totalValue: Double = 0.0,
    val valueGrowth: String = "",
    val totalTaxable: Double = 0.0,
    val taxableGrowth: String = "",
    val totalGst: Double = 0.0,
    val gstGrowth: String = "",
    val totalCount: Int = 0,
    val countGrowth: String = ""
)

@Serializable
data class GstSalesPurchaseRateComparisonDto(
    val slab: String = "",
    val salesGst: Double = 0.0,
    val purchaseGst: Double = 0.0
)

@Serializable
data class GstSalesPurchaseItemDto(
    val _id: String = "",
    val date: String = "",
    val invoiceNumber: String = "",
    val branch: String = "",
    val customerName: String = "",
    val productName: String = "",
    val quantity: Int = 0,
    val taxableValue: Double = 0.0,
    val totalTax: Double = 0.0,
    val grandTotal: Double = 0.0
)

@Serializable
data class GstSalesPurchaseResponse(
    val success: Boolean = false,
    val message: String = "",
    val kpis: GstSalesPurchaseKpisDto? = null,
    val distribution: List<GstDistributionSlice> = emptyList(),
    val rateComparison: List<GstSalesPurchaseRateComparisonDto> = emptyList(),
    val data: List<GstSalesPurchaseItemDto> = emptyList(),
    val pagination: PaginationInfo? = null
)
@Serializable
data class BranchComparisonChartDto(
    val branch: String = "",
    val grossSales: Double = 0.0,
    val netRevenue: Double = 0.0
)

data class BranchPerformanceResponse(
    val success: Boolean = false,
    val message: String = "",
    val kpis: ReportKpisDto? = null,
    val comparisonChart: List<BranchComparisonChartDto> = emptyList(),
    val data: List<BranchSalesRowDto> = emptyList(),
    val pagination: PaginationInfo? = null
)
data class PnlSummaryResponse(
    val success: Boolean,
    val message: String,
    val kpis: ReportKpisDto,
    val data: List<Any>,
    val pagination: PaginationInfo
)
data class OutstandingPaymentResponse(
    val success: Boolean,
    val message: String,
    val kpis: ReportKpisDto,
    val data: List<Any>,
    val pagination: PaginationInfo
)
@Serializable
data class BranchCollectionComparisonDto(
    val branch: String = "",
    val collected: Double = 0.0,
    val pending: Double = 0.0
)

data class CollectionSummaryResponse(
    val success: Boolean = false,
    val message: String = "",
    val kpis: ReportKpisDto? = null,
    val paymentModeBreakdown: List<PaymentModeStatItem> = emptyList(),
    val comparisonChart: List<BranchCollectionComparisonDto> = emptyList(),
    val data: List<PaymentReceiptRowDto> = emptyList(),
    val pagination: PaginationInfo? = null
)
@Serializable
data class PerformanceRevenueTrendItemDto(
    val slab: String = "",
    val revenue: Double = 0.0
)

@Serializable
data class PerformanceExpensesItemDto(
    val slab: String = "",
    val expenses: Double = 0.0
)

@Serializable
data class PerformanceProfitTrendItemDto(
    val slab: String = "",
    val netProfit: Double = 0.0
)

@Serializable
data class PerformanceComparisonChartsDto(
    val monthlyRevenueTrend: List<PerformanceRevenueTrendItemDto> = emptyList(),
    val branchRevenueComparison: List<PerformanceRevenueTrendItemDto> = emptyList(),
    val monthlyExpensesComparison: List<PerformanceExpensesItemDto> = emptyList(),
    val profitTrend: List<PerformanceProfitTrendItemDto> = emptyList()
)

data class PerformanceComparisonResponse(
    val success: Boolean = false,
    val message: String = "",
    val viewMode: String = "monthly",
    val kpis: ReportKpisDto? = null,
    val charts: PerformanceComparisonChartsDto? = null,
    val data: List<PerformanceComparisonRowDto> = emptyList(),
    val pagination: PaginationInfo? = null
)


@Serializable
data class BranchSalesRowDto(
    val _id: String = "",
    val branchId: String = "",
    val branchName: String = "",
    val branchCode: String = "",
    val totalInvoices: Int = 0,
    val grossSales: Double = 0.0,
    val discount: Double = 0.0,
    val taxableValue: Double = 0.0,
    val gstAmount: Double = 0.0,
    val netRevenue: Double = 0.0
)

@Serializable
data class BranchPnlRowDto(
    val branchId: String = "",
    val branchName: String = "",
    val branchCode: String = "",
    val totalRevenue: Double = 0.0,
    val costOfSales: Double = 0.0,
    val grossProfit: Double = 0.0,
    val operatingExpenses: Double = 0.0,
    val otherIncome: Double = 0.0,
    val netProfitLoss: Double = 0.0
)

@Serializable
data class BranchOutstandingRowDto(
    val branchName: String = "",
    val customerName: String = "",
    val invoiceNumber: String = "",
    val invoiceDate: String = "",
    val dueDate: String = "",
    val invoiceAmount: Double = 0.0,
    val paidAmount: Double = 0.0,
    val outstandingAmount: Double = 0.0,
    val paymentStatus: String = "Overdue"
)

@Serializable
data class PaymentReceiptRowDto(
    val branchName: String = "",
    val customerName: String = "",
    val receiptNumber: String = "",
    val date: String = "",
    val paymentMode: String = "",
    val referenceTransactionId: String = "",
    val paymentType: String = "",
    val linkedTo: String = "",
    val amountCollected: Double = 0.0
)

@Serializable
data class PaymentModeStatItem(
    val mode: String = "",
    val amount: Double = 0.0,
    val percentage: Int = 0
)

@Serializable
data class PerformanceComparisonRowDto(
    val _id: String = "",
    val branchName: String = "",
    val branchCode: String = "",
    val period: String = "",
    val totalSales: Double = 0.0,
    val totalRevenue: Double = 0.0,
    val totalExpenses: Double = 0.0,
    val netProfit: Double? = null,
    val netProfitLoss: Double = 0.0,
    val previousPeriodRevenue: Double = 0.0,
    val growthPercentage: String = "+0%"
)

// =============================================================================
// 1. BANK BOOK & CASH BOOK REPORT
// =============================================================================

@Serializable
data class BankCashBookKpisDto(
    val openingBalance: Double = 0.0,
    val openingGrowth: String = "0.0%",
    val totalReceipts: Double = 0.0,
    val receiptsGrowth: String = "0.0%",
    val totalPayments: Double = 0.0,
    val paymentsGrowth: String = "0.0%",
    val closingBalance: Double = 0.0,
    val closingGrowth: String = "0.0%"
)

@Serializable
data class BankCashBookItemDto(
    val _id: String = "",
    val rawDate: String = "",
    val date: String = "",
    val voucherNumber: String = "",
    val bankName: String = "",
    val transactionDescription: String = "",
    val type: String = "",
    val depositAmt: Double = 0.0,
    val withdrawalAmt: Double = 0.0,
    val referenceNumber: String = "",
    val depositAmtFormatted: Double? = null,
    val withdrawalAmtFormatted: Double? = null,
    val runningBalance: Double = 0.0
)

data class BankCashBookResponse(
    val success: Boolean = false,
    val message: String = "",
    val kpis: BankCashBookKpisDto? = null,
    val data: List<BankCashBookItemDto> = emptyList(),
    val pagination: PaginationInfo? = null
)

// =============================================================================
// 2. BANK-WISE TRANSACTION REPORT
// =============================================================================

@Serializable
data class BankWiseTransactionKpisDto(
    val totalBankBalance: Double = 0.0,
    val balanceGrowth: String = "0.0%",
    val totalDeposits: Double = 0.0,
    val depositsGrowth: String = "0.0%",
    val totalWithdrawals: Double = 0.0,
    val withdrawalsGrowth: String = "0.0%",
    val totalTransactions: Int = 0,
    val transactionsGrowth: String = "0.0%"
)

@Serializable
data class BankWiseAccountCardDto(
    val _id: String = "",
    val bankName: String = "",
    val accountDisplayName: String = "",
    val accountNumberMasked: String = "",
    val currentBalance: Double = 0.0
)

@Serializable
data class BankWiseTransactionItemDto(
    val _id: String = "",
    val bankAccountId: String = "",
    val rawDate: String = "",
    val transactionDate: String = "",
    val bankName: String = "",
    val accountDisplayName: String = "",
    val accountNumMasked: String = "",
    val transactionId: String = "",
    val voucherNum: String = "",
    val description: String = "",
    val transactionType: String = "",
    val depositAmt: Double = 0.0,
    val withdrawalAmt: Double = 0.0,
    val runningBalance: Double = 0.0,
    val status: String = ""
)

data class BankWiseTransactionResponse(
    val success: Boolean = false,
    val message: String = "",
    val kpis: BankWiseTransactionKpisDto? = null,
    val bankCards: List<BankWiseAccountCardDto> = emptyList(),
    val data: List<BankWiseTransactionItemDto> = emptyList(),
    val pagination: PaginationInfo? = null
)

// =============================================================================
// 3. CASH COLLECTION REPORT
// =============================================================================

@Serializable
data class CashCollectionKpisDto(
    val totalCashCollection: Double = 0.0,
    val cashGrowth: String = "0.0%",
    val totalTransactions: Int = 0,
    val transactionsGrowth: String = "0.0%",
    val totalCustomers: Int = 0,
    val customersGrowth: String = "0.0%",
    val pendingCashDeposits: Double = 0.0,
    val pendingGrowth: String = "0.0%"
)

@Serializable
data class CashCollectionItemDto(
    val _id: String = "",
    val collectionDate: String = "",
    val rawDate: String = "",
    val receiptNum: String = "",
    val branchName: String = "",
    val customerName: String = "",
    val invoiceNumber: String = "",
    val collectedBy: String = "",
    val invoiceAmount: Double = 0.0,
    val previousPaidAmt: Double = 0.0,
    val cashReceived: Double = 0.0,
    val balanceAmt: Double = 0.0,
    val status: String = "",
    val customerMobile: String = "",
    val notes: String = ""
)

data class CashCollectionReportResponse(
    val success: Boolean = false,
    val message: String = "",
    val kpis: CashCollectionKpisDto? = null,
    val data: List<CashCollectionItemDto> = emptyList(),
    val pagination: PaginationInfo? = null
)

// =============================================================================
// 4. BANK RECONCILIATION STATEMENT
// =============================================================================

@Serializable
data class ReconciliationSelectedBankDto(
    val _id: String = "",
    val name: String = "",
    val bankName: String = ""
)

@Serializable
data class BankReconciliationKpisDto(
    val systemBankBalance: Double = 0.0,
    val systemBalanceGrowth: String = "0.0%",
    val statementBalance: Double = 0.0,
    val statementBalanceGrowth: String = "0.0%",
    val matchedTransactions: Int = 0,
    val matchedGrowth: String = "0.0%",
    val unmatchedTransactions: Int = 0,
    val unmatchedGrowth: String = "0.0%",
    val differenceAmount: Double = 0.0,
    val differenceGrowth: String = "0.0%"
)

@Serializable
data class ReconciliationStatementInfoDto(
    val fileName: String = "",
    val importDate: String = "",
    val bankName: String = "",
    val accountDisplayName: String = "",
    val status: String = ""
)

@Serializable
data class BankReconciliationItemDto(
    val _id: String = "",
    val transactionDate: String = "",
    val description: String = "",
    val systemVoucherNum: String = "",
    val bankRefUtr: String = "",
    val systemAmt: Double = 0.0,
    val bankStatementAmt: Double = 0.0,
    val difference: Double = 0.0,
    val status: String = ""
)

data class BankReconciliationReportResponse(
    val success: Boolean = false,
    val message: String = "",
    val selectedBankAccount: ReconciliationSelectedBankDto? = null,
    val kpis: BankReconciliationKpisDto? = null,
    val statementInfo: ReconciliationStatementInfoDto? = null,
    val data: List<BankReconciliationItemDto> = emptyList(),
    val pagination: PaginationInfo? = null
)

// =============================================================================
// 5. DAILY CASH BALANCE REPORT
// =============================================================================

@Serializable
data class DailyCashBalanceKpisDto(
    val openingCashBalance: Double = 0.0,
    val openingGrowth: String = "0.0%",
    val totalCashReceived: Double = 0.0,
    val receivedGrowth: String = "0.0%",
    val totalCashPaid: Double = 0.0,
    val paidGrowth: String = "0.0%",
    val bankDeposit: Double = 0.0,
    val bankDepositGrowth: String = "0.0%",
    val closingCashBalance: Double = 0.0,
    val closingGrowth: String = "0.0%"
)

@Serializable
data class DailyCashSummaryItemDto(
    val _id: String = "",
    val date: String = "",
    val branchName: String = "",
    val openingBalance: Double = 0.0,
    val cashCollection: Double = 0.0,
    val otherCashReceipts: Double = 0.0,
    val cashExpenses: Double = 0.0,
    val cashPayments: Double = 0.0,
    val bankDeposit: Double = 0.0,
    val closingBalance: Double = 0.0
)

@Serializable
data class DailyCashTransactionItemDto(
    val _id: String = "",
    val rawDate: String = "",
    val date: String = "",
    val voucherNumber: String = "",
    val description: String = "",
    val transactionType: String = "",
    val cashIn: Double = 0.0,
    val cashOut: Double = 0.0,
    val branchName: String = "",
    val enteredBy: String = "",
    val runningBalance: Double = 0.0
)

data class DailyCashBalanceReportResponse(
    val success: Boolean = false,
    val message: String = "",
    val kpis: DailyCashBalanceKpisDto? = null,
    val dailySummary: List<DailyCashSummaryItemDto> = emptyList(),
    val data: List<DailyCashTransactionItemDto> = emptyList(),
    val pagination: PaginationInfo? = null
)

// =============================================================================
// 6. BANK BALANCE SUMMARY REPORT
// =============================================================================

@Serializable
data class BankBalanceSummaryKpisDto(
    val totalBankBalance: Double = 0.0,
    val balanceGrowth: String = "0.0%",
    val totalBankAccounts: Int = 0,
    val accountsGrowth: String = "0.0%",
    val totalDeposits: Double = 0.0,
    val depositsGrowth: String = "0.0%",
    val totalWithdrawals: Double = 0.0,
    val withdrawalsGrowth: String = "0.0%"
)

@Serializable
data class BankBalanceAccountCardDto(
    val _id: String = "",
    val bankName: String = "",
    val accountType: String = "",
    val subtitle: String = "",
    val maskedAccount: String = "",
    val availableBalance: Double = 0.0
)

@Serializable
data class BankBalanceAccountRowDto(
    val _id: String = "",
    val bankName: String = "",
    val accountName: String = "",
    val accountNum: String = "",
    val branchName: String = "",
    val branchCode: String = "",
    val accountType: String = "",
    val rawAccountType: String = "",
    val openingBalance: Double = 0.0,
    val totalDeposits: Double = 0.0,
    val totalWithdrawals: Double = 0.0,
    val closingBalance: Double = 0.0,
    val status: String = "",
    val currency: String = "INR",
    val routingValue: String = "",
    val routingType: String = "",
    val bankBranchName: String = ""
)

data class BankBalanceSummaryReportResponse(
    val success: Boolean = false,
    val message: String = "",
    val kpis: BankBalanceSummaryKpisDto? = null,
    val bankCards: List<BankBalanceAccountCardDto> = emptyList(),
    val data: List<BankBalanceAccountRowDto> = emptyList(),
    val pagination: PaginationInfo? = null
)

// =============================================================================
// 7. DIGITAL PAYMENT COLLECTION REPORT
// =============================================================================

@Serializable
data class DigitalCollectionKpisDto(
    val totalDigitalCollection: Double = 0.0,
    val totalGrowth: String = "0.0%",
    val upiCollection: Double = 0.0,
    val upiGrowth: String = "0.0%",
    val debitCardCollection: Double = 0.0,
    val dcGrowth: String = "0.0%",
    val creditCardCollection: Double = 0.0,
    val ccGrowth: String = "0.0%",
    val otherDigitalCollection: Double = 0.0,
    val otherGrowth: String = "0.0%",
    val successfulTransactions: Int = 0,
    val successGrowth: String = "0.0%",
    val failedTransactions: Int = 0,
    val failedGrowth: String = "0.0%"
)

@Serializable
data class DigitalPaymentModeSummaryDto(
    val mode: String = "",
    val txCount: Int = 0,
    val gross: Double = 0.0,
    val charges: Double = 0.0,
    val net: Double = 0.0
)

@Serializable
data class DigitalPaymentTransactionItemDto(
    val _id: String = "",
    val date: String = "",
    val branchName: String = "",
    val customerName: String = "",
    val invoiceNumber: String = "",
    val paymentMode: String = "",
    val paymentProvider: String = "",
    val transactionId: String = "",
    val grossAmount: Double = 0.0,
    val charges: Double = 0.0,
    val netSettlement: Double = 0.0,
    val paymentStatus: String = ""
)

data class DigitalCollectionReportResponse(
    val success: Boolean = false,
    val message: String = "",
    val kpis: DigitalCollectionKpisDto? = null,
    val paymentModeSummary: List<DigitalPaymentModeSummaryDto> = emptyList(),
    val data: List<DigitalPaymentTransactionItemDto> = emptyList(),
    val pagination: PaginationInfo? = null
)


// =============================================================================
// 1. SALES & COLLECTION REPORT
// =============================================================================

@Serializable
data class AdditionalSalesCollectionKpisDto(
    val totalSales: Double = 0.0,
    val salesGrowth: String = "0.0%",
    val totalCollection: Double = 0.0,
    val collectionGrowth: String = "0.0%",
    val pendingCollection: Double = 0.0,
    val pendingGrowth: String = "0.0%",
    val collectionPercentage: Double = 0.0,
    val percentageGrowth: String = "0.0%"
)

@Serializable
data class AdditionalSalesCollectionItemDto(
    val _id: String = "",
    val date: String = "",
    val rawDate: String = "",
    val invoiceNumber: String = "",
    val customerName: String = "",
    val branchName: String = "",
    val totalSalesAmt: Double = 0.0,
    val collectedAmt: Double = 0.0,
    val pendingAmt: Double = 0.0,
    val paymentMode: String = "",
    val status: String = ""
)

data class AdditionalSalesCollectionResponse(
    val success: Boolean = false,
    val message: String = "",
    val kpis: AdditionalSalesCollectionKpisDto? = null,
    val data: List<AdditionalSalesCollectionItemDto> = emptyList(),
    val pagination: PaginationInfo? = null
)

// =============================================================================
// 2. PURCHASE & EXPENSES REPORT
// =============================================================================

@Serializable
data class AdditionalPurchaseExpensesKpisDto(
    val totalPurchaseAmount: Double = 0.0,
    val purchaseGrowth: String = "0.0%",
    val totalExpenses: Double = 0.0,
    val expensesGrowth: String = "0.0%",
    val paidAmount: Double = 0.0,
    val paidGrowth: String = "0.0%",
    val pendingAmount: Double = 0.0,
    val pendingGrowth: String = "0.0%"
)

@Serializable
data class AdditionalPurchaseExpenseItemDto(
    val _id: String = "",
    val billVoucherNum: String = "",
    val type: String = "",
    val date: String = "",
    val supplierPayeeName: String = "",
    val branchName: String = "",
    val billAmount: Double = 0.0,
    val taxAmount: Double = 0.0,
    val totalAmount: Double = 0.0,
    val paidAmount: Double = 0.0,
    val pendingAmount: Double = 0.0,
    val paymentStatus: String = ""
)

data class AdditionalPurchaseExpensesResponse(
    val success: Boolean = false,
    val message: String = "",
    val kpis: AdditionalPurchaseExpensesKpisDto? = null,
    val data: List<AdditionalPurchaseExpenseItemDto> = emptyList(),
    val pagination: PaginationInfo? = null
)

// =============================================================================
// 3. ACCOUNTS RECEIVABLE REPORT
// =============================================================================

@Serializable
data class AdditionalAgingBucketDto(
    val amount: Double = 0.0,
    val count: Int = 0,
    val growth: String = "0.0%"
)

@Serializable
data class AdditionalArBucketsDto(
    val days0To30: AdditionalAgingBucketDto = AdditionalAgingBucketDto(),
    val days31To60: AdditionalAgingBucketDto = AdditionalAgingBucketDto(),
    val days61To90: AdditionalAgingBucketDto = AdditionalAgingBucketDto(),
    val daysAbove90: AdditionalAgingBucketDto = AdditionalAgingBucketDto()
)

@Serializable
data class AdditionalAccountsReceivableKpisDto(
    val totalReceivable: Double = 0.0,
    val receivableGrowth: String = "0.0%",
    val totalOutstanding: Double = 0.0,
    val outstandingGrowth: String = "0.0%",
    val overdueAmount: Double = 0.0,
    val overdueGrowth: String = "0.0%",
    val customersWithPending: Int = 0,
    val customersGrowth: String = "0.0%",
    val buckets: AdditionalArBucketsDto = AdditionalArBucketsDto()
)

@Serializable
data class AdditionalAccountsReceivableItemDto(
    val _id: String = "",
    val customerName: String = "",
    val invoiceNumber: String = "",
    val invoiceDate: String = "",
    val dueDate: String = "",
    val branchName: String = "",
    val invoiceAmt: Double = 0.0,
    val paidAmt: Double = 0.0,
    val outstandingAmt: Double = 0.0,
    val overdueDays: Int = 0,
    val ageingCategory: String = "",
    val paymentStatus: String = ""
)

data class AdditionalAccountsReceivableResponse(
    val success: Boolean = false,
    val message: String = "",
    val kpis: AdditionalAccountsReceivableKpisDto? = null,
    val data: List<AdditionalAccountsReceivableItemDto> = emptyList(),
    val pagination: PaginationInfo? = null
)

// =============================================================================
// 4. ACCOUNTS PAYABLE REPORT
// =============================================================================

@Serializable
data class AdditionalApBucketsDto(
    val notDue: AdditionalAgingBucketDto = AdditionalAgingBucketDto(),
    val days0To30: AdditionalAgingBucketDto = AdditionalAgingBucketDto(),
    val days31To60: AdditionalAgingBucketDto = AdditionalAgingBucketDto(),
    val days61To90: AdditionalAgingBucketDto = AdditionalAgingBucketDto(),
    val daysAbove90: AdditionalAgingBucketDto = AdditionalAgingBucketDto()
)

@Serializable
data class AdditionalAccountsPayableKpisDto(
    val totalPayable: Double = 0.0,
    val payableGrowth: String = "0.0%",
    val totalPaid: Double = 0.0,
    val paidGrowth: String = "0.0%",
    val overdueAmount: Double = 0.0,
    val overdueGrowth: String = "0.0%",
    val overduePayments: Int = 0,
    val overdueCountGrowth: String = "0.0%",
    val buckets: AdditionalApBucketsDto = AdditionalApBucketsDto()
)

@Serializable
data class AdditionalAccountsPayableItemDto(
    val _id: String = "",
    val supplierName: String = "",
    val billNumber: String = "",
    val billDate: String = "",
    val dueDate: String = "",
    val branchName: String = "",
    val billAmt: Double = 0.0,
    val paidAmt: Double = 0.0,
    val outstandingAmt: Double = 0.0,
    val overdueDays: Int = 0,
    val status: String = ""
)

data class AdditionalAccountsPayableResponse(
    val success: Boolean = false,
    val message: String = "",
    val kpis: AdditionalAccountsPayableKpisDto? = null,
    val data: List<AdditionalAccountsPayableItemDto> = emptyList(),
    val pagination: PaginationInfo? = null
)

// =============================================================================
// 5. PAYMENT MANAGEMENT REPORT
// =============================================================================

@Serializable
data class AdditionalPaymentManagementKpisDto(
    val totalPayments: Double = 0.0,
    val paymentsGrowth: String = "0.0%",
    val cashTransactions: Double = 0.0,
    val cashGrowth: String = "0.0%",
    val digitalPayments: Double = 0.0,
    val digitalGrowth: String = "0.0%",
    val bankTransfers: Double = 0.0,
    val bankGrowth: String = "0.0%",
    val failedPending: Int = 0,
    val failedGrowth: String = "0.0%"
)

@Serializable
data class AdditionalPaymentManagementItemDto(
    val _id: String = "",
    val date: String = "",
    val rawDate: String = "",
    val transactionId: String = "",
    val referenceNumber: String = "",
    val partyName: String = "",
    val partyType: String = "",
    val branchName: String = "",
    val transactionType: String = "",
    val paymentMode: String = "",
    val rawPaymentMode: String = "",
    val amount: Double = 0.0,
    val bankUpiDetails: String = "",
    val transactionStatus: String = ""
)

data class AdditionalPaymentManagementResponse(
    val success: Boolean = false,
    val message: String = "",
    val kpis: AdditionalPaymentManagementKpisDto? = null,
    val data: List<AdditionalPaymentManagementItemDto> = emptyList(),
    val pagination: PaginationInfo? = null
)

// =============================================================================
// 6. PETTY CASH MANAGEMENT REPORT
// =============================================================================

@Serializable
data class AdditionalPettyCashKpisDto(
    val openingCashBalance: Double = 0.0,
    val openingGrowth: String = "0.0%",
    val totalCashReceived: Double = 0.0,
    val receivedGrowth: String = "0.0%",
    val totalCashExpenses: Double = 0.0,
    val expensesGrowth: String = "0.0%",
    val closingCashBalance: Double = 0.0,
    val closingGrowth: String = "0.0%"
)

@Serializable
data class AdditionalPettyCashItemDto(
    val _id: String = "",
    val date: String = "",
    val entryId: String = "",
    val branchName: String = "",
    val cashierName: String = "",
    val transactionType: String = "",
    val expenseCategory: String = "",
    val description: String = "",
    val cashReceived: Double = 0.0,
    val cashPaid: Double = 0.0,
    val closingBalance: Double = 0.0
)

data class AdditionalPettyCashResponse(
    val success: Boolean = false,
    val message: String = "",
    val kpis: AdditionalPettyCashKpisDto? = null,
    val data: List<AdditionalPettyCashItemDto> = emptyList(),
    val pagination: PaginationInfo? = null
)

// =============================================================================
// BALANCE SHEET MODEL
// =============================================================================
@Serializable
data class BalanceSheetKpisDto(
    val totalAssets: Double = 0.0,
    val assetsGrowth: String = "0.0%",
    val totalLiabilities: Double = 0.0,
    val liabilitiesGrowth: String = "0.0%",
    val totalCapital: Double = 0.0,
    val capitalGrowth: String = "0.0%",
    val balanceDifference: Double = 0.0,
    val differenceGrowth: String = "0.0%"
)

@Serializable
data class BalanceSheetLineItem(
    val name: String = "",
    val amount: Double = 0.0
)

@Serializable
data class BalanceSheetSubGroup(
    val title: String = "",
    val total: Double = 0.0,
    val items: List<BalanceSheetLineItem> = emptyList()
)

@Serializable
data class BalanceSheetGroup(
    val title: String = "",
    val total: Double = 0.0,
    val items: List<BalanceSheetLineItem> = emptyList(),
    val subGroups: Map<String, BalanceSheetSubGroup>? = null
)

@Serializable
data class BalanceSheetAssetsDto(
    val fixedAssets: BalanceSheetGroup = BalanceSheetGroup(),
    val currentAssets: BalanceSheetGroup = BalanceSheetGroup()
)

@Serializable
data class BalanceSheetLiabilitiesDto(
    val ownersCapital: BalanceSheetGroup = BalanceSheetGroup(),
    val accountsPayable: BalanceSheetGroup = BalanceSheetGroup(),
    val loansAndBorrowings: BalanceSheetGroup = BalanceSheetGroup(),
    val outstandingExpenses: BalanceSheetGroup = BalanceSheetGroup(),
    val otherLiabilities: BalanceSheetGroup = BalanceSheetGroup()
)

@Serializable
data class BalanceSheetSummaryDto(
    val totalAssets: Double = 0.0,
    val totalLiabilities: Double = 0.0,
    val totalEquity: Double = 0.0,
    val totalLiabilitiesAndCapital: Double = 0.0,
    val isBalanced: Boolean = true
)

@Serializable
data class BalanceSheetResponse(
    val success: Boolean = false,
    val message: String = "",
    val asOfDate: String = "",
    val kpis: BalanceSheetKpisDto = BalanceSheetKpisDto(),
    val assets: BalanceSheetAssetsDto = BalanceSheetAssetsDto(),
    val liabilitiesAndCapital: BalanceSheetLiabilitiesDto = BalanceSheetLiabilitiesDto(),
    val summary: BalanceSheetSummaryDto = BalanceSheetSummaryDto()
)

// =============================================================================
// CASH FLOW REPORT MODEL
// =============================================================================
@Serializable
data class CashFlowReportKpisDto(
    val openingBalance: Double = 0.0,
    val openingGrowth: String = "0.0%",
    val netCashFlow: Double = 0.0,
    val netGrowth: String = "0.0%",
    val totalInflow: Double = 0.0,
    val inflowGrowth: String = "0.0%",
    val totalOutflow: Double = 0.0,
    val outflowGrowth: String = "0.0%",
    val closingBalance: Double = 0.0,
    val closingGrowth: String = "0.0%"
)

@Serializable
data class CashFlowActivityBreakdownDto(
    val total: Double = 0.0,
    val customerCollections: Double? = null,
    val otherOperatingReceipts: Double? = null,
    val supplierPayments: Double? = null,
    val salaryPayments: Double? = null,
    val operatingExpenses: Double? = null,
    val assetPurchases: Double? = null,
    val assetSales: Double? = null,
    val capitalIntroduced: Double? = null,
    val loanRepayment: Double? = null
)

@Serializable
data class CashFlowBreakdownDto(
    val operating: CashFlowActivityBreakdownDto = CashFlowActivityBreakdownDto(),
    val investing: CashFlowActivityBreakdownDto = CashFlowActivityBreakdownDto(),
    val financing: CashFlowActivityBreakdownDto = CashFlowActivityBreakdownDto()
)

@Serializable
data class CashFlowMonthlyComparisonDto(
    val month: String = "",
    val inflow: Double = 0.0,
    val outflow: Double = 0.0
)

@Serializable
data class CashFlowEntry(
    @SerialName("_id") val id: String = "",
    val date: String = "",
    val particulars: String = "",
    val activityType: String = "",
    val subCategory: String = "",
    val transactionRefer: String = "",
    val cashInflow: Double = 0.0,
    val cashOutflow: Double = 0.0,
    val netAmount: Double = 0.0,
    val branchName: String = "",
    val branchId: String? = null,
    val rawDate: String = ""
)

@Serializable
data class CashFlowReportResponse(
    val success: Boolean = false,
    val message: String = "",
    val kpis: CashFlowReportKpisDto = CashFlowReportKpisDto(),
    val breakdown: CashFlowBreakdownDto = CashFlowBreakdownDto(),
    val monthlyComparison: List<CashFlowMonthlyComparisonDto> = emptyList(),
    val data: List<CashFlowEntry> = emptyList(),
    val pagination: PaginationInfo? = null
)

// =============================================================================
// TRIAL BALANCE REPORT MODEL
// =============================================================================
@Serializable
data class TrialBalanceReportKpisDto(
    val totalDebit: Double = 0.0,
    val debitGrowth: String = "0.0%",
    val totalCredit: Double = 0.0,
    val creditGrowth: String = "0.0%",
    val difference: Double = 0.0,
    val diffGrowth: String = "0.0%",
    val totalLedgers: Int = 0,
    val ledgersGrowth: String = "0.0%"
)

@Serializable
data class TrialBalanceReportTotalsDto(
    val totalOpeningDebit: Double = 0.0,
    val totalOpeningCredit: Double = 0.0,
    val totalPeriodDebit: Double = 0.0,
    val totalPeriodCredit: Double = 0.0,
    val totalClosingDebit: Double = 0.0,
    val totalClosingCredit: Double = 0.0,
    val difference: Double = 0.0
)

@Serializable
data class TrialBalanceReportItemDto(
    @SerialName("_id") val id: String = "",
    val code: String = "",
    val name: String = "",
    val ledgerGroup: String = "",
    val accountType: String = "",
    val openingDebit: Double = 0.0,
    val openingCredit: Double = 0.0,
    val periodDebit: Double = 0.0,
    val periodCredit: Double = 0.0,
    val closingDebit: Double = 0.0,
    val closingCredit: Double = 0.0
)

@Serializable
data class TrialBalanceReportResponse(
    val success: Boolean = false,
    val message: String = "",
    val baseCurrency: String = "INR",
    val kpis: TrialBalanceReportKpisDto = TrialBalanceReportKpisDto(),
    val totals: TrialBalanceReportTotalsDto = TrialBalanceReportTotalsDto(),
    val data: List<TrialBalanceReportItemDto> = emptyList()
)

// =============================================================================
// SALARY & PAYROLL MODEL
// =============================================================================
@Serializable
data class SalaryPayrollReportKpisDto(
    val totalSalary: Double = 0.0,
    val salaryGrowth: String = "0.0%",
    val totalAdvances: Double = 0.0,
    val advancesGrowth: String = "0.0%",
    val totalDeductions: Double = 0.0,
    val deductionsGrowth: String = "0.0%",
    val totalIncentives: Double = 0.0,
    val incentivesGrowth: String = "0.0%",
    val netSalaryPaid: Double = 0.0,
    val paidGrowth: String = "0.0%",
    val pendingSalary: Double = 0.0,
    val pendingGrowth: String = "0.0%"
)

@Serializable
data class SalaryPayrollItemDto(
    @SerialName("_id") val id: String = "",
    val employeeName: String = "",
    val employeeCode: String = "",
    val department: String = "",
    val designation: String = "",
    val month: String = "",
    val basicSalary: Double = 0.0,
    val allowances: Double = 0.0,
    val deductions: Double = 0.0,
    val advances: Double = 0.0,
    val netSalary: Double = 0.0,
    val paymentStatus: String = "Paid",
    val paymentDate: String = ""
)

@Serializable
data class SalaryPayrollReportResponse(
    val success: Boolean = false,
    val message: String = "",
    val baseCurrency: String = "INR",
    val kpis: SalaryPayrollReportKpisDto = SalaryPayrollReportKpisDto(),
    val data: List<SalaryPayrollItemDto> = emptyList(),
    val pagination: PaginationInfo? = null
)

// =============================================================================
// AUDIT TRAIL MODEL
// =============================================================================
@Serializable
data class AuditTrailReportKpisDto(
    val totalActivities: Int = 0,
    val activitiesGrowth: String = "0.0%",
    val createdRecords: Int = 0,
    val createdGrowth: String = "0.0%",
    val updatedRecords: Int = 0,
    val updatedGrowth: String = "0.0%",
    val activeUsers: Int = 0,
    val usersGrowth: String = "0.0%",
    val deletedRecords: Int = 0,
    val deletedGrowth: String = "0.0%"
)

@Serializable
data class AuditTrailItemDto(
    @SerialName("_id") val id: String = "",
    val dateTime: String = "",
    val rawDate: String = "",
    val userName: String = "",
    val userRole: String = "",
    val moduleName: String = "",
    val rawModule: String = "",
    val recordId: String = "",
    val actionType: String = "",
    val description: String = "",
    val previousValue: String = "—",
    val updatedValue: String = "—",
    val ipAddress: String = "",
    val userAgent: String = ""
)

@Serializable
data class AuditTrailReportResponse(
    val success: Boolean = false,
    val message: String = "",
    val kpis: AuditTrailReportKpisDto = AuditTrailReportKpisDto(),
    val data: List<AuditTrailItemDto> = emptyList(),
    val pagination: PaginationInfo? = null
)