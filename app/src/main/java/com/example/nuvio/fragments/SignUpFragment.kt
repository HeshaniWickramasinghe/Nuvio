package com.example.nuvio.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.nuvio.R
import com.google.android.material.textfield.TextInputEditText

class SignUpFragment : Fragment() {

    private lateinit var etFullName: TextInputEditText
    private lateinit var etEmail: TextInputEditText
    private lateinit var etPassword: TextInputEditText
    private lateinit var etConfirmPassword: TextInputEditText
    private lateinit var cbTermsConditions: CheckBox
    private lateinit var btnSignUp: Button
    private lateinit var btnGoogleSignUp: ImageButton
    private lateinit var btnFacebookSignUp: ImageButton
    private lateinit var tvSignInLink: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_sign_up, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupUI(view)
        setupClickListeners()
    }

    private fun setupUI(view: View) {
        etFullName = view.findViewById(R.id.et_signup_fullname)
        etEmail = view.findViewById(R.id.et_signup_email)
        etPassword = view.findViewById(R.id.et_signup_password)
        etConfirmPassword = view.findViewById(R.id.et_signup_confirm_password)
        cbTermsConditions = view.findViewById(R.id.cb_terms_conditions)
        btnSignUp = view.findViewById(R.id.btn_sign_up)
        btnGoogleSignUp = view.findViewById(R.id.btn_google_signup)
        btnFacebookSignUp = view.findViewById(R.id.btn_facebook_signup)
        tvSignInLink = view.findViewById(R.id.tv_sign_in_link)
    }

    private fun setupClickListeners() {
        // Sign Up Button
        btnSignUp.setOnClickListener {
            handleSignUp()
        }

        // Google Sign Up
        btnGoogleSignUp.setOnClickListener {
            handleGoogleSignUp()
        }

        // Facebook Sign Up
        btnFacebookSignUp.setOnClickListener {
            handleFacebookSignUp()
        }

        // Sign In Link
        tvSignInLink.setOnClickListener {
            navigateToSignIn()
        }
    }

    private fun handleSignUp() {
        val fullName = etFullName.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString().trim()
        val confirmPassword = etConfirmPassword.text.toString().trim()
        val termsAccepted = cbTermsConditions.isChecked

        // Validation
        if (!isValidInput(fullName, email, password, confirmPassword, termsAccepted)) {
            return
        }

        // Show loading state
        btnSignUp.isEnabled = false
        btnSignUp.text = "Creating Account..."

        // Simulate sign up process
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            try {
                // Here you would implement actual registration logic
                // For now, we'll simulate a successful sign up
                android.util.Log.d("SignUpFragment", "Sign up attempt: $email")
                
                // Save user credentials
                saveUserCredentials(fullName, email, password)

                // Show success message
                showSuccessMessage()

                // Navigate to main app
                navigateToMainApp()
                
            } catch (e: Exception) {
                android.util.Log.e("SignUpFragment", "Sign up error", e)
                showError("Account creation failed. Please try again.")
            } finally {
                // Reset button state
                btnSignUp.isEnabled = true
                btnSignUp.text = "Create Account"
            }
        }, 2000)
    }

    private fun handleGoogleSignUp() {
        android.util.Log.d("SignUpFragment", "Google sign up clicked")
        Toast.makeText(requireContext(), "Google Sign Up - Coming Soon!", Toast.LENGTH_SHORT).show()
    }

    private fun handleFacebookSignUp() {
        android.util.Log.d("SignUpFragment", "Facebook sign up clicked")
        Toast.makeText(requireContext(), "Facebook Sign Up - Coming Soon!", Toast.LENGTH_SHORT).show()
    }

    private fun navigateToSignIn() {
        try {
            findNavController().navigate(R.id.action_signUpFragment_to_signInFragment)
        } catch (e: Exception) {
            android.util.Log.e("SignUpFragment", "Navigation error", e)
            Toast.makeText(requireContext(), "Navigation error", Toast.LENGTH_SHORT).show()
        }
    }

    private fun navigateToMainApp() {
        try {
            // Navigate to main dashboard
            findNavController().navigate(R.id.action_signUpFragment_to_dashboardFragment)
        } catch (e: Exception) {
            android.util.Log.e("SignUpFragment", "Navigation to main app failed", e)
            Toast.makeText(requireContext(), "Navigation failed", Toast.LENGTH_SHORT).show()
        }
    }

    private fun isValidInput(
        fullName: String,
        email: String,
        password: String,
        confirmPassword: String,
        termsAccepted: Boolean
    ): Boolean {
        var isValid = true

        // Full Name validation
        if (fullName.isEmpty()) {
            etFullName.error = "Full name is required"
            etFullName.requestFocus()
            isValid = false
        } else if (fullName.length < 2) {
            etFullName.error = "Full name must be at least 2 characters"
            etFullName.requestFocus()
            isValid = false
        } else {
            etFullName.error = null
        }

        // Email validation
        if (email.isEmpty()) {
            etEmail.error = "Email is required"
            etEmail.requestFocus()
            isValid = false
        } else if (!isValidEmail(email)) {
            etEmail.error = "Please enter a valid email"
            etEmail.requestFocus()
            isValid = false
        } else {
            etEmail.error = null
        }

        // Password validation
        if (password.isEmpty()) {
            etPassword.error = "Password is required"
            etPassword.requestFocus()
            isValid = false
        } else if (password.length < 6) {
            etPassword.error = "Password must be at least 6 characters"
            etPassword.requestFocus()
            isValid = false
        } else if (!isValidPassword(password)) {
            etPassword.error = "Password must contain at least one letter and one number"
            etPassword.requestFocus()
            isValid = false
        } else {
            etPassword.error = null
        }

        // Confirm Password validation
        if (confirmPassword.isEmpty()) {
            etConfirmPassword.error = "Please confirm your password"
            etConfirmPassword.requestFocus()
            isValid = false
        } else if (password != confirmPassword) {
            etConfirmPassword.error = "Passwords do not match"
            etConfirmPassword.requestFocus()
            isValid = false
        } else {
            etConfirmPassword.error = null
        }

        // Terms and Conditions validation
        if (!termsAccepted) {
            Toast.makeText(requireContext(), "Please accept the Terms of Service and Privacy Policy", Toast.LENGTH_LONG).show()
            isValid = false
        }

        return isValid
    }

    private fun isValidEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    private fun isValidPassword(password: String): Boolean {
        // Check if password contains at least one letter and one number
        val hasLetter = password.any { it.isLetter() }
        val hasDigit = password.any { it.isDigit() }
        return hasLetter && hasDigit
    }

    private fun saveUserCredentials(fullName: String, email: String, password: String) {
        try {
            val prefs = requireContext().getSharedPreferences("user_prefs", android.content.Context.MODE_PRIVATE)
            val editor = prefs.edit()
            editor.putString("user_fullname", fullName)
            editor.putString("user_email", email)
            editor.putString("user_password", password) // Store password for validation
            editor.putBoolean("user_logged_in", true)
            editor.putBoolean("account_created", true)
            editor.apply()
            android.util.Log.d("SignUpFragment", "User credentials saved")
        } catch (e: Exception) {
            android.util.Log.e("SignUpFragment", "Error saving user credentials", e)
        }
    }

    private fun showSuccessMessage() {
        Toast.makeText(requireContext(), "Account created successfully! Welcome to Nuvio! 🌟", Toast.LENGTH_LONG).show()
    }

    private fun showError(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show()
    }
}
