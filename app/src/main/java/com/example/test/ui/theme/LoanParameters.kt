package com.example.test.ui.theme

data class DebtInitialData (
    var principal: Double,
    var interestRate: Double,
    var timeInYears: Int
)

data class PeriodData (
    var month :Int,
    var monthlyInterest: Double,
    var monthlyPrincipal: Double,
    var balanceAtEndOfMonth: Double
)

data class DebtData (
    var initialDebtData : DebtInitialData,
    var effectiveInterestRate: Double,
    var monthlyPayment: Double,
    var loanRepaymentTable: ArrayList<PeriodData>
)

data class MultipleVariantDebtData (
    var givenDebtData: DebtData,
    var halfInterestRateDebt: DebtData,
    var increasedInterestRateDebt: DebtData
)