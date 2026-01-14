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

class OnboardingFragment2 : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_onboarding_2, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupClickListeners(view)
    }

    private fun setupClickListeners(view: View) {
        val btnSkip = view.findViewById<TextView>(R.id.btn_skip)
        val btnBack = view.findViewById<Button>(R.id.btn_back)
        val btnNext = view.findViewById<Button>(R.id.btn_next)


        btnBack?.setOnClickListener {
            findNavController().navigateUp()
        }

        btnNext?.setOnClickListener {
            findNavController().navigate(R.id.action_onboardingFragment2_to_onboardingFragment3)
        }
    }


}
