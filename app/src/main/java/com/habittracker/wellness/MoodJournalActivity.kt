package com.habittracker.wellness

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.habittracker.wellness.data.DataManager
import com.habittracker.wellness.data.MoodEntry
import java.text.SimpleDateFormat
import java.util.*

/**
 * Activity for mood journaling
 * Allows users to log moods with emojis and notes
 */
class MoodJournalActivity : AppCompatActivity() {

    private lateinit var dataManager: DataManager
    private lateinit var recyclerView: RecyclerView
    private lateinit var layoutEmptyState: LinearLayout
    private lateinit var moodsAdapter: MoodsAdapter
    private lateinit var bottomNavigation: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mood_journal)

        // Initialize data manager
        dataManager = DataManager(this)

        // Set action bar title
        supportActionBar?.title = "WellSync"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        // Initialize views
        initializeViews()

        // Set up recycler view
        setupRecyclerView()

        // Set up mood buttons
        setupMoodButtons()

        // Set up action buttons
        setupActionButtons()

        // Set up bottom navigation
        setupBottomNavigation()

        // Load moods
        loadMoods()
    }

    override fun onResume() {
        super.onResume()
        // Refresh moods when returning to this screen
        loadMoods()
    }

    private fun initializeViews() {
        recyclerView = findViewById(R.id.recyclerViewMoods)
        layoutEmptyState = findViewById(R.id.layoutEmptyState)
        bottomNavigation = findViewById(R.id.bottom_navigation)
    }

    private fun setupRecyclerView() {
        moodsAdapter = MoodsAdapter()
        
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = moodsAdapter
    }

    private fun setupMoodButtons() {
        val moodButtons = listOf(
            findViewById<Button>(R.id.btnMoodHappy),
            findViewById<Button>(R.id.btnMoodSad),
            findViewById<Button>(R.id.btnMoodExcited),
            findViewById<Button>(R.id.btnMoodCalm),
            findViewById<Button>(R.id.btnMoodStressed),
            findViewById<Button>(R.id.btnMoodAngry),
            findViewById<Button>(R.id.btnMoodTired),
            findViewById<Button>(R.id.btnMoodGrateful),
            findViewById<Button>(R.id.btnMoodNeutral)
        )

        val moodEmojis = listOf(
            getString(R.string.mood_happy),
            getString(R.string.mood_sad),
            getString(R.string.mood_excited),
            getString(R.string.mood_calm),
            getString(R.string.mood_stressed),
            getString(R.string.mood_angry),
            getString(R.string.mood_tired),
            getString(R.string.mood_grateful),
            getString(R.string.mood_neutral)
        )

        moodButtons.forEachIndexed { index, button ->
            button.setOnClickListener {
                showMoodDialog(moodEmojis[index])
            }
        }
    }

    private fun setupActionButtons() {
        findViewById<Button>(R.id.btnLogMood).setOnClickListener {
            showMoodDialog(getString(R.string.mood_happy))
        }

        findViewById<Button>(R.id.btnViewTrends).setOnClickListener {
            startActivity(Intent(this, MoodTrendsActivity::class.java))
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
                    // Already on mood page
                    true
                }
                R.id.nav_settings -> {
                    startActivity(Intent(this, SettingsActivity::class.java))
                    true
                }
                else -> false
            }
        }
        
        // Set mood as selected
        bottomNavigation.selectedItemId = R.id.nav_mood
    }

    private fun showMoodDialog(selectedEmoji: String) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_log_mood, null)
        
        val tvSelectedEmoji = dialogView.findViewById<TextView>(R.id.tvSelectedEmoji)
        val etMoodNote = dialogView.findViewById<EditText>(R.id.etMoodNote)
        
        tvSelectedEmoji.text = selectedEmoji

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()

        dialogView.findViewById<Button>(R.id.btnSave).setOnClickListener {
            val note = etMoodNote.text.toString().trim()
            val moodEntry = MoodEntry(
                id = UUID.randomUUID().toString(),
                emoji = selectedEmoji,
                note = note.ifEmpty { "No note" },
                date = Date()
            )
            
            dataManager.saveMoodEntry(moodEntry)
            loadMoods()
            dialog.dismiss()
            
            Toast.makeText(this, "Mood logged! 😊", Toast.LENGTH_SHORT).show()
        }

        dialogView.findViewById<Button>(R.id.btnCancel).setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun loadMoods() {
        val moods = dataManager.getMoodEntries().sortedByDescending { it.timestamp }
        
        if (moods.isEmpty()) {
            recyclerView.visibility = View.GONE
            layoutEmptyState.visibility = View.VISIBLE
        } else {
            recyclerView.visibility = View.VISIBLE
            layoutEmptyState.visibility = View.GONE
            moodsAdapter.updateMoods(moods)
        }
    }

}

/**
 * Adapter for displaying moods in RecyclerView
 */
class MoodsAdapter : RecyclerView.Adapter<MoodsAdapter.MoodViewHolder>() {

    private var moods = mutableListOf<MoodEntry>()
    private val dateFormat = SimpleDateFormat("MMM dd, h:mm a", Locale.getDefault())

    fun updateMoods(newMoods: List<MoodEntry>) {
        moods.clear()
        moods.addAll(newMoods)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): MoodViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_mood, parent, false)
        return MoodViewHolder(view)
    }

    override fun onBindViewHolder(holder: MoodViewHolder, position: Int) {
        holder.bind(moods[position])
    }

    override fun getItemCount(): Int = moods.size

    inner class MoodViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvEmoji: TextView = itemView.findViewById(R.id.tvMoodEmoji)
        private val tvNote: TextView = itemView.findViewById(R.id.tvMoodNote)
        private val tvDate: TextView = itemView.findViewById(R.id.tvMoodDate)

        fun bind(mood: MoodEntry) {
            tvEmoji.text = mood.emoji
            tvNote.text = mood.note
            tvDate.text = dateFormat.format(mood.date)
        }
    }
}
