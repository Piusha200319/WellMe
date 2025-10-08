package com.example.wellmehabittracker.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.wellmehabittracker.R
import com.example.wellmehabittracker.databinding.FragmentOnboardingScreen3Binding

/**
 * OnboardingScreen3Fragment - Third onboarding screen
 * Introduces the mood tracking feature
 */
class OnboardingScreen3Fragment : Fragment() {

    private var _binding: FragmentOnboardingScreen3Binding? = null
    private val binding get() = _binding!!
    
    private var onGetStartedClickListener: (() -> Unit)? = null
    private var onBackClickListener: (() -> Unit)? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOnboardingScreen3Binding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupContent()
        setupClickListeners()
    }

    /**
     * Sets up the content for the third onboarding screen
     */
    private fun setupContent() {
        binding.onboardingImage.setImageResource(R.drawable.hydrated)
        binding.onboardingTitle.text = "Stay Hydrated"
        binding.onboardingDescription.text = "Get soft nudges to sip water regularly feel refreshed and focused throughout the day!"
    }

    /**
     * Sets up click listeners for navigation
     */
    private fun setupClickListeners() {
        binding.btnGetStarted.setOnClickListener {
            onGetStartedClickListener?.invoke()
        }
        
        binding.btnBack.setOnClickListener {
            onBackClickListener?.invoke()
        }
    }

    /**
     * Sets the get started button click listener
     * @param listener The callback function to execute when get started is clicked
     */
    fun setOnGetStartedClickListener(listener: () -> Unit) {
        onGetStartedClickListener = listener
    }

    /**
     * Sets the back button click listener
     * @param listener The callback function to execute when back is clicked
     */
    fun setOnBackClickListener(listener: () -> Unit) {
        onBackClickListener = listener
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
