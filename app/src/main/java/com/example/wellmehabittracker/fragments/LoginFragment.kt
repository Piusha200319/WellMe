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
import com.example.wellmehabittracker.MainActivity
import com.example.wellmehabittracker.R
import com.example.wellmehabittracker.databinding.FragmentLoginBinding

/**
 * LoginFragment - Handles user authentication
 * Provides login form with email/password validation
 */
class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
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
        binding.appTagline.text = getString(R.string.app_tagline)
    }

    /**
     * Sets up click listeners for all buttons
     */
    private fun setupClickListeners() {
        binding.btnLogin.setOnClickListener {
            performLogin()
        }
        
        binding.btnRegister.setOnClickListener {
            navigateToRegister()
        }
        
        binding.btnForgotPassword.setOnClickListener {
            navigateToForgotPassword()
        }
        
        binding.btnGoogleLogin.setOnClickListener {
            performGoogleLogin()
        }
        
        binding.btnFacebookLogin.setOnClickListener {
            performFacebookLogin()
        }
    }

    /**
     * Performs login validation and authentication
     */
    private fun performLogin() {
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()
        
        // Validate inputs
        if (TextUtils.isEmpty(email)) {
            binding.etEmail.error = "Email is required"
            return
        }
        
        if (TextUtils.isEmpty(password)) {
            binding.etPassword.error = "Password is required"
            return
        }
        
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.etEmail.error = "Please enter a valid email"
            return
        }
        
        // Check credentials (simplified for demo)
        val savedEmail = sharedPreferences.getString("user_email", "")
        val savedPassword = sharedPreferences.getString("user_password", "")
        val tempPassword = sharedPreferences.getString("temp_password_$email", "")
        val tempPasswordTime = sharedPreferences.getLong("temp_password_time_$email", 0)
        
        // Check if temporary password is still valid (24 hours)
        val isTempPasswordValid = !tempPassword.isNullOrEmpty() && 
                (System.currentTimeMillis() - tempPasswordTime) < 24 * 60 * 60 * 1000
        
        if (email == savedEmail && (password == savedPassword || (isTempPasswordValid && password == tempPassword))) {
            // Login successful
            saveLoginState(email)
            navigateToMain()
            Toast.makeText(context, "Login successful!", Toast.LENGTH_SHORT).show()
            
            // Clear temporary password if used
            if (password == tempPassword) {
                sharedPreferences.edit()
                    .remove("temp_password_$email")
                    .remove("temp_password_time_$email")
                    .apply()
            }
        } else {
            Toast.makeText(context, "Invalid email or password", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Saves login state to SharedPreferences
     * @param email The logged-in user's email
     */
    private fun saveLoginState(email: String) {
        sharedPreferences.edit()
            .putBoolean("is_logged_in", true)
            .putString("current_user_email", email)
            .apply()
    }

    /**
     * Navigates to the main app (HomeFragment)
     */
    private fun navigateToMain() {
        // Show bottom navigation and setup navigation
        (requireActivity() as MainActivity).showBottomNavigation()
        (requireActivity() as MainActivity).setupBottomNavigation()
        
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, HomeFragment())
            .commit()
    }

    /**
     * Navigates to the register screen
     */
    private fun navigateToRegister() {
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, RegisterFragment())
            .addToBackStack(null)
            .commit()
    }

    /**
     * Navigates to the forgot password screen
     */
    private fun navigateToForgotPassword() {
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, ForgotPasswordFragment())
            .addToBackStack(null)
            .commit()
    }

    /**
     * Performs Google login (simplified for demo)
     */
    private fun performGoogleLogin() {
        Toast.makeText(context, "Google login coming soon!", Toast.LENGTH_SHORT).show()
        // TODO: Implement Google Sign-In
    }

    /**
     * Performs Facebook login (simplified for demo)
     */
    private fun performFacebookLogin() {
        Toast.makeText(context, "Facebook login coming soon!", Toast.LENGTH_SHORT).show()
        // TODO: Implement Facebook Login
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
