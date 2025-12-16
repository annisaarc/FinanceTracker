package com.example.financetracker

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry

class StatsFragment : Fragment() {

    private lateinit var db: AppDatabase
    private lateinit var pieChart: PieChart

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_stats, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        db = AppDatabase.getDatabase(requireContext())
        pieChart = view.findViewById(R.id.pieChart)

        setupChartStyle()

        loadChartData()
    }

    override fun onResume() {
        super.onResume()
        loadChartData()
    }

    private fun setupChartStyle() {
        pieChart.setUsePercentValues(true)
        pieChart.description.isEnabled = false
        pieChart.legend.isEnabled = true
        pieChart.legend.textSize = 14f
        pieChart.legend.textColor = ContextCompat.getColor(requireContext(), R.color.textSecondary)

        pieChart.isDrawHoleEnabled = true
        pieChart.holeRadius = 60f
        pieChart.setHoleColor(Color.WHITE)
        pieChart.setTransparentCircleAlpha(0)

        pieChart.centerText = "Ringkasan"
        pieChart.setCenterTextSize(16f)
        pieChart.setCenterTextColor(ContextCompat.getColor(requireContext(), R.color.textPrimary))
    }

    private fun loadChartData() {
        val transactions = db.transactionDao().getAll()

        val totalIncome = transactions.filter { it.type == "INCOME" }.sumOf { it.amount }
        val totalExpense = transactions.filter { it.type == "EXPENSE" }.sumOf { it.amount }

        if (totalIncome == 0.0 && totalExpense == 0.0) {
            pieChart.clear()
            pieChart.centerText = "Belum Ada Data"
            return
        }

        val entries = ArrayList<PieEntry>()

        if (totalIncome > 0) entries.add(PieEntry(totalIncome.toFloat(), "Pemasukan"))
        if (totalExpense > 0) entries.add(PieEntry(totalExpense.toFloat(), "Pengeluaran"))

        val colors = ArrayList<Int>()
        if (totalIncome > 0) colors.add(ContextCompat.getColor(requireContext(), R.color.colorIncome))
        if (totalExpense > 0) colors.add(ContextCompat.getColor(requireContext(), R.color.colorExpense))

        val dataSet = PieDataSet(entries, "")
        dataSet.colors = colors
        dataSet.sliceSpace = 3f
        dataSet.valueTextSize = 14f
        dataSet.valueTextColor = Color.WHITE

        val data = PieData(dataSet)
        pieChart.data = data
        pieChart.animateY(1000)
        pieChart.invalidate()
    }
}