package com.example.wellmehabittracker.dialogs

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.DialogFragment
import com.example.wellmehabittracker.R
import com.example.wellmehabittracker.databinding.DialogAddEditHabitBinding
import com.example.wellmehabittracker.models.Habit
import com.google.android.material.button.MaterialButton
import java.text.SimpleDateFormat
import java.util.*

/**
 * Dialog for adding or editing habits with detailed form
 */
class HabitFormDialog : DialogFragment() {

    private var _binding: DialogAddEditHabitBinding? = null
    private val binding get() = _binding!!
    
    private var existingHabit: Habit? = null
    private var selectedCategory = "General"
    private var selectedColor = "#1E88E5"
    private var targetCount = 1
    private var onHabitSaved: ((Habit) -> Unit)? = null
    
    companion object {
        fun newInstance(habit: Habit? = null): HabitFormDialog {
            val dialog = HabitFormDialog()
            dialog.existingHabit = habit
            return dialog
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogAddEditHabitBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupUI()
        setupCategoryButtons()
        setupColorSelection()
        setupTargetCounter()
        setupActionButtons()
        
        // If editing existing habit, populate fields
        existingHabit?.let { populateFields(it) }
    }

    private fun setupUI() {
        // Update dialog title based on mode
        binding.dialogTitle.text = if (existingHabit != null) {
            "Edit Habit"
        } else {
            "Create New Habit"
        }
        
        binding.btnSave.text = if (existingHabit != null) {
            "Update Habit"
        } else {
            "Save Habit"
        }
    }

    private fun setupCategoryButtons() {
        val categoryButtons = listOf(
            binding.btnCategoryHealth to "Health",
            binding.btnCategoryFitness to "Fitness", 
            binding.btnCategoryMind to "Mindfulness",
            binding.btnCategoryProductivity to "Productivity",
            binding.btnCategorySocial to "Social",
            binding.btnCategoryOther to "Other"
        )
        
        categoryButtons.forEach { (button, category) ->
            button.setOnClickListener {
                selectCategory(category, categoryButtons)
            }
        }
        
        // Select default category
        selectCategory("Health", categoryButtons)
    }

    private fun selectCategory(
        category: String, 
        buttons: List<Pair<MaterialButton, String>>
    ) {
        selectedCategory = category
        
        buttons.forEach { (button, buttonCategory) ->
            if (buttonCategory == category) {
                button.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.primary_blue))
                button.setTextColor(ContextCompat.getColor(requireContext(), R.color.white))
            } else {
                button.setBackgroundColor(Color.TRANSPARENT)
                button.setTextColor(ContextCompat.getColor(requireContext(), R.color.primary_blue))
            }
        }
    }

    private fun setupColorSelection() {
        val colorViews = listOf(
            binding.colorBlue to "#1E88E5",
            binding.colorGreen to "#4CAF50",
            binding.colorOrange to "#FFC107",
            binding.colorPurple to "#9C27B0",
            binding.colorRed to "#F44336"
        )
        
        colorViews.forEach { (view, color) ->
            view.setOnClickListener {
                selectColor(color, colorViews)
            }
        }
        
        // Select default color
        selectColor("#1E88E5", colorViews)
    }

    private fun selectColor(
        color: String,
        colorViews: List<Pair<View, String>>
    ) {
        selectedColor = color
        
        colorViews.forEach { (view, viewColor) ->
            view.isSelected = (viewColor == color)
        }
    }

    private fun setupTargetCounter() {
        binding.tvTargetCount.text = targetCount.toString()
        
        binding.btnIncreaseTarget.setOnClickListener {
            if (targetCount < 20) {
                targetCount++
                binding.tvTargetCount.text = targetCount.toString()
            }
        }
        
        binding.btnDecreaseTarget.setOnClickListener {
            if (targetCount > 1) {
                targetCount--
                binding.tvTargetCount.text = targetCount.toString()
            }
        }
    }

    private fun setupActionButtons() {
        binding.btnCancel.setOnClickListener {
            dismiss()
        }
        
        binding.btnSave.setOnClickListener {
            saveHabit()
        }
    }

    private fun populateFields(habit: Habit) {
        binding.etHabitName.setText(habit.name)
        binding.etHabitDescription.setText(habit.description)
        selectedCategory = habit.category
        selectedColor = habit.color
        targetCount = habit.targetCount
        binding.tvTargetCount.text = targetCount.toString()
        
        // Update UI to reflect loaded values
        setupCategoryButtons()
        setupColorSelection()
    }

    private fun saveHabit() {
        val name = binding.etHabitName.text.toString().trim()
        
        if (name.isEmpty()) {
            Toast.makeText(context, "Please enter a habit name", Toast.LENGTH_SHORT).show()
            return
        }
        
        val description = binding.etHabitDescription.text.toString().trim()
        val currentDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        
        val habit = if (existingHabit != null) {
            existingHabit!!.copy(
                name = name,
                description = description,
                category = selectedCategory,
                color = selectedColor,
                targetCount = targetCount
            )
        } else {
            Habit(
                id = UUID.randomUUID().toString(),
                name = name,
                description = description,
                category = selectedCategory,
                color = selectedColor,
                targetCount = targetCount,
                createdDate = currentDate
            )
        }
        
        onHabitSaved?.invoke(habit)
        dismiss()
    }

    fun setOnHabitSavedListener(listener: (Habit) -> Unit) {
        onHabitSaved = listener
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
