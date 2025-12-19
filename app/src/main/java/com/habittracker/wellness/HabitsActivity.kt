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
import com.habittracker.wellness.data.Habit
import java.util.*

/**
 * Activity for managing daily habits
 * Allows users to add, edit, delete, and complete habits
 */
class HabitsActivity : AppCompatActivity() {

    private lateinit var dataManager: DataManager
    private lateinit var recyclerView: RecyclerView
    private lateinit var layoutEmptyState: LinearLayout
    private lateinit var progressBar: ProgressBar
    private lateinit var tvProgressPercentage: TextView
    private lateinit var habitsAdapter: HabitsAdapter
    private lateinit var bottomNavigation: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_habits)

        // Initialize data manager
        dataManager = DataManager(this)

        // Set action bar title
        supportActionBar?.title = "WellSync"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        // Initialize views
        initializeViews()

        // Set up recycler view
        setupRecyclerView()

        // Set up add habit button
        setupAddHabitButton()

        // Set up bottom navigation
        setupBottomNavigation()

        // Load habits
        loadHabits()
    }

    override fun onResume() {
        super.onResume()
        // Refresh habits when returning to this screen
        loadHabits()
    }

    private fun initializeViews() {
        recyclerView = findViewById(R.id.recyclerViewHabits)
        layoutEmptyState = findViewById(R.id.layoutEmptyState)
        progressBar = findViewById(R.id.progressBar)
        tvProgressPercentage = findViewById(R.id.tvProgressPercentage)
        bottomNavigation = findViewById(R.id.bottom_navigation)
    }

    private fun setupRecyclerView() {
        habitsAdapter = HabitsAdapter { habit, action ->
            when (action) {
                "complete" -> completeHabit(habit)
                "edit" -> showEditHabitDialog(habit)
                "delete" -> deleteHabit(habit)
            }
        }
        
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = habitsAdapter
    }

    private fun setupAddHabitButton() {
        findViewById<Button>(R.id.btnAddHabit).setOnClickListener {
            showAddHabitDialog()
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
                    // Already on habits page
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
        
        // Set habits as selected
        bottomNavigation.selectedItemId = R.id.nav_habits
    }

    private fun loadHabits() {
        val habits = dataManager.getHabits()
        
        // Update progress
        val completionPercentage = dataManager.getTodayHabitsCompletionPercentage()
        progressBar.progress = completionPercentage
        tvProgressPercentage.text = getString(R.string.progress_percentage, completionPercentage)

        // Update UI
        if (habits.isEmpty()) {
            recyclerView.visibility = View.GONE
            layoutEmptyState.visibility = View.VISIBLE
        } else {
            recyclerView.visibility = View.VISIBLE
            layoutEmptyState.visibility = View.GONE
            habitsAdapter.updateHabits(habits)
        }
    }

    private fun showAddHabitDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_habit, null)
        
        val etName = dialogView.findViewById<EditText>(R.id.etHabitName)
        val etDescription = dialogView.findViewById<EditText>(R.id.etHabitDescription)
        var selectedEmoji = "💧" // Default emoji

        // Set up emoji selection
        val emojiButtons = listOf(
            dialogView.findViewById<Button>(R.id.btnEmojiWater),
            dialogView.findViewById<Button>(R.id.btnEmojiExercise),
            dialogView.findViewById<Button>(R.id.btnEmojiMeditation),
            dialogView.findViewById<Button>(R.id.btnEmojiSleep),
            dialogView.findViewById<Button>(R.id.btnEmojiReading),
            dialogView.findViewById<Button>(R.id.btnEmojiFood),
            dialogView.findViewById<Button>(R.id.btnEmojiVitamins),
            dialogView.findViewById<Button>(R.id.btnEmojiSteps)
        )

        val emojis = listOf(
            getString(R.string.emoji_water),
            getString(R.string.emoji_exercise),
            getString(R.string.emoji_meditation),
            getString(R.string.emoji_sleep),
            getString(R.string.emoji_reading),
            getString(R.string.emoji_healthy_food),
            getString(R.string.emoji_vitamins),
            getString(R.string.emoji_steps)
        )

        emojiButtons.forEachIndexed { index, button ->
            button.setOnClickListener {
                // Reset all button backgrounds
                emojiButtons.forEach { it.setBackgroundColor(getColor(R.color.terracotta_red_light)) }
                // Highlight selected button
                button.setBackgroundColor(getColor(R.color.lime_green))
                selectedEmoji = emojis[index]
            }
        }

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()

        dialogView.findViewById<Button>(R.id.btnSave).setOnClickListener {
            val name = etName.text.toString().trim()
            val description = etDescription.text.toString().trim()

            if (name.isNotEmpty()) {
                val habit = Habit(
                    id = UUID.randomUUID().toString(),
                    name = name,
                    description = description,
                    emoji = selectedEmoji
                )
                dataManager.addHabit(habit)
                loadHabits()
                dialog.dismiss()
            } else {
                Toast.makeText(this, "Please enter a habit name", Toast.LENGTH_SHORT).show()
            }
        }

        dialogView.findViewById<Button>(R.id.btnCancel).setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun showEditHabitDialog(habit: Habit) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_habit, null)
        
        val etName = dialogView.findViewById<EditText>(R.id.etHabitName)
        val etDescription = dialogView.findViewById<EditText>(R.id.etHabitDescription)
        
        // Pre-fill with existing data
        etName.setText(habit.name)
        etDescription.setText(habit.description)
        
        var selectedEmoji = habit.emoji

        // Set up emoji selection
        val emojiButtons = listOf(
            dialogView.findViewById<Button>(R.id.btnEmojiWater),
            dialogView.findViewById<Button>(R.id.btnEmojiExercise),
            dialogView.findViewById<Button>(R.id.btnEmojiMeditation),
            dialogView.findViewById<Button>(R.id.btnEmojiSleep),
            dialogView.findViewById<Button>(R.id.btnEmojiReading),
            dialogView.findViewById<Button>(R.id.btnEmojiFood),
            dialogView.findViewById<Button>(R.id.btnEmojiVitamins),
            dialogView.findViewById<Button>(R.id.btnEmojiSteps)
        )

        val emojis = listOf(
            getString(R.string.emoji_water),
            getString(R.string.emoji_exercise),
            getString(R.string.emoji_meditation),
            getString(R.string.emoji_sleep),
            getString(R.string.emoji_reading),
            getString(R.string.emoji_healthy_food),
            getString(R.string.emoji_vitamins),
            getString(R.string.emoji_steps)
        )

        // Highlight current emoji
        emojiButtons.forEachIndexed { index, button ->
            if (emojis[index] == selectedEmoji) {
                button.setBackgroundColor(getColor(R.color.lime_green))
            }
            
            button.setOnClickListener {
                // Reset all button backgrounds
                emojiButtons.forEach { it.setBackgroundColor(getColor(R.color.terracotta_red_light)) }
                // Highlight selected button
                button.setBackgroundColor(getColor(R.color.lime_green))
                selectedEmoji = emojis[index]
            }
        }

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()

        dialogView.findViewById<Button>(R.id.btnSave).setOnClickListener {
            val name = etName.text.toString().trim()
            val description = etDescription.text.toString().trim()

            if (name.isNotEmpty()) {
                val updatedHabit = habit.copy(
                    name = name,
                    description = description,
                    emoji = selectedEmoji
                )
                dataManager.updateHabit(updatedHabit)
                loadHabits()
                dialog.dismiss()
            } else {
                Toast.makeText(this, "Please enter a habit name", Toast.LENGTH_SHORT).show()
            }
        }

        dialogView.findViewById<Button>(R.id.btnCancel).setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun completeHabit(habit: Habit) {
        dataManager.completeHabit(habit.id)
        loadHabits()
        Toast.makeText(this, "Habit completed! Great job! 🎉", Toast.LENGTH_SHORT).show()
    }

    private fun deleteHabit(habit: Habit) {
        AlertDialog.Builder(this)
            .setTitle("Delete Habit")
            .setMessage("Are you sure you want to delete '${habit.name}'?")
            .setPositiveButton("Delete") { _, _ ->
                dataManager.deleteHabit(habit.id)
                loadHabits()
                Toast.makeText(this, "Habit deleted", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}

/**
 * Adapter for displaying habits in RecyclerView
 */
class HabitsAdapter(
    private val onHabitAction: (Habit, String) -> Unit
) : RecyclerView.Adapter<HabitsAdapter.HabitViewHolder>() {

    private var habits = mutableListOf<Habit>()

    fun updateHabits(newHabits: List<Habit>) {
        habits.clear()
        habits.addAll(newHabits)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): HabitViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_habit, parent, false)
        return HabitViewHolder(view)
    }

    override fun onBindViewHolder(holder: HabitViewHolder, position: Int) {
        holder.bind(habits[position])
    }

    override fun getItemCount(): Int = habits.size

    inner class HabitViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvEmoji: TextView = itemView.findViewById(R.id.tvHabitEmoji)
        private val tvName: TextView = itemView.findViewById(R.id.tvHabitName)
        private val tvDescription: TextView = itemView.findViewById(R.id.tvHabitDescription)
        private val tvStatus: TextView = itemView.findViewById(R.id.tvHabitStatus)
        private val btnComplete: Button = itemView.findViewById(R.id.btnComplete)
        private val btnEdit: ImageButton = itemView.findViewById(R.id.btnEdit)
        private val btnDelete: ImageButton = itemView.findViewById(R.id.btnDelete)

        fun bind(habit: Habit) {
            tvEmoji.text = habit.emoji
            tvName.text = habit.name
            tvDescription.text = habit.description
            
            if (habit.isCompleted) {
                tvStatus.text = itemView.context.getString(R.string.completed)
                tvStatus.setTextColor(itemView.context.getColor(R.color.lime_green))
                btnComplete.visibility = View.GONE
            } else {
                tvStatus.text = itemView.context.getString(R.string.not_completed)
                tvStatus.setTextColor(itemView.context.getColor(R.color.gray_medium))
                btnComplete.visibility = View.VISIBLE
            }

            btnComplete.setOnClickListener {
                onHabitAction(habit, "complete")
            }

            btnEdit.setOnClickListener {
                onHabitAction(habit, "edit")
            }

            btnDelete.setOnClickListener {
                onHabitAction(habit, "delete")
            }
        }
    }
}
