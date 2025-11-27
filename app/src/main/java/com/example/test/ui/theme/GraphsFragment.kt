package com.example.test.ui.theme

import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.test.LoanDataModel
import com.example.test.R
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.Legend
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import androidx.core.graphics.toColorInt
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter


class GraphsFragment : Fragment() {
    private lateinit var loanDataModel: LoanDataModel
    val barCount = 5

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
            var debtInterestEntries = mutableListOf<Entry>()
            var debtPaymentEntries = mutableListOf<Entry>()

            // 2. Create dataset
            for (item in debtData.givenDebtData.loanRepaymentTable){
                debtInterestEntries.add(item.month, Entry(item.month.toFloat(), item.monthlyInterest.toFloat()))
            }
            for (item in debtData.givenDebtData.loanRepaymentTable){
                debtPaymentEntries.add(item.month, Entry(item.month.toFloat(), (item.monthlyInterest.toFloat() + item.monthlyPrincipal.toFloat())))
            }

            // set legend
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
            val interestSet = LineDataSet(debtInterestEntries, "interest")
            interestSet.setDrawFilled(true)
            interestSet.fillAlpha = 255
            interestSet.setFillColor("#AC2510".toColorInt());
            interestSet.setDrawCircles(false)
            interestSet.setDrawValues(false)
            interestSet.isHighlightEnabled = false
            interestSet.setColor("#AC2510".toColorInt())
            interestSet.setLineWidth(0.2f)
            interestSet.mode = LineDataSet.Mode.LINEAR

            val principalSet = LineDataSet(debtPaymentEntries, "principal")
            principalSet.setDrawFilled(true)
            principalSet.fillAlpha = 150
            principalSet.setFillColor("#25CC10".toColorInt())
            principalSet.setDrawCircles(false)
            principalSet.setDrawValues(false)
            principalSet.isHighlightEnabled = false
            principalSet.setColor("#25CC10".toColorInt())
            principalSet.setLineWidth(0.2f)
            principalSet.mode = LineDataSet.Mode.LINEAR;


            val lineData = LineData(principalSet, interestSet)

            chart.data = lineData
            chart.description.isEnabled = false
            chart.setTouchEnabled(true)
            chart.setPinchZoom(true)
            chart.animateX(1500)

            var chart_x_periods : Int = debtData.givenDebtData.loanRepaymentTable.size

            chart.xAxis.apply {
                axisMinimum = 0.0F
                axisMaximum = chart_x_periods.toFloat()+1.0F
                granularity = 1f
                isGranularityEnabled = true
                labelCount = 5
                textSize = 12.0F
                position = XAxis.XAxisPosition.BOTTOM
                setDrawGridLines(true)
                setDrawAxisLine(true)
                axisLineWidth = 2.5F
            }
            // 5. Refresh chart
            chart.invalidate()

            // calculate total interest paid:
            var totalInterest: Double = 0.00;
            for (item in debtData.givenDebtData.loanRepaymentTable){
                totalInterest  = totalInterest + item.monthlyInterest
            }
            "%.2f".format(totalInterest).also {  view.findViewById<TextView>(R.id.totalInterestText).text = it }

            val barChart = view.findViewById<BarChart>(R.id.barChart)
            val entries = ArrayList<BarEntry>()

            // equity gain over 20% of loan time
            // first 20%
            val monthsCount = debtData.givenDebtData.loanRepaymentTable.size
            var acumulatedValue = 0.0F
            var equityPercent = Array(barCount) { 0.0F }
            var principalPercent = Array(barCount) { 0.0F }
            var periodCount = 0
            var step = (1.0F/barCount).toFloat()
            for (item in debtData.givenDebtData.loanRepaymentTable){
                if(item.month == (monthsCount * step * (periodCount+1)).toInt() && periodCount < (barCount-1)){
                    equityPercent[periodCount] = acumulatedValue.toFloat()/debtData.givenDebtData.initialDebtData.principal.toFloat()
                    equityPercent[periodCount] = equityPercent[periodCount] * 100.0F
                    principalPercent[periodCount] = 100.0F - equityPercent[periodCount]
                    periodCount++
                }
                // last bar will show full equity gain
                if(periodCount == (barCount-1)) {
                    equityPercent[periodCount] = 100.0F
                    principalPercent[periodCount] = 0.0F
                }
                acumulatedValue += item.monthlyPrincipal.toFloat()
            }
            for (i in principalPercent.indices) {
                Log.d("principalPercent", "principalPercent[$i] = ${principalPercent[i]}")
                Log.d("equityPercent", "equityPercent[$i] = ${equityPercent[i]}")
            }

            var barEntryNum = 0;

            // X Axis labels
            val labelStringList = Array(barCount) { "" }

            val percentStep = 100.0F / barCount.toFloat()


            while(barEntryNum < barCount) {
                entries.add(BarEntry(1f* barEntryNum.toFloat(), floatArrayOf(principalPercent[barEntryNum], equityPercent[barEntryNum])))
                 "%.1f".format( percentStep*(barEntryNum+1).toFloat()).also { labelStringList[barEntryNum] = ("$it%") }
                barEntryNum++;
            }

            val dataSet = BarDataSet(entries, "")

            dataSet.colors = listOf(
                Color.parseColor("#B0AC2510"),
                Color.parseColor("#B025CC10"),
            )

            dataSet.stackLabels = arrayOf("Principal  left  %", " Acquired equity %")
            dataSet.setDrawValues(true)

            val barData = BarData(dataSet)
            barData.barWidth = 0.8f

            barChart.data = barData

            barChart.xAxis.apply {
                granularity = 1f
                isGranularityEnabled = true
                position = XAxis.XAxisPosition.BOTTOM
                valueFormatter = IndexAxisValueFormatter(labelStringList)
                setDrawGridLines(false)
                labelCount = labelStringList.size
                axisMinimum = 0f
                axisMaximum = (labelStringList.size - 1).toFloat()
            }

            // Y Axis
            barChart.axisLeft.axisMinimum = 0f
            barChart.axisLeft.axisMaximum = 100f
            barChart.xAxis.axisMinimum = -0.5f
            barChart.xAxis.axisMaximum = entries.size - 0.5f
            barChart.axisRight.isEnabled = false
            barChart.description.isEnabled = false
            barChart.legend.isEnabled = true
            barChart.setFitBars(true)
            barChart.animateY(800)
            barChart.invalidate()

            "%.2f".format(totalInterest).also {  view.findViewById<TextView>(R.id.totalInterestText).text = it }
        }

    }
}