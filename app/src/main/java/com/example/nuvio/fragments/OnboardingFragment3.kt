package com.example.nuvio.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.nuvio.R

class OnboardingFragment3 : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        android.util.Log.d("Onboarding3", "onCreateView called")
        return inflater.inflate(R.layout.fragment_onboarding_3, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        android.util.Log.d("Onboarding3", "onViewCreated called")
        setupClickListeners(view)
    }

    private fun setupClickListeners(view: View) {
        try {
            android.util.Log.d("Onboarding3", "Setting up click listeners...")
            
            val btnBack = view.findViewById<Button>(R.id.btn_back)
            val btnGetStarted = view.findViewById<Button>(R.id.btn_get_started)

            android.util.Log.d("Onboarding3", "Found buttons: back=${btnBack != null}, getStarted=${btnGetStarted != null}")

            btnBack?.setOnClickListener {
                android.util.Log.d("Onboarding3", "Back button clicked")
                try {
                    findNavController().navigateUp()
                } catch (e: Exception) {
                    android.util.Log.e("Onboarding3", "Back navigation failed", e)
                    Toast.makeText(requireContext(), "Back navigation failed", Toast.LENGTH_SHORT).show()
                }
            }

            btnGetStarted?.setOnClickListener {
                android.util.Log.d("Onboarding3", "Get Started button clicked")
                try {
                    findNavController().navigate(R.id.action_onboardingFragment3_to_signInFragment)
                    android.util.Log.d("Onboarding3", "Navigation to sign in successful")
                } catch (e: Exception) {
                    android.util.Log.e("Onboarding3", "Navigation failed", e)
                    Toast.makeText(requireContext(), "Navigation failed: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
            
            android.util.Log.d("Onboarding3", "All click listeners set up successfully")
            
        } catch (e: Exception) {
            android.util.Log.e("Onboarding3", "Error setting up click listeners", e)
            Toast.makeText(requireContext(), "Error setting up buttons: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}
