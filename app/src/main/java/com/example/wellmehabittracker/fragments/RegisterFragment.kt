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
import com.example.wellmehabittracker.databinding.FragmentRegisterBinding

/**
 * RegisterFragment - Handles user registration
 * Provides registration form with validation
 */
class RegisterFragment : Fragment() {

    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRegisterBinding.inflate(inflater, container, false)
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
        binding.btnRegister.setOnClickListener {
            performRegistration()
        }
        
        binding.btnBackToLogin.setOnClickListener {
            navigateToLogin()
        }
    }

    /**
     * Performs registration validation and account creation
     */
    private fun performRegistration() {
        val name = binding.etName.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()
        val confirmPassword = binding.etConfirmPassword.text.toString().trim()
        
        // Validate inputs
        if (TextUtils.isEmpty(name)) {
            binding.etName.error = "Name is required"
            return
        }
        
        if (TextUtils.isEmpty(email)) {
            binding.etEmail.error = "Email is required"
            return
        }
        
        if (TextUtils.isEmpty(password)) {
            binding.etPassword.error = "Password is required"
            return
        }
        
        if (TextUtils.isEmpty(confirmPassword)) {
            binding.etConfirmPassword.error = "Please confirm your password"
            return
        }
        
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.etEmail.error = "Please enter a valid email"
            return
        }
        
        if (password.length < 6) {
            binding.etPassword.error = "Password must be at least 6 characters"
            return
        }
        
        if (password != confirmPassword) {
            binding.etConfirmPassword.error = "Passwords do not match"
            return
        }
        
        // Check if email already exists
        val existingEmail = sharedPreferences.getString("user_email", "")
        if (email == existingEmail) {
            binding.etEmail.error = "Email already registered"
            return
        }
        
        // Create account
        createAccount(name, email, password)
    }

    /**
     * Creates a new user account
     * @param name User's name
     * @param email User's email
     * @param password User's password
     */
    private fun createAccount(name: String, email: String, password: String) {
        // Save user data
        sharedPreferences.edit()
            .putString("user_name", name)
            .putString("user_email", email)
            .putString("user_password", password)
            .putBoolean("is_logged_in", true)
            .putString("current_user_email", email)
            .apply()
        
        Toast.makeText(context, "Account created successfully!", Toast.LENGTH_SHORT).show()
        navigateToMain()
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
