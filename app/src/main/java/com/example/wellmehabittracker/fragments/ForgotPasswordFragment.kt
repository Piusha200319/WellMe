package com.example.wellmehabittracker.fragments

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.wellmehabittracker.R
import com.example.wellmehabittracker.databinding.FragmentForgotPasswordBinding

/**
 * ForgotPasswordFragment - Handles password reset
 * Provides email input for password reset request
 */
class ForgotPasswordFragment : Fragment() {

    private var _binding: FragmentForgotPasswordBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentForgotPasswordBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        sharedPreferences = requireContext().getSharedPreferences("WellMePrefs", Context.MODE_PRIVATE)
        
        setupUI()
        setupClickListeners()
    }

    /**
     * Sets up the UI components
     */
    private fun setupUI() {
        // Set app branding
        binding.appName.text = getString(R.string.app_name)
    }

    /**
     * Sets up click listeners for all buttons
     */
    private fun setupClickListeners() {
        binding.btnResetPassword.setOnClickListener {
            performPasswordReset()
        }
        
        binding.btnBackToLogin.setOnClickListener {
            navigateToLogin()
        }
    }

    /**
     * Performs password reset request
     */
    private fun performPasswordReset() {
        val email = binding.etEmail.text.toString().trim()
        
        // Validate input
        if (TextUtils.isEmpty(email)) {
            binding.etEmail.error = "Email is required"
            return
        }
        
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.etEmail.error = "Please enter a valid email"
            return
        }
        
        // Check if email exists in our system
        val savedEmail = sharedPreferences.getString("user_email", "")
        if (email == savedEmail) {
            // Email exists - simulate password reset
            simulatePasswordReset(email)
        } else {
            Toast.makeText(context, "Email not found in our system", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Simulates password reset process
     */
    private fun simulatePasswordReset(email: String) {
        // Show loading state
        binding.btnResetPassword.text = "Sending..."
        binding.btnResetPassword.isEnabled = false
        
        // Simulate network delay
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            // Generate a temporary password
            val tempPassword = generateTemporaryPassword()
            
            // Save temporary password
            sharedPreferences.edit()
                .putString("temp_password_$email", tempPassword)
                .putLong("temp_password_time_$email", System.currentTimeMillis())
                .apply()
            
            // Show success message with temporary password
            showPasswordResetSuccess(tempPassword)
        }, 2000)
    }

    /**
     * Generates a temporary password
     */
    private fun generateTemporaryPassword(): String {
        val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"
        return (1..8)
            .map { chars.random() }
            .joinToString("")
    }

    /**
     * Shows password reset success message
     */
    private fun showPasswordResetSuccess(tempPassword: String) {
        binding.resetForm.visibility = View.GONE
        binding.successMessage.visibility = View.VISIBLE
        
        // Update success message with temporary password
        val successText = "Your temporary password is: $tempPassword\n\nPlease use this to login and change your password."
        binding.successMessage.findViewById<TextView>(R.id.success_text).text = successText
        
        Toast.makeText(context, "Temporary password generated!", Toast.LENGTH_LONG).show()
    }

    /**
     * Navigates back to the login screen
     */
    private fun navigateToLogin() {
        parentFragmentManager.popBackStack()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
