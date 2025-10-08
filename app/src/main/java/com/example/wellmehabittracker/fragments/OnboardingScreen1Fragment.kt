package com.example.wellmehabittracker.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.wellmehabittracker.R
import com.example.wellmehabittracker.databinding.FragmentOnboardingScreen1Binding

/**
 * OnboardingScreen1Fragment - First onboarding screen
 * Welcomes users to WellMe and introduces the app concept
 */
class OnboardingScreen1Fragment : Fragment() {

    private var _binding: FragmentOnboardingScreen1Binding? = null
    private val binding get() = _binding!!
    
    private var onNextClickListener: (() -> Unit)? = null
    private var onSkipClickListener: (() -> Unit)? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOnboardingScreen1Binding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupContent()
        setupClickListeners()
    }

    /**
     * Sets up the content for the first onboarding screen
     */
    private fun setupContent() {
        binding.onboardingImage.setImageResource(R.drawable.habits)
        binding.onboardingTitle.text = "Track Your Habits"
        binding.onboardingDescription.text = "Build healthy daily routines and track your progress with our intuitive habit tracker."
    }

    /**
     * Sets up click listeners for navigation
     */
    private fun setupClickListeners() {
        binding.btnNext.setOnClickListener {
            onNextClickListener?.invoke()
        }
        
        binding.btnSkip.setOnClickListener {
            onSkipClickListener?.invoke()
        }
    }

    /**
     * Sets the next button click listener
     * @param listener The callback function to execute when next is clicked
     */
    fun setOnNextClickListener(listener: () -> Unit) {
        onNextClickListener = listener
    }

    /**
     * Sets the skip button click listener
     * @param listener The callback function to execute when skip is clicked
     */
    fun setOnSkipClickListener(listener: () -> Unit) {
        onSkipClickListener = listener
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
