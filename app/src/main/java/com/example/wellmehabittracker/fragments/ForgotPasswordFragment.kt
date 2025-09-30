package com.example.wellmehabittracker.fragments

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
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
            showPasswordResetSuccess()
        } else {
            Toast.makeText(context, "Email not found in our system", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Shows password reset success message
     */
    private fun showPasswordResetSuccess() {
        binding.resetForm.visibility = View.GONE
        binding.successMessage.visibility = View.VISIBLE
        
        Toast.makeText(context, "Password reset instructions sent to your email", Toast.LENGTH_LONG).show()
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
