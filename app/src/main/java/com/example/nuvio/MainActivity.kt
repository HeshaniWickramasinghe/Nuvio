package com.example.nuvio

import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.appbar.MaterialToolbar

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        
        setupNavigation()
    }
    
    private fun setupNavigation() {
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController
        
        val bottomNavigationView = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        
        // Setup bottom navigation
        bottomNavigationView?.setupWithNavController(navController)
        
        // Hide/show bottom navigation and toolbar based on current destination
        navController.addOnDestinationChangedListener { _, destination, _ ->
            val isMainApp = destination.id in setOf(
                R.id.dashboardFragment,
                R.id.moodJournalFragment,
                R.id.habitTrackerFragment,
                R.id.hydrationFragment,
                R.id.statsFragment,
                R.id.calendarFragment,
                R.id.profileFragment
            )
            
            android.util.Log.d("Navigation", "Current destination: ${destination.id}, isMainApp: $isMainApp")
            
            bottomNavigationView?.visibility = if (isMainApp) View.VISIBLE else View.GONE
            toolbar?.visibility = if (isMainApp) View.VISIBLE else View.GONE
        }
    }
    
    override fun onSupportNavigateUp(): Boolean {
        val navController = (supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment).navController
        return navController.navigateUp() || super.onSupportNavigateUp()
    }
}