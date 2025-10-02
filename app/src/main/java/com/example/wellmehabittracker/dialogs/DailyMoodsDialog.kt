package com.example.wellmehabittracker.dialogs

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.wellmehabittracker.R
import com.example.wellmehabittracker.adapters.DailyMoodsAdapter
import com.example.wellmehabittracker.databinding.DialogDailyMoodsBinding
import com.example.wellmehabittracker.models.MoodEntry
import java.text.SimpleDateFormat
import java.util.*

/**
 * Dialog to display and manage mood entries for a specific day
 */
class DailyMoodsDialog : DialogFragment() {

    private var _binding: DialogDailyMoodsBinding? = null
    private val binding get() = _binding!!

    private lateinit var dailyMoodsAdapter: DailyMoodsAdapter
    private val moodsList = mutableListOf<MoodEntry>()
    private var selectedDate: String = ""

    private var onMoodUpdatedListener: (() -> Unit)? = null
    private var onAddMoodListener: ((String) -> Unit)? = null

    companion object {
        private const val ARG_DATE = "selected_date"
        private const val ARG_MOODS = "moods_list"

        fun newInstance(date: String, moods: List<MoodEntry>): DailyMoodsDialog {
            val fragment = DailyMoodsDialog()
            val args = Bundle()
            args.putString(ARG_DATE, date)
            args.putParcelableArrayList(ARG_MOODS, ArrayList(moods))
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.FullScreenDialogTheme)
        
        arguments?.let {
            selectedDate = it.getString(ARG_DATE, "")
            val moodsArray = it.getParcelableArrayList<MoodEntry>(ARG_MOODS)
            moodsArray?.let { moods ->
                moodsList.clear()
                moodsList.addAll(moods)
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogDailyMoodsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupUI()
        setupRecyclerView()
        setupClickListeners()
        updateUI()
    }

    private fun setupUI() {
        // Format and set the date title
        val formattedDate = formatDateForDisplay(selectedDate)
        binding.dialogTitle.text = formattedDate
        binding.dialogSubtitle.text = "Mood entries for this day"
    }

    private fun setupRecyclerView() {
        dailyMoodsAdapter = DailyMoodsAdapter(
            moods = moodsList,
            onMoodEdit = { mood -> editMood(mood) },
            onMoodDelete = { mood -> deleteMood(mood) }
        )

        binding.dailyMoodsRecyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = dailyMoodsAdapter
        }
    }

    private fun setupClickListeners() {
        binding.btnCloseDialog.setOnClickListener {
            dismiss()
        }

        binding.btnAddMoodEntry.setOnClickListener {
            onAddMoodListener?.invoke(selectedDate)
            dismiss()
        }
    }

    private fun updateUI() {
        if (moodsList.isEmpty()) {
            binding.dailyMoodsRecyclerView.visibility = View.GONE
            binding.emptyState.visibility = View.VISIBLE
        } else {
            binding.dailyMoodsRecyclerView.visibility = View.VISIBLE
            binding.emptyState.visibility = View.GONE
        }
    }

    private fun editMood(mood: MoodEntry) {
        val dialog = MoodLogDialog.newInstance(mood)
        dialog.setOnMoodLoggedListener { emoji, name, notes ->
            updateMoodEntry(mood, emoji, name, notes)
        }
        dialog.show(parentFragmentManager, "EditMoodDialog")
    }

    private fun deleteMood(mood: MoodEntry) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Mood Entry")
            .setMessage("Are you sure you want to delete this mood entry?")
            .setPositiveButton("Delete") { _, _ ->
                val index = moodsList.indexOfFirst { it.id == mood.id }
                if (index != -1) {
                    moodsList.removeAt(index)
                    dailyMoodsAdapter.notifyItemRemoved(index)
                    updateUI()
                    onMoodUpdatedListener?.invoke()
                    Toast.makeText(context, "Mood entry deleted", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun updateMoodEntry(originalMood: MoodEntry, newEmoji: String, newName: String, newNotes: String) {
        val index = moodsList.indexOfFirst { it.id == originalMood.id }
        if (index != -1) {
            val updatedMood = originalMood.copy(
                emoji = newEmoji,
                name = newName,
                notes = newNotes
            )
            moodsList[index] = updatedMood
            dailyMoodsAdapter.notifyItemChanged(index)
            onMoodUpdatedListener?.invoke()
            Toast.makeText(context, "Mood entry updated", Toast.LENGTH_SHORT).show()
        }
    }

    private fun formatDateForDisplay(dateString: String): String {
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val outputFormat = SimpleDateFormat("EEEE, MMM d", Locale.getDefault())
            val date = inputFormat.parse(dateString)
            date?.let { outputFormat.format(it) } ?: dateString
        } catch (e: Exception) {
            dateString
        }
    }

    fun setOnMoodUpdatedListener(listener: () -> Unit) {
        onMoodUpdatedListener = listener
    }

    fun setOnAddMoodListener(listener: (String) -> Unit) {
        onAddMoodListener = listener
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
