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

class NewOnboardingFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.onboarding_screen_new, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val btnGetStarted = view.findViewById<Button>(R.id.btn_get_started)
        val tvHaveAccount = view.findViewById<TextView>(R.id.tv_have_account)

        // Handle Get Started button click
        btnGetStarted.setOnClickListener {
            // Navigate to dashboard (using existing navigation)
            findNavController().navigate(R.id.dashboardFragment)
        }

        // Handle "I have an account" link click
        tvHaveAccount.setOnClickListener {
            // Navigate to dashboard for now (can be changed to sign in later)
            findNavController().navigate(R.id.dashboardFragment)
        }
    }
}
