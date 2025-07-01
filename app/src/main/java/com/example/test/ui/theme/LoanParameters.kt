package com.example.test.ui.theme

data class LoanParameters(
    var month : String,
    var monthlyInterest: String,
    var monthlyPrincipal: String,
    var balanceAtEndOfMonth: String
)

data class DebtInitialData (
    var principal: Double,
    var interestRate: Double,
    var timeInYears: Int
)