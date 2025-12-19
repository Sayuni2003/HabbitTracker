package com.habittracker.wellness

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.habittracker.wellness.data.DataManager
import java.util.*

/**
 * Main activity that serves as the home screen
 * Shows today's progress and provides navigation to other features
 */
class MainActivity : AppCompatActivity() {

    private lateinit var dataManager: DataManager
    private lateinit var progressBar: ProgressBar
    private lateinit var tvProgressPercentage: TextView
    private lateinit var tvHabitsCount: TextView
    private lateinit var tvMoodsCount: TextView
    private lateinit var bottomNavigation: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialize data manager
        dataManager = DataManager(this)

        // Set action bar title
        supportActionBar?.title = "WellSync"
        supportActionBar?.setDisplayHomeAsUpEnabled(false)

        // Initialize views
        initializeViews()

        // Set up navigation buttons
        setupNavigationButtons()

        // Set up bottom navigation
        setupBottomNavigation()

        // Update UI with current data
        updateProgressDisplay()
    }

    override fun onResume() {
        super.onResume()
        // Refresh data when returning to main screen
        updateProgressDisplay()
    }

    private fun initializeViews() {
        progressBar = findViewById(R.id.progressBar)
        tvProgressPercentage = findViewById(R.id.tvProgressPercentage)
        tvHabitsCount = findViewById(R.id.tvHabitsCount)
        tvMoodsCount = findViewById(R.id.tvMoodsCount)
        bottomNavigation = findViewById(R.id.bottom_navigation)
    }

    private fun setupNavigationButtons() {
        findViewById<Button>(R.id.btnHabits).setOnClickListener {
            startActivity(Intent(this, HabitsActivity::class.java))
        }

        findViewById<Button>(R.id.btnMoodJournal).setOnClickListener {
            startActivity(Intent(this, MoodJournalActivity::class.java))
        }

        findViewById<Button>(R.id.btnSettings).setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
    }

    private fun setupBottomNavigation() {
        bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    // Already on home, just refresh data
                    updateProgressDisplay()
                    true
                }
                R.id.nav_habits -> {
                    startActivity(Intent(this, HabitsActivity::class.java))
                    true
                }
                R.id.nav_mood -> {
                    startActivity(Intent(this, MoodJournalActivity::class.java))
                    true
                }
                R.id.nav_settings -> {
                    startActivity(Intent(this, SettingsActivity::class.java))
                    true
                }
                else -> false
            }
        }
        
        // Set home as selected by default
        bottomNavigation.selectedItemId = R.id.nav_home
    }

    private fun updateProgressDisplay() {
        // Update habit progress
        val completionPercentage = dataManager.getTodayHabitsCompletionPercentage()
        progressBar.progress = completionPercentage
        tvProgressPercentage.text = getString(R.string.progress_percentage, completionPercentage)

        // Update habit count
        val habitsCount = dataManager.getHabits().size
        tvHabitsCount.text = habitsCount.toString()

        // Update mood count for today
        val todayMoodsCount = dataManager.getMoodEntriesForDate(Date()).size
        tvMoodsCount.text = todayMoodsCount.toString()
    }
}
