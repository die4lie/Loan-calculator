package com.example.test.calculator

import android.R
import android.util.Log
import com.example.test.ui.theme.DebtData
import com.example.test.ui.theme.DebtInitialData
import com.example.test.ui.theme.MultipleVariantDebtData
import com.example.test.ui.theme.PeriodData

class LoanCalculator {
    private lateinit var debtCalculations: MultipleVariantDebtData

    fun getDebtData(loan: Double, interestRate: Double, years: Int) : MultipleVariantDebtData {
        getDebtVariants(loan, interestRate, years)
        return debtCalculations
    }

    private fun getDebtVariants(loan: Double, interestRate: Double, years: Int)   {

        debtCalculations = MultipleVariantDebtData (
            givenDebtData = calculateDebt(loan, interestRate, years),
            halfInterestRateDebt = calculateDebt(loan, interestRate*0.5, years), // half interest
            increasedInterestRateDebt = calculateDebt(loan, interestRate*1.5, years), // 50% increased interest
        )
    }

    private  fun calculateDebt(loan: Double, interestRate: Double, years: Int) : DebtData {
        var debtValues : DebtData
        val monthlyRate = interestRate / 12 / 100
        val months = years * 12

        // calculate estimated montly payment for anuity type debt

        val monthlyPayment = if (monthlyRate != 0.0) {
            (loan * monthlyRate * Math.pow(1.00 + monthlyRate.toDouble(), months.toDouble())) /
                    (Math.pow(1 + monthlyRate, months.toDouble()) - 1)
        } else {
            loan / months
        }

        // calculate debt effective interest rate
        val eir = (Math.pow((1+(interestRate/100)/12), 12.00) -1)*100


        val paymentsList = ArrayList<PeriodData>()

        var monthlyInterest :Double = loan*monthlyRate
        var monthlyInterest_old :Double = 0.00

        var monthlyPrincipal: Double = monthlyPayment - monthlyInterest
        var monthlyPrincipal_old: Double = 0.00

        var balanceAtTheEndOfMonth: Double = loan
        var balanceAtTheEndOfMonth_old: Double = loan


        for (i in 0..months) {
            if(i == 0){
                paymentsList.add(
                    PeriodData(
                        i,
                        monthlyInterest,
                        monthlyPrincipal,
                        balanceAtTheEndOfMonth
                    )
                )
            } else {
                // calculate new ones
                balanceAtTheEndOfMonth = balanceAtTheEndOfMonth_old - monthlyPrincipal_old
                monthlyInterest = balanceAtTheEndOfMonth*monthlyRate
                monthlyPrincipal = monthlyPayment  - monthlyInterest

                paymentsList.add(
                    PeriodData(
                        i,
                        monthlyInterest,
                        monthlyPrincipal,
                        balanceAtTheEndOfMonth
                    )
                )
            }
            balanceAtTheEndOfMonth_old = balanceAtTheEndOfMonth
            //monthlyInterest_old = monthlyInterest
            monthlyPrincipal_old = monthlyPrincipal
        }

        debtValues = DebtData(
            initialDebtData = DebtInitialData(
                principal = loan,
                interestRate = interestRate,
                timeInYears = years
            ),
            effectiveInterestRate = eir,
            monthlyPayment = monthlyPayment,
            loanRepaymentTable = paymentsList,
        )

        return  debtValues
    }
}