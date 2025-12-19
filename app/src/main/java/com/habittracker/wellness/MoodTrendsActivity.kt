package com.habittracker.wellness

import android.graphics.Color
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.habittracker.wellness.data.DataManager
import com.habittracker.wellness.data.MoodEntry
import java.text.SimpleDateFormat
import java.util.*

/**
 * Activity for displaying mood trends and statistics
 * Uses MPAndroidChart to visualize mood data
 */
class MoodTrendsActivity : AppCompatActivity() {

    private lateinit var dataManager: DataManager
    private lateinit var lineChart: LineChart
    private lateinit var tvTotalMoods: TextView
    private lateinit var tvWeekMoods: TextView
    private lateinit var tvMostCommonMood: TextView
    private lateinit var recyclerView: RecyclerView
    private lateinit var moodsAdapter: MoodsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mood_trends)

        // Initialize data manager
        dataManager = DataManager(this)

        // Set action bar title
        supportActionBar?.title = "WellSync"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        // Initialize views
        initializeViews()

        // Set up chart
        setupChart()

        // Set up recycler view
        setupRecyclerView()

        // Load data
        loadMoodData()
    }

    private fun initializeViews() {
        lineChart = findViewById(R.id.lineChart)
        tvTotalMoods = findViewById(R.id.tvTotalMoods)
        tvWeekMoods = findViewById(R.id.tvWeekMoods)
        tvMostCommonMood = findViewById(R.id.tvMostCommonMood)
        recyclerView = findViewById(R.id.recyclerViewRecentMoods)
    }

    private fun setupChart() {
        // Configure chart appearance
        lineChart.description.isEnabled = false
        lineChart.setTouchEnabled(true)
        lineChart.isDragEnabled = true
        lineChart.setScaleEnabled(true)
        lineChart.setPinchZoom(true)
        lineChart.setBackgroundColor(Color.WHITE)

        // Configure X-axis
        val xAxis = lineChart.xAxis
        xAxis.position = XAxis.XAxisPosition.BOTTOM
        xAxis.setDrawGridLines(false)
        xAxis.setDrawAxisLine(true)
        xAxis.granularity = 1f
        xAxis.isGranularityEnabled = true

        // Configure Y-axis
        val leftAxis = lineChart.axisLeft
        leftAxis.setDrawGridLines(true)
        leftAxis.axisMinimum = 0f
        leftAxis.axisMaximum = 10f
        leftAxis.setDrawLabels(true)

        val rightAxis = lineChart.axisRight
        rightAxis.isEnabled = false

        // Configure legend
        val legend = lineChart.legend
        legend.isEnabled = true
        legend.textSize = 12f
    }

    private fun setupRecyclerView() {
        moodsAdapter = MoodsAdapter()
        
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = moodsAdapter
    }

    private fun loadMoodData() {
        val allMoods = dataManager.getMoodEntries()
        val weeklyMoods = dataManager.getWeeklyMoodTrends()

        // Update statistics
        updateStatistics(allMoods, weeklyMoods)

        // Update chart
        updateChart(weeklyMoods)

        // Update recent moods list
        val recentMoods = allMoods.sortedByDescending { it.timestamp }.take(5)
        moodsAdapter.updateMoods(recentMoods)
    }

    private fun updateStatistics(allMoods: List<MoodEntry>, weeklyMoods: List<MoodEntry>) {
        tvTotalMoods.text = allMoods.size.toString()
        tvWeekMoods.text = weeklyMoods.size.toString()

        // Find most common mood
        val moodCounts = allMoods.groupingBy { it.emoji }.eachCount()
        val mostCommonMood = moodCounts.maxByOrNull { it.value }?.key ?: "😊"
        tvMostCommonMood.text = mostCommonMood
    }

    private fun updateChart(moods: List<MoodEntry>) {
        if (moods.isEmpty()) {
            lineChart.clear()
            return
        }

        // Group moods by day
        val calendar = Calendar.getInstance()
        val dayMoods = mutableMapOf<String, MutableList<MoodEntry>>()
        
        moods.forEach { mood ->
            calendar.time = mood.date
            val dayKey = SimpleDateFormat("MMM dd", Locale.getDefault()).format(mood.date)
            dayMoods.getOrPut(dayKey) { mutableListOf() }.add(mood)
        }

        // Calculate average mood score for each day
        val entries = mutableListOf<Entry>()
        val labels = mutableListOf<String>()
        val sortedDays = dayMoods.keys.sorted()

        sortedDays.forEachIndexed { index, day ->
            val dayMoodList = dayMoods[day] ?: return@forEachIndexed
            val averageScore = calculateMoodScore(dayMoodList)
            entries.add(Entry(index.toFloat(), averageScore))
            labels.add(day)
        }

        // Create dataset
        val dataSet = LineDataSet(entries, "Mood Score")
        dataSet.color = Color.parseColor("#42A5F5")
        dataSet.setCircleColor(Color.parseColor("#9CCC65"))
        dataSet.lineWidth = 3f
        dataSet.circleRadius = 6f
        dataSet.setDrawCircleHole(true)
        dataSet.setDrawValues(false)
        dataSet.setDrawFilled(true)
        dataSet.fillColor = Color.parseColor("#4290F5")
        dataSet.fillAlpha = 50

        // Create line data
        val lineData = LineData(dataSet)
        lineChart.data = lineData
        lineChart.invalidate()
    }

    private fun calculateMoodScore(moods: List<MoodEntry>): Float {
        // Simple mood scoring system
        val moodScores = mapOf(
            "😊" to 9.0, // happy
            "😢" to 2.0, // sad
            "🤩" to 10.0, // excited
            "😌" to 8.0, // calm
            "😰" to 3.0, // stressed
            "😠" to 1.0, // angry
            "😴" to 4.0, // tired
            "🙏" to 9.0, // grateful
            "😍" to 10.0, // loved
            "😐" to 5.0  // neutral
        )

        val totalScore = moods.sumOf { moodScores[it.emoji] ?: 5.0 }
        return (totalScore / moods.size).toFloat()
    }
}
