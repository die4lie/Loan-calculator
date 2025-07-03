package com.example.test.ui.theme

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.test.R
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.Description
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet


class GraphsFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.loan_graphs, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val chart = view.findViewById<LineChart>(R.id.lineChart)

        // 1. Prepare data entries
        val entries = listOf(
            Entry(0f, 2f),
            Entry(1f, 4f),
            Entry(2f, 1f),
            Entry(3f, 3f),
            Entry(4f, 6f)
        )

        // 2. Create dataset
        val dataSet = LineDataSet(entries, "Sample Data").apply {
            color = Color.BLUE
            valueTextColor = Color.BLACK
            lineWidth = 2f
            setDrawCircles(true)
            setDrawValues(true)
        }

        // 3. Set data
        val lineData = LineData(dataSet)
        chart.data = lineData

        // 4. Style chart
        chart.description = Description().apply { text = "Line Chart" }
        chart.setTouchEnabled(true)
        chart.setPinchZoom(true)
        chart.animateX(1000)

        // 5. Refresh chart
        chart.invalidate()
    }
}