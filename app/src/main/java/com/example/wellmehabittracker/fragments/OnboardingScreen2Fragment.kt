package com.example.wellmehabittracker.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.wellmehabittracker.R
import com.example.wellmehabittracker.databinding.FragmentOnboardingScreen2Binding

/**
 * OnboardingScreen2Fragment - Second onboarding screen
 * Introduces the habit tracking feature
 */
class OnboardingScreen2Fragment : Fragment() {

    private var _binding: FragmentOnboardingScreen2Binding? = null
    private val binding get() = _binding!!
    
    private var onNextClickListener: (() -> Unit)? = null
    private var onBackClickListener: (() -> Unit)? = null
    private var onSkipClickListener: (() -> Unit)? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOnboardingScreen2Binding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupContent()
        setupClickListeners()
    }

    /**
     * Sets up the content for the second onboarding screen
     */
    private fun setupContent() {
        binding.onboardingImage.setImageResource(R.drawable.mood)
        binding.onboardingTitle.text = "Monitor Your Mood"
        binding.onboardingDescription.text = "Log your daily mood and see trends over time to better understand your emotional well being."
    }

    /**
     * Sets up click listeners for navigation
     */
    private fun setupClickListeners() {
        binding.btnNext.setOnClickListener {
            onNextClickListener?.invoke()
        }
        
        binding.btnBack.setOnClickListener {
            onBackClickListener?.invoke()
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
     * Sets the back button click listener
     * @param listener The callback function to execute when back is clicked
     */
    fun setOnBackClickListener(listener: () -> Unit) {
        onBackClickListener = listener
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
