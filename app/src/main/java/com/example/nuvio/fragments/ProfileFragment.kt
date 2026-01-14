package com.example.nuvio.fragments

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.nuvio.R

class ProfileFragment : Fragment() {

    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var tvProfileName: TextView
    private lateinit var tvProfileEmail: TextView
    
    companion object {
        private const val PREFS_NAME = "profile_prefs"
        private const val KEY_NAME = "profile_name"
        private const val KEY_EMAIL = "profile_email"
        private const val KEY_AGE = "profile_age"
        private const val KEY_BIO = "profile_bio"
        private const val KEY_NOTIFICATIONS_ENABLED = "notifications_enabled"
        private const val KEY_DARK_MODE_ENABLED = "dark_mode_enabled"
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // Initialize SharedPreferences
        sharedPreferences = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        
        setupUI(view)
        loadProfileData()
    }

    private fun setupUI(view: View) {
        val btnBack = view.findViewById<ImageButton>(R.id.btn_back)
        val btnEditProfile = view.findViewById<Button>(R.id.btn_edit_profile)
        val btnSettings = view.findViewById<Button>(R.id.btn_settings)
        val btnNotifications = view.findViewById<Button>(R.id.btn_notifications)
        val btnPrivacy = view.findViewById<Button>(R.id.btn_privacy)
        val btnAbout = view.findViewById<Button>(R.id.btn_about)
        val btnHelp = view.findViewById<Button>(R.id.btn_help)
        val btnLogout = view.findViewById<Button>(R.id.btn_logout)
        val switchNotifications = view.findViewById<Switch>(R.id.switch_notifications)
        val switchDarkMode = view.findViewById<Switch>(R.id.switch_dark_mode)
        
        // Initialize profile display elements
        tvProfileName = view.findViewById<TextView>(R.id.tv_profile_name)
        tvProfileEmail = view.findViewById<TextView>(R.id.tv_profile_email)

        btnBack?.setOnClickListener {
            findNavController().navigateUp()
        }

        btnEditProfile?.setOnClickListener {
            showEditProfileDialog()
        }

        btnSettings?.setOnClickListener {
            // Settings functionality coming soon
        }

        btnNotifications?.setOnClickListener {
            // Notification settings functionality coming soon
        }

        btnPrivacy?.setOnClickListener {
            // Privacy settings functionality coming soon
        }

        btnAbout?.setOnClickListener {
            showAboutDialog()
        }

        btnHelp?.setOnClickListener {
            // Help & Support functionality coming soon
        }

        btnLogout?.setOnClickListener {
            showLogoutDialog()
        }

        switchNotifications?.setOnCheckedChangeListener { _, isChecked ->
            saveSetting(KEY_NOTIFICATIONS_ENABLED, isChecked)
            android.util.Log.d("ProfileFragment", "Notifications setting saved: $isChecked")
        }

        switchDarkMode?.setOnCheckedChangeListener { _, isChecked ->
            saveSetting(KEY_DARK_MODE_ENABLED, isChecked)
            android.util.Log.d("ProfileFragment", "Dark mode setting saved: $isChecked")
        }
    }

    private fun showEditProfileDialog() {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_edit_profile, null)
        
        val etName = dialogView.findViewById<EditText>(R.id.et_profile_name)
        val etEmail = dialogView.findViewById<EditText>(R.id.et_profile_email)
        val etAge = dialogView.findViewById<EditText>(R.id.et_profile_age)
        val etBio = dialogView.findViewById<EditText>(R.id.et_profile_bio)
        
        // Load current profile data
        val currentName = sharedPreferences.getString(KEY_NAME, "John Doe") ?: "John Doe"
        val currentEmail = sharedPreferences.getString(KEY_EMAIL, "john.doe@example.com") ?: "john.doe@example.com"
        val currentAge = sharedPreferences.getString(KEY_AGE, "25") ?: "25"
        val currentBio = sharedPreferences.getString(KEY_BIO, "Wellness enthusiast and mood tracker") ?: "Wellness enthusiast and mood tracker"
        
        etName.setText(currentName)
        etEmail.setText(currentEmail)
        etAge.setText(currentAge)
        etBio.setText(currentBio)
        
        val dialog = android.app.AlertDialog.Builder(requireContext())
            .setTitle("Edit Profile")
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                val name = etName.text.toString().trim()
                val email = etEmail.text.toString().trim()
                val age = etAge.text.toString().trim()
                val bio = etBio.text.toString().trim()
                
                if (name.isNotEmpty()) {
                    saveProfileData(name, email, age, bio)
                    updateProfileDisplay()
                    android.util.Log.d("ProfileFragment", "Profile data saved successfully")
                    android.widget.Toast.makeText(requireContext(), "Profile updated successfully!", android.widget.Toast.LENGTH_SHORT).show()
                } else {
                    android.widget.Toast.makeText(requireContext(), "Please enter a valid name", android.widget.Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .create()
        
        dialog.show()
    }

    private fun showAboutDialog() {
        val aboutText = """
            Nuvio Wellness App
            Version 1.0.0
            
            A comprehensive wellness tracking app that helps you:
            • Track daily habits and mood
            • Monitor hydration and health
            • Visualize progress with charts
            • Stay motivated with reminders
            
            Built with ❤️ for your wellness journey.
        """.trimIndent()
        
        android.app.AlertDialog.Builder(requireContext())
            .setTitle("About Nuvio")
            .setMessage(aboutText)
            .setPositiveButton("OK", null)
            .show()
    }

    private fun showLogoutDialog() {
        android.app.AlertDialog.Builder(requireContext())
            .setTitle("Logout")
            .setMessage("Are you sure you want to logout?")
            .setPositiveButton("Logout") { _, _ ->
                // Navigate back to dashboard
                findNavController().navigateUp()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun loadProfileData() {
        try {
            android.util.Log.d("ProfileFragment", "Loading profile data...")
            
            // Load profile data from SharedPreferences
            val name = sharedPreferences.getString(KEY_NAME, "John Doe") ?: "John Doe"
            val email = sharedPreferences.getString(KEY_EMAIL, "john.doe@example.com") ?: "john.doe@example.com"
            val notificationsEnabled = sharedPreferences.getBoolean(KEY_NOTIFICATIONS_ENABLED, true)
            val darkModeEnabled = sharedPreferences.getBoolean(KEY_DARK_MODE_ENABLED, false)
            
            // Update UI with loaded data
            tvProfileName.text = name
            tvProfileEmail.text = email
            
            // Update switches
            val switchNotifications = requireView().findViewById<Switch>(R.id.switch_notifications)
            val switchDarkMode = requireView().findViewById<Switch>(R.id.switch_dark_mode)
            
            switchNotifications?.isChecked = notificationsEnabled
            switchDarkMode?.isChecked = darkModeEnabled
            
            android.util.Log.d("ProfileFragment", "Profile data loaded successfully")
            
        } catch (e: Exception) {
            android.util.Log.e("ProfileFragment", "Error loading profile data", e)
        }
    }
    
    private fun saveProfileData(name: String, email: String, age: String, bio: String) {
        try {
            android.util.Log.d("ProfileFragment", "Saving profile data...")
            
            val editor = sharedPreferences.edit()
            editor.putString(KEY_NAME, name)
            editor.putString(KEY_EMAIL, email)
            editor.putString(KEY_AGE, age)
            editor.putString(KEY_BIO, bio)
            editor.apply()
            
            android.util.Log.d("ProfileFragment", "Profile data saved successfully")
            
        } catch (e: Exception) {
            android.util.Log.e("ProfileFragment", "Error saving profile data", e)
        }
    }
    
    private fun saveSetting(key: String, value: Boolean) {
        try {
            val editor = sharedPreferences.edit()
            editor.putBoolean(key, value)
            editor.apply()
            android.util.Log.d("ProfileFragment", "Setting $key saved: $value")
        } catch (e: Exception) {
            android.util.Log.e("ProfileFragment", "Error saving setting $key", e)
        }
    }
    
    private fun updateProfileDisplay() {
        try {
            val name = sharedPreferences.getString(KEY_NAME, "John Doe") ?: "John Doe"
            val email = sharedPreferences.getString(KEY_EMAIL, "john.doe@example.com") ?: "john.doe@example.com"
            
            tvProfileName.text = name
            tvProfileEmail.text = email
            
            android.util.Log.d("ProfileFragment", "Profile display updated")
            
        } catch (e: Exception) {
            android.util.Log.e("ProfileFragment", "Error updating profile display", e)
        }
    }
}
