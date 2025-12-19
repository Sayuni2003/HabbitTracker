package com.habittracker.wellness

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.habittracker.wellness.data.DataManager
import com.habittracker.wellness.reminder.HydrationReminderManager

/**
 * Settings activity for app configuration
 * Manages hydration reminders and data settings
 */
class SettingsActivity : AppCompatActivity() {

    private lateinit var dataManager: DataManager
    private lateinit var reminderManager: HydrationReminderManager
    private lateinit var switchHydrationEnabled: Switch
    private lateinit var seekBarInterval: SeekBar
    private lateinit var tvIntervalValue: TextView
    private lateinit var btnResetData: Button
    private lateinit var tvTotalHabits: TextView
    private lateinit var tvTotalMoods: TextView
    private lateinit var bottomNavigation: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        // Initialize managers
        dataManager = DataManager(this)
        reminderManager = HydrationReminderManager(this)

        // Set action bar title
        supportActionBar?.title = "WellSync"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        // Initialize views
        initializeViews()

        // Set up listeners
        setupListeners()

        // Set up bottom navigation
        setupBottomNavigation()

        // Load current settings
        loadSettings()
    }

    private fun initializeViews() {
        switchHydrationEnabled = findViewById(R.id.switchHydrationEnabled)
        seekBarInterval = findViewById(R.id.seekBarInterval)
        tvIntervalValue = findViewById(R.id.tvIntervalValue)
        btnResetData = findViewById(R.id.btnResetData)
        tvTotalHabits = findViewById(R.id.tvTotalHabits)
        tvTotalMoods = findViewById(R.id.tvTotalMoods)
        bottomNavigation = findViewById(R.id.bottom_navigation)
    }

    private fun setupListeners() {
        // Hydration reminder toggle
        switchHydrationEnabled.setOnCheckedChangeListener { _, isChecked ->
            dataManager.setHydrationEnabled(isChecked)
            if (isChecked) {
                val interval = dataManager.getHydrationInterval()
                reminderManager.scheduleHydrationReminders(interval)
                Toast.makeText(this, "Hydration reminders enabled", Toast.LENGTH_SHORT).show()
            } else {
                reminderManager.cancelHydrationReminders()
                Toast.makeText(this, "Hydration reminders disabled", Toast.LENGTH_SHORT).show()
            }
        }

        // Interval seekbar
        seekBarInterval.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                val minutes = progress + 15 // Minimum 15 minutes
                tvIntervalValue.text = "$minutes minutes"
                
                if (fromUser) {
                    dataManager.setHydrationInterval(minutes)
                    if (dataManager.isHydrationEnabled()) {
                        reminderManager.scheduleHydrationReminders(minutes)
                    }
                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        // Reset data button
        btnResetData.setOnClickListener {
            showResetDataDialog()
        }
    }

    private fun setupBottomNavigation() {
        bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    startActivity(Intent(this, MainActivity::class.java))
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
                    // Already on settings page
                    true
                }
                else -> false
            }
        }
        
        // Set settings as selected
        bottomNavigation.selectedItemId = R.id.nav_settings
    }

    private fun loadSettings() {
        // Load hydration settings
        switchHydrationEnabled.isChecked = dataManager.isHydrationEnabled()
        val interval = dataManager.getHydrationInterval()
        seekBarInterval.progress = interval - 15 // Adjust for minimum value
        tvIntervalValue.text = "$interval minutes"

        // Load data statistics
        val habitsCount = dataManager.getHabits().size
        val moodsCount = dataManager.getMoodEntries().size
        tvTotalHabits.text = habitsCount.toString()
        tvTotalMoods.text = moodsCount.toString()
    }

    private fun showResetDataDialog() {
        AlertDialog.Builder(this)
            .setTitle("Reset All Data")
            .setMessage("This will permanently delete all your habits, moods, and settings. This action cannot be undone.\n\nAre you sure you want to continue?")
            .setPositiveButton("Reset") { _, _ ->
                resetAllData()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun resetAllData() {
        // Cancel all reminders
        reminderManager.cancelHydrationReminders()

        // Clear all data
        dataManager.clearAll()

        // Reset UI
        loadSettings()

        Toast.makeText(this, "All data has been reset", Toast.LENGTH_SHORT).show()
    }
}

// Removed direct SharedPreferences access; using DataManager.clearAll()
