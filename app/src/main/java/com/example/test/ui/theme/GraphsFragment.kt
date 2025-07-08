package com.example.test.ui.theme

import android.graphics.Color
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.test.LoanDataModel
import com.example.test.R
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.Description
import com.github.mikephil.charting.components.Legend
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.components.YAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.ValueFormatter
import java.util.Calendar


class GraphsFragment : Fragment() {
    private lateinit var loanDataModel: LoanDataModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.loan_graphs, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // get loan data from view model provider
        loanDataModel = ViewModelProvider(requireActivity()).get(LoanDataModel::class.java)

        // Observe the message that passes initial debt parameters
        loanDataModel.loanParameters.observe(viewLifecycleOwner) { debtData ->
            val chart = view.findViewById<LineChart>(R.id.lineChart)
            // 1. Prepare data entries
            var givenDataDebtEntries = mutableListOf<Entry>()
            var halfDebtEntries = mutableListOf<Entry>()
            var increasedDebtEntries = mutableListOf<Entry>()

            for (item in debtData.givenDebtData.loanRepaymentTable){
                givenDataDebtEntries.add(item.month, Entry(item.month.toFloat(), item.balanceAtEndOfMonth.toFloat()))
            }
            for(item in debtData.halfInterestRateDebt.loanRepaymentTable) {
                halfDebtEntries.add(item.month, Entry(item.month.toFloat(), item.balanceAtEndOfMonth.toFloat()))
            }
            for(item in debtData.increasedInterestRateDebt.loanRepaymentTable) {
                increasedDebtEntries.add(item.month, Entry(item.month.toFloat(), item.balanceAtEndOfMonth.toFloat()))
            }

            // 2. Create dataset
            val givenDebtDataSet = LineDataSet(givenDataDebtEntries, "debt").apply {
                color = Color.BLUE
                lineWidth = 4.0F
                setDrawCircles(false)
                setDrawValues(false)
            }
            val halfDebtDataSet = LineDataSet(halfDebtEntries, "lower interest debt ").apply {
                color = Color.GREEN
                lineWidth = 4.0F
                setDrawCircles(false)
                setDrawValues(false)
            }
            val increasedDebtDataSet = LineDataSet(increasedDebtEntries, "higher interest debt ").apply {
                color = Color.RED
                lineWidth = 4.0F
                setDrawCircles(false)
                setDrawValues(false)
            }


            chart.legend.apply {
                form = Legend.LegendForm.LINE
                textSize = 14f
                textColor = Color.BLACK
                verticalAlignment = Legend.LegendVerticalAlignment.TOP
                horizontalAlignment = Legend.LegendHorizontalAlignment.CENTER
                orientation = Legend.LegendOrientation.HORIZONTAL
                setDrawInside(false)  // false = outside chart area
            }

            // 3. Set data
            val lineData = LineData(givenDebtDataSet, halfDebtDataSet, increasedDebtDataSet)
            chart.data = lineData
            chart.description.isEnabled = false
            chart.setTouchEnabled(true)
            chart.setPinchZoom(true)
            chart.animateX(2500)

            var chart_x_periods : Int = debtData.givenDebtData.loanRepaymentTable.size
            var symbol = 'M'

            /*chart.xAxis.valueFormatter = object : ValueFormatter() {
                override fun getFormattedValue(value: Float): String {
                    var intVal = value.toInt()
                    var divider = 1
                    var year = Calendar.getInstance().get(Calendar.YEAR);
                    if(value.toInt() < 60){
                        // calculate months
                        divider = 6
                    } else {
                        divider = 1
                        symbol = 'Y'
                        intVal = year + (intVal/12) // years
                    }
                    return if (intVal % divider == 0) "$intVal"+"$symbol" else ""
                }
            }*/

            chart.xAxis.apply {
                axisMinimum = 0.0F
                axisMaximum = chart_x_periods.toFloat()+1.0F
                granularity = 1f
                setGranularityEnabled(true)
                labelCount = 5
                textSize = 8.0F
                position = XAxis.XAxisPosition.BOTTOM
                setDrawGridLines(true)
                setDrawAxisLine(true)
                axisLineWidth = 2.5F
            }
            // 5. Refresh chart
            chart.invalidate()

            // calculate total interest paid:
            var totalInterest: Double = 0.00;
            var halvedTotalInterest: Double = 0.00;
            var increasedTotalInterest: Double = 0.00;

            for (item in debtData.givenDebtData.loanRepaymentTable){
                totalInterest  = totalInterest + item.monthlyInterest
            }
            for (item in debtData.halfInterestRateDebt.loanRepaymentTable){
                halvedTotalInterest  = halvedTotalInterest + item.monthlyInterest
            }
            for (item in debtData.increasedInterestRateDebt.loanRepaymentTable){
                increasedTotalInterest  = increasedTotalInterest + item.monthlyInterest
            }

            "%.2f".format(totalInterest).also {  view.findViewById<TextView>(R.id.totalInterestText).text = it }
            "%.2f".format(halvedTotalInterest).also {  view.findViewById<TextView>(R.id.halvedInterestText).text = it }
            "%.2f".format(increasedTotalInterest).also {  view.findViewById<TextView>(R.id.increasedInterestText).text = it }
        }

    }
}