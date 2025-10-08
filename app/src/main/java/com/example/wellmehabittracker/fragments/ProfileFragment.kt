package com.example.wellmehabittracker.fragments

import android.app.AlertDialog
import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.wellmehabittracker.MainActivity
import com.example.wellmehabittracker.R
import com.example.wellmehabittracker.databinding.FragmentProfileBinding

/**
 * ProfileFragment - Displays and manages user profile
 * Shows user information and allows profile updates
 */
class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        sharedPreferences = requireContext().getSharedPreferences("WellMePrefs", Context.MODE_PRIVATE)
        
        loadUserProfile()
        setupClickListeners()
        updateProgressStats()
    }

    /**
     * Loads and displays user profile information
     */
    private fun loadUserProfile() {
        val userName = sharedPreferences.getString("user_name", "User")
        val userEmail = sharedPreferences.getString("user_email", "user@example.com")
        
        binding.tvUserName.text = userName
        binding.tvUserEmail.text = userEmail
        
        // Avatar is now an ImageView - no need to set text
    }

    /**
     * Sets up click listeners for all buttons
     */
    private fun setupClickListeners() {
        binding.btnEditProfile.setOnClickListener {
            showEditProfileDialog()
        }
        
        binding.btnChangePassword.setOnClickListener {
            showChangePasswordDialog()
        }
        
        binding.btnLogout.setOnClickListener {
            showLogoutDialog()
        }
    }

    /**
     * Shows dialog to edit profile information
     */
    private fun showEditProfileDialog() {
        val currentName = sharedPreferences.getString("user_name", "")
        val currentEmail = sharedPreferences.getString("user_email", "")
        
        val editTextName = EditText(context).apply {
            setText(currentName)
            hint = "Full Name"
        }
        
        val editTextEmail = EditText(context).apply {
            setText(currentEmail)
            hint = "Email"
            inputType = android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Edit Profile")
            .setMessage("Update your profile information")
            .setView(createEditProfileLayout(editTextName, editTextEmail))
            .setPositiveButton("Save") { _, _ ->
                val newName = editTextName.text.toString().trim()
                val newEmail = editTextEmail.text.toString().trim()
                
                if (validateProfileInput(newName, newEmail)) {
                    updateProfile(newName, newEmail)
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    /**
     * Creates a layout for the edit profile dialog
     */
    private fun createEditProfileLayout(nameEditText: EditText, emailEditText: EditText): View {
        val layout = android.widget.LinearLayout(context).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(50, 20, 50, 20)
        }
        
        layout.addView(android.widget.TextView(context).apply {
            text = "Full Name"
            textSize = 14f
            setTextColor(resources.getColor(R.color.text_light, null))
        })
        layout.addView(nameEditText)
        
        layout.addView(android.widget.TextView(context).apply {
            text = "Email"
            textSize = 14f
            setTextColor(resources.getColor(R.color.text_light, null))
            setPadding(0, 20, 0, 0)
        })
        layout.addView(emailEditText)
        
        return layout
    }

    /**
     * Validates profile input
     */
    private fun validateProfileInput(name: String, email: String): Boolean {
        if (TextUtils.isEmpty(name)) {
            Toast.makeText(context, "Name is required", Toast.LENGTH_SHORT).show()
            return false
        }
        
        if (TextUtils.isEmpty(email)) {
            Toast.makeText(context, "Email is required", Toast.LENGTH_SHORT).show()
            return false
        }
        
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(context, "Please enter a valid email", Toast.LENGTH_SHORT).show()
            return false
        }
        
        return true
    }

    /**
     * Updates user profile information
     */
    private fun updateProfile(name: String, email: String) {
        sharedPreferences.edit()
            .putString("user_name", name)
            .putString("user_email", email)
            .putString("current_user_email", email)
            .apply()
        
        loadUserProfile()
        Toast.makeText(context, "Profile updated successfully", Toast.LENGTH_SHORT).show()
    }

    /**
     * Shows dialog to change password
     */
    private fun showChangePasswordDialog() {
        val editTextCurrentPassword = EditText(context).apply {
            hint = "Current Password"
            inputType = android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
        }
        
        val editTextNewPassword = EditText(context).apply {
            hint = "New Password"
            inputType = android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
        }
        
        val editTextConfirmPassword = EditText(context).apply {
            hint = "Confirm New Password"
            inputType = android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Change Password")
            .setMessage("Enter your current password and new password")
            .setView(createChangePasswordLayout(editTextCurrentPassword, editTextNewPassword, editTextConfirmPassword))
            .setPositiveButton("Change") { _, _ ->
                val currentPassword = editTextCurrentPassword.text.toString().trim()
                val newPassword = editTextNewPassword.text.toString().trim()
                val confirmPassword = editTextConfirmPassword.text.toString().trim()
                
                if (validatePasswordChange(currentPassword, newPassword, confirmPassword)) {
                    changePassword(newPassword)
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    /**
     * Creates a layout for the change password dialog
     */
    private fun createChangePasswordLayout(currentPassword: EditText, newPassword: EditText, confirmPassword: EditText): View {
        val layout = android.widget.LinearLayout(context).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(50, 20, 50, 20)
        }
        
        layout.addView(android.widget.TextView(context).apply {
            text = "Current Password"
            textSize = 14f
            setTextColor(resources.getColor(R.color.text_light, null))
        })
        layout.addView(currentPassword)
        
        layout.addView(android.widget.TextView(context).apply {
            text = "New Password"
            textSize = 14f
            setTextColor(resources.getColor(R.color.text_light, null))
            setPadding(0, 20, 0, 0)
        })
        layout.addView(newPassword)
        
        layout.addView(android.widget.TextView(context).apply {
            text = "Confirm New Password"
            textSize = 14f
            setTextColor(resources.getColor(R.color.text_light, null))
            setPadding(0, 20, 0, 0)
        })
        layout.addView(confirmPassword)
        
        return layout
    }

    /**
     * Validates password change input
     */
    private fun validatePasswordChange(currentPassword: String, newPassword: String, confirmPassword: String): Boolean {
        val savedPassword = sharedPreferences.getString("user_password", "")
        
        if (currentPassword != savedPassword) {
            Toast.makeText(context, "Current password is incorrect", Toast.LENGTH_SHORT).show()
            return false
        }
        
        if (TextUtils.isEmpty(newPassword)) {
            Toast.makeText(context, "New password is required", Toast.LENGTH_SHORT).show()
            return false
        }
        
        if (newPassword.length < 6) {
            Toast.makeText(context, "New password must be at least 6 characters", Toast.LENGTH_SHORT).show()
            return false
        }
        
        if (newPassword != confirmPassword) {
            Toast.makeText(context, "Passwords do not match", Toast.LENGTH_SHORT).show()
            return false
        }
        
        return true
    }

    /**
     * Changes user password
     */
    private fun changePassword(newPassword: String) {
        sharedPreferences.edit()
            .putString("user_password", newPassword)
            .apply()
        
        Toast.makeText(context, "Password changed successfully", Toast.LENGTH_SHORT).show()
    }

    /**
     * Shows logout confirmation dialog
     */
    private fun showLogoutDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("Logout")
            .setMessage("Are you sure you want to logout?")
            .setPositiveButton("Logout") { _, _ ->
                performLogout()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    /**
     * Performs user logout
     */
    private fun performLogout() {
        sharedPreferences.edit()
            .putBoolean("is_logged_in", false)
            .remove("current_user_email")
            .apply()
        
        Toast.makeText(context, "Logged out successfully", Toast.LENGTH_SHORT).show()
        navigateToLogin()
    }

    /**
     * Navigates to the login screen
     */
    private fun navigateToLogin() {
        // Hide bottom navigation for login screen
        (requireActivity() as MainActivity).hideBottomNavigation()
        
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, LoginFragment())
            .commit()
    }

    /**
     * Updates the progress stats in real-time
     */
    private fun updateProgressStats() {
        try {
            // Get habits count
            val habitsJson = sharedPreferences.getString("habits_list", "[]")
            val habitsArray = org.json.JSONArray(habitsJson)
            val habitsCount = habitsArray.length()
            
            // Get mood entries count
            val moodEntriesJson = sharedPreferences.getString("mood_entries", "[]")
            val moodArray = org.json.JSONArray(moodEntriesJson)
            val moodCount = moodArray.length()
            
            // Get hydration entries count
            val hydrationJson = sharedPreferences.getString("hydration_entries", "[]")
            val hydrationArray = org.json.JSONArray(hydrationJson)
            val hydrationCount = hydrationArray.length()
            
            // Update the progress display
            binding.profileHabitsCount.text = habitsCount.toString()
            binding.profileMoodsCount.text = moodCount.toString()
            binding.profileHydrationCount.text = hydrationCount.toString()
            
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    override fun onResume() {
        super.onResume()
        // Update progress when returning to profile
        updateProgressStats()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
