package com.example.nuvio.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.nuvio.R

class OnboardingScreen2Fragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.onboarding_screen_2, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val btnNext = view.findViewById<Button>(R.id.btn_next)
        val tvSkip = view.findViewById<TextView>(R.id.tv_skip)

        // Handle Next button click
        btnNext.setOnClickListener {
            // Navigate to dashboard (using existing navigation)
            findNavController().navigate(R.id.dashboardFragment)
        }

        // Handle Skip button click
        tvSkip.setOnClickListener {
            // Navigate directly to main app
            findNavController().navigate(R.id.dashboardFragment)
        }
    }
}
