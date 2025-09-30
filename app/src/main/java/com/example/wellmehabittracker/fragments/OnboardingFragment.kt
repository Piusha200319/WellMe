package com.example.wellmehabittracker.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.wellmehabittracker.R
import com.example.wellmehabittracker.databinding.FragmentOnboardingBinding

/**
 * OnboardingFragment - Displays onboarding screens with navigation
 * Shows 3 screens introducing the app features
 */
class OnboardingFragment : Fragment() {

    private var _binding: FragmentOnboardingBinding? = null
    private val binding get() = _binding!!
    
    private var currentPage = 0
    private val totalPages = 3

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOnboardingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupOnboarding()
        setupClickListeners()
    }

    /**
     * Sets up the onboarding content based on current page
     */
    private fun setupOnboarding() {
        updateOnboardingContent()
        updatePageIndicator()
    }

    /**
     * Updates the onboarding content for the current page
     */
    private fun updateOnboardingContent() {
        when (currentPage) {
            0 -> {
                binding.onboardingImage.setImageResource(R.drawable.ic_wellness)
                binding.onboardingTitle.text = "Welcome to WellMe"
                binding.onboardingDescription.text = "Your personal wellness companion for tracking habits, mood, and hydration."
            }
            1 -> {
                binding.onboardingImage.setImageResource(R.drawable.ic_habits)
                binding.onboardingTitle.text = "Track Your Habits"
                binding.onboardingDescription.text = "Build healthy daily routines and track your progress with our intuitive habit tracker."
            }
            2 -> {
                binding.onboardingImage.setImageResource(R.drawable.ic_mood)
                binding.onboardingTitle.text = "Monitor Your Mood"
                binding.onboardingDescription.text = "Log your daily mood and see trends over time to better understand your emotional well-being."
            }
        }
    }

    /**
     * Updates the page indicator dots
     */
    private fun updatePageIndicator() {
        binding.dot1.setImageResource(if (currentPage == 0) R.drawable.dot_selected else R.drawable.dot_unselected)
        binding.dot2.setImageResource(if (currentPage == 1) R.drawable.dot_selected else R.drawable.dot_unselected)
        binding.dot3.setImageResource(if (currentPage == 2) R.drawable.dot_selected else R.drawable.dot_unselected)
        
        // Show/hide buttons based on current page
        if (currentPage == totalPages - 1) {
            binding.btnNext.text = "Get Started"
            binding.btnSkip.visibility = View.GONE
        } else {
            binding.btnNext.text = "Next"
            binding.btnSkip.visibility = View.VISIBLE
        }
    }

    /**
     * Sets up click listeners for navigation
     */
    private fun setupClickListeners() {
        binding.btnNext.setOnClickListener {
            if (currentPage < totalPages - 1) {
                currentPage++
                updateOnboardingContent()
                updatePageIndicator()
            } else {
                // Navigate to login
                navigateToLogin()
            }
        }
        
        binding.btnSkip.setOnClickListener {
            navigateToLogin()
        }
    }

    /**
     * Navigates to the login screen
     */
    private fun navigateToLogin() {
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, LoginFragment())
            .commit()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
