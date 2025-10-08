package com.example.wellmehabittracker.managers

import androidx.fragment.app.FragmentManager
import com.example.wellmehabittracker.R
import com.example.wellmehabittracker.fragments.LoginFragment
import com.example.wellmehabittracker.fragments.OnboardingScreen1Fragment
import com.example.wellmehabittracker.fragments.OnboardingScreen2Fragment
import com.example.wellmehabittracker.fragments.OnboardingScreen3Fragment

/**
 * OnboardingNavigationManager - Handles navigation between onboarding screens
 * Manages the flow from screen 1 to screen 2 to screen 3, and finally to login
 */
class OnboardingNavigationManager(
    private val fragmentManager: FragmentManager
) {

    /**
     * Starts the onboarding flow with the first screen
     */
    fun startOnboarding() {
        val screen1 = OnboardingScreen1Fragment()
        setupScreen1Listeners(screen1)
        
        fragmentManager.beginTransaction()
            .replace(R.id.fragment_container, screen1)
            .commit()
    }

    /**
     * Sets up click listeners for the first onboarding screen
     * @param screen1 The first onboarding screen fragment
     */
    private fun setupScreen1Listeners(screen1: OnboardingScreen1Fragment) {
        screen1.setOnNextClickListener {
            navigateToScreen2()
        }
        
        screen1.setOnSkipClickListener {
            navigateToLogin()
        }
    }

    /**
     * Navigates to the second onboarding screen
     */
    private fun navigateToScreen2() {
        val screen2 = OnboardingScreen2Fragment()
        setupScreen2Listeners(screen2)
        
        fragmentManager.beginTransaction()
            .replace(R.id.fragment_container, screen2)
            .addToBackStack(null)
            .commit()
    }

    /**
     * Sets up click listeners for the second onboarding screen
     * @param screen2 The second onboarding screen fragment
     */
    private fun setupScreen2Listeners(screen2: OnboardingScreen2Fragment) {
        screen2.setOnNextClickListener {
            navigateToScreen3()
        }
        
        screen2.setOnBackClickListener {
            navigateBackToScreen1()
        }
        
        screen2.setOnSkipClickListener {
            navigateToLogin()
        }
    }

    /**
     * Navigates to the third onboarding screen
     */
    private fun navigateToScreen3() {
        val screen3 = OnboardingScreen3Fragment()
        setupScreen3Listeners(screen3)
        
        fragmentManager.beginTransaction()
            .replace(R.id.fragment_container, screen3)
            .addToBackStack(null)
            .commit()
    }

    /**
     * Sets up click listeners for the third onboarding screen
     * @param screen3 The third onboarding screen fragment
     */
    private fun setupScreen3Listeners(screen3: OnboardingScreen3Fragment) {
        screen3.setOnGetStartedClickListener {
            navigateToLogin()
        }
        
        screen3.setOnBackClickListener {
            navigateBackToScreen2()
        }
    }

    /**
     * Navigates back to the first onboarding screen
     */
    private fun navigateBackToScreen1() {
        fragmentManager.popBackStack()
    }

    /**
     * Navigates back to the second onboarding screen
     */
    private fun navigateBackToScreen2() {
        fragmentManager.popBackStack()
    }

    /**
     * Navigates to the login screen (end of onboarding)
     */
    private fun navigateToLogin() {
        fragmentManager.beginTransaction()
            .replace(R.id.fragment_container, LoginFragment())
            .commit()
    }
}
