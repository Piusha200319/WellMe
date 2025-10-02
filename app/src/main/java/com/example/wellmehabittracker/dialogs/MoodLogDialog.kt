package com.example.wellmehabittracker.dialogs

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.DialogFragment
import com.example.wellmehabittracker.R
import com.example.wellmehabittracker.databinding.DialogMoodLogBinding
import com.example.wellmehabittracker.models.MoodEntry

/**
 * Dialog for logging mood with attractive interface and mood selection
 * Supports both creating new moods and editing existing ones
 */
class MoodLogDialog : DialogFragment() {

    private var _binding: DialogMoodLogBinding? = null
    private val binding get() = _binding!!

    private var selectedMoodEmoji: String = "😊"
    private var selectedMoodName: String = "Great"
    private var currentMoodEntry: MoodEntry? = null

    private var onMoodLoggedListener: ((String, String, String) -> Unit)? = null

    companion object {
        private const val ARG_MOOD_ENTRY = "mood_entry"

        fun newInstance(moodEntry: MoodEntry? = null): MoodLogDialog {
            val fragment = MoodLogDialog()
            moodEntry?.let {
                val args = Bundle()
                args.putParcelable(ARG_MOOD_ENTRY, it)
                fragment.arguments = args
            }
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.FullScreenDialogTheme)
        
        arguments?.let {
            currentMoodEntry = it.getParcelable(ARG_MOOD_ENTRY)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogMoodLogBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupMoodSelectorGrid()
        setupClickListeners()
        populateForm()
        updateSelectedMoodDisplay()
    }

    private fun setupMoodSelectorGrid() {
        // Set up click listeners for existing mood selector items
        binding.dialogMoodTerrible.setOnClickListener { selectMood("😢", "Terrible", binding.dialogMoodTerrible) }
        binding.dialogMoodBad.setOnClickListener { selectMood("😔", "Bad", binding.dialogMoodBad) }
        binding.dialogMoodOkay.setOnClickListener { selectMood("😐", "Okay", binding.dialogMoodOkay) }
        binding.dialogMoodGood.setOnClickListener { selectMood("🙂", "Good", binding.dialogMoodGood) }
        binding.dialogMoodGreat.setOnClickListener { selectMood("😊", "Great", binding.dialogMoodGreat) }
        binding.dialogMoodAmazing.setOnClickListener { selectMood("😄", "Amazing", binding.dialogMoodAmazing) }
        binding.dialogMoodFantastic.setOnClickListener { selectMood("🤩", "Fantastic", binding.dialogMoodFantastic) }
    }

    private fun selectMood(emoji: String, name: String, selectedView: View) {
        selectedMoodEmoji = emoji
        selectedMoodName = name
        updateSelectedMoodDisplay()
        highlightSelectedMood(selectedView)
    }

    private fun populateForm() {
        currentMoodEntry?.let { mood ->
            selectedMoodEmoji = mood.emoji
            selectedMoodName = mood.name
            binding.etMoodNotes.setText(mood.notes)
            
            // Find and highlight the matching mood
            val selectedView = when (selectedMoodEmoji) {
                "😢" -> binding.dialogMoodTerrible
                "😔" -> binding.dialogMoodBad
                "😐" -> binding.dialogMoodOkay
                "🙂" -> binding.dialogMoodGood
                "😊" -> binding.dialogMoodGreat
                "😄" -> binding.dialogMoodAmazing
                "🤩" -> binding.dialogMoodFantastic
                else -> binding.dialogMoodGreat
            }
            highlightSelectedMood(selectedView)
        }
    }

    private fun updateSelectedMoodDisplay() {
        binding.selectedMoodDisplay.text = selectedMoodEmoji
    }

    private fun highlightSelectedMood(selectedView: View) {
        // Clear all selections
        val moodViews = listOf(
            binding.dialogMoodTerrible,
            binding.dialogMoodBad,
            binding.dialogMoodOkay,
            binding.dialogMoodGood,
            binding.dialogMoodGreat,
            binding.dialogMoodAmazing,
            binding.dialogMoodFantastic
        )
        
        moodViews.forEach { view ->
            view.setBackgroundResource(R.drawable.mood_selector_background)
        }
        
        // Highlight selected mood
        selectedView.setBackgroundResource(R.drawable.selected_mood_background)
    }

    private fun setupClickListeners() {
        binding.btnCancelMood.setOnClickListener {
            dismiss()
        }

        binding.btnSaveMood.setOnClickListener {
            val notes = binding.etMoodNotes.text.toString().trim()
            onMoodLoggedListener?.invoke(selectedMoodEmoji, selectedMoodName, notes)
            dismiss()
        }
    }

    fun setOnMoodLoggedListener(listener: (String, String, String) -> Unit) {
        onMoodLoggedListener = listener
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
