package com.example.nuvio.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.nuvio.R

class ModernNavigationBarFragment : Fragment() {

    private var currentSelectedTab = 0
    private val tabIds = listOf(
        R.id.nav_home,
        R.id.nav_habits,
        R.id.nav_mood,
        R.id.nav_stats,
        R.id.nav_profile
    )

    private val iconIds = listOf(
        R.id.nav_home_icon,
        R.id.nav_habits_icon,
        R.id.nav_mood_icon,
        R.id.nav_stats_icon,
        R.id.nav_profile_icon
    )

    private val textIds = listOf(
        R.id.nav_home_text,
        R.id.nav_habits_text,
        R.id.nav_mood_text,
        R.id.nav_stats_text,
        R.id.nav_profile_text
    )

    private val filledIcons = listOf(
        R.drawable.ic_nav_home_filled,
        R.drawable.ic_nav_habits_filled,
        R.drawable.ic_nav_mood_filled,
        R.drawable.ic_nav_stats_filled,
        R.drawable.ic_nav_profile_filled
    )

    private val outlineIcons = listOf(
        R.drawable.ic_nav_home,
        R.drawable.ic_nav_habits,
        R.drawable.ic_nav_mood,
        R.drawable.ic_nav_stats,
        R.drawable.ic_nav_profile
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.modern_navigation_bar, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupNavigationListeners(view)
        setSelectedTab(0) // Default to home
    }

    private fun setupNavigationListeners(view: View) {
        // Home tab
        view.findViewById<LinearLayout>(R.id.nav_home).setOnClickListener {
            setSelectedTab(0)
            findNavController().navigate(R.id.dashboardFragment)
        }

        // Habits tab
        view.findViewById<LinearLayout>(R.id.nav_habits).setOnClickListener {
            setSelectedTab(1)
            findNavController().navigate(R.id.habitTrackerFragment)
        }

        // Mood tab
        view.findViewById<LinearLayout>(R.id.nav_mood).setOnClickListener {
            setSelectedTab(2)
            findNavController().navigate(R.id.moodJournalFragment)
        }

        // Stats tab
        view.findViewById<LinearLayout>(R.id.nav_stats).setOnClickListener {
            setSelectedTab(3)
            findNavController().navigate(R.id.statsFragment)
        }

        // Profile tab
        view.findViewById<LinearLayout>(R.id.nav_profile).setOnClickListener {
            setSelectedTab(4)
            findNavController().navigate(R.id.profileFragment)
        }
    }

    private fun setSelectedTab(tabIndex: Int) {
        currentSelectedTab = tabIndex

        // Reset all tabs to unselected state
        for (i in tabIds.indices) {
            val tab = view?.findViewById<LinearLayout>(tabIds[i])
            val icon = view?.findViewById<ImageView>(iconIds[i])
            val text = view?.findViewById<TextView>(textIds[i])

            tab?.isSelected = false
            icon?.setImageResource(outlineIcons[i])
            text?.setTextColor(resources.getColor(android.R.color.darker_gray, null))
        }

        // Set selected tab
        val selectedTab = view?.findViewById<LinearLayout>(tabIds[tabIndex])
        val selectedIcon = view?.findViewById<ImageView>(iconIds[tabIndex])
        val selectedText = view?.findViewById<TextView>(textIds[tabIndex])

        selectedTab?.isSelected = true
        selectedIcon?.setImageResource(filledIcons[tabIndex])
        selectedText?.setTextColor(resources.getColor(R.color.colorPrimary, null))
    }

    fun updateSelectedTab(tabIndex: Int) {
        setSelectedTab(tabIndex)
    }
}
