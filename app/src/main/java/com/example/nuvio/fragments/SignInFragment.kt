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

class SignInFragment : Fragment() {

    private lateinit var etEmail: TextInputEditText
    private lateinit var etPassword: TextInputEditText
    private lateinit var cbRememberMe: CheckBox
    private lateinit var tvForgotPassword: TextView
    private lateinit var btnSignIn: Button
    private lateinit var btnGoogleSignIn: ImageButton
    private lateinit var btnFacebookSignIn: ImageButton
    private lateinit var tvSignUpLink: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_sign_in, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupUI(view)
        setupClickListeners()
    }

    private fun setupUI(view: View) {
        etEmail = view.findViewById(R.id.et_signin_email)
        etPassword = view.findViewById(R.id.et_signin_password)
        cbRememberMe = view.findViewById(R.id.cb_remember_me)
        tvForgotPassword = view.findViewById(R.id.tv_forgot_password)
        btnSignIn = view.findViewById(R.id.btn_sign_in)
        btnGoogleSignIn = view.findViewById(R.id.btn_google_signin)
        btnFacebookSignIn = view.findViewById(R.id.btn_facebook_signin)
        tvSignUpLink = view.findViewById(R.id.tv_sign_up_link)
    }

    private fun setupClickListeners() {
        // Sign In Button
        btnSignIn.setOnClickListener {
            handleSignIn()
        }

        // Forgot Password
        tvForgotPassword.setOnClickListener {
            handleForgotPassword()
        }

        // Google Sign In
        btnGoogleSignIn.setOnClickListener {
            handleGoogleSignIn()
        }

        // Facebook Sign In
        btnFacebookSignIn.setOnClickListener {
            handleFacebookSignIn()
        }

        // Sign Up Link
        tvSignUpLink.setOnClickListener {
            navigateToSignUp()
        }
    }

    private fun handleSignIn() {
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString().trim()
        val rememberMe = cbRememberMe.isChecked

        // Validation
        if (!isValidInput(email, password)) {
            return
        }

        // Show loading state
        btnSignIn.isEnabled = false
        btnSignIn.text = "Signing In..."

        // Validate credentials
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            try {
                android.util.Log.d("SignInFragment", "Sign in attempt: $email")
                
                // Check if account exists
                if (!accountExists(email)) {
                    android.util.Log.d("SignInFragment", "Sign in failed - account does not exist")
                    showError("No account found with this email. Please create an account first.")
                    return@postDelayed
                }
                
                // Validate credentials against stored data
                if (validateCredentials(email, password)) {
                    android.util.Log.d("SignInFragment", "Sign in successful")
                    
                    // Save remember me preference
                    if (rememberMe) {
                        saveRememberMePreference(email)
                    }

                    // Update login status
                    updateLoginStatus(email)

                    // Navigate to main app
                    navigateToMainApp()
                } else {
                    android.util.Log.d("SignInFragment", "Sign in failed - invalid credentials")
                    showError("Invalid password. Please check your password and try again.")
                }
                
            } catch (e: Exception) {
                android.util.Log.e("SignInFragment", "Sign in error", e)
                showError("Sign in failed. Please try again.")
            } finally {
                // Reset button state
                btnSignIn.isEnabled = true
                btnSignIn.text = "Sign In"
            }
        }, 2000)
    }

    private fun handleForgotPassword() {
        val email = etEmail.text.toString().trim()
        
        if (email.isEmpty()) {
            etEmail.error = "Please enter your email first"
            etEmail.requestFocus()
            return
        }

        if (!isValidEmail(email)) {
            etEmail.error = "Please enter a valid email"
            etEmail.requestFocus()
            return
        }

        // Show forgot password dialog
        showForgotPasswordDialog(email)
    }

    private fun handleGoogleSignIn() {
        android.util.Log.d("SignInFragment", "Google sign in clicked")
        Toast.makeText(requireContext(), "Google Sign In - Coming Soon!", Toast.LENGTH_SHORT).show()
    }

    private fun handleFacebookSignIn() {
        android.util.Log.d("SignInFragment", "Facebook sign in clicked")
        Toast.makeText(requireContext(), "Facebook Sign In - Coming Soon!", Toast.LENGTH_SHORT).show()
    }

    private fun navigateToSignUp() {
        try {
            findNavController().navigate(R.id.action_signInFragment_to_signUpFragment)
        } catch (e: Exception) {
            android.util.Log.e("SignInFragment", "Navigation error", e)
            Toast.makeText(requireContext(), "Navigation error", Toast.LENGTH_SHORT).show()
        }
    }

    private fun navigateToMainApp() {
        try {
            // Navigate to main dashboard
            findNavController().navigate(R.id.action_signInFragment_to_dashboardFragment)
        } catch (e: Exception) {
            android.util.Log.e("SignInFragment", "Navigation to main app failed", e)
            Toast.makeText(requireContext(), "Navigation failed", Toast.LENGTH_SHORT).show()
        }
    }

    private fun isValidInput(email: String, password: String): Boolean {
        var isValid = true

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

        if (password.isEmpty()) {
            etPassword.error = "Password is required"
            etPassword.requestFocus()
            isValid = false
        } else if (password.length < 6) {
            etPassword.error = "Password must be at least 6 characters"
            etPassword.requestFocus()
            isValid = false
        } else {
            etPassword.error = null
        }

        return isValid
    }

    private fun isValidEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    private fun accountExists(email: String): Boolean {
        try {
            val prefs = requireContext().getSharedPreferences("user_prefs", android.content.Context.MODE_PRIVATE)
            val storedEmail = prefs.getString("user_email", "")
            val accountCreated = prefs.getBoolean("account_created", false)
            
            android.util.Log.d("SignInFragment", "Checking if account exists: email=$email, storedEmail=$storedEmail, accountCreated=$accountCreated")
            
            return accountCreated && storedEmail == email
        } catch (e: Exception) {
            android.util.Log.e("SignInFragment", "Error checking if account exists", e)
            return false
        }
    }

    private fun validateCredentials(email: String, password: String): Boolean {
        try {
            val prefs = requireContext().getSharedPreferences("user_prefs", android.content.Context.MODE_PRIVATE)
            val storedEmail = prefs.getString("user_email", "")
            val storedPassword = prefs.getString("user_password", "")
            val accountCreated = prefs.getBoolean("account_created", false)
            
            android.util.Log.d("SignInFragment", "Validating credentials: email=$email, storedEmail=$storedEmail, accountCreated=$accountCreated")
            
            // Check if account exists and credentials match
            return accountCreated && storedEmail == email && storedPassword == password
        } catch (e: Exception) {
            android.util.Log.e("SignInFragment", "Error validating credentials", e)
            return false
        }
    }

    private fun updateLoginStatus(email: String) {
        try {
            val prefs = requireContext().getSharedPreferences("user_prefs", android.content.Context.MODE_PRIVATE)
            val editor = prefs.edit()
            editor.putBoolean("user_logged_in", true)
            editor.putString("current_user_email", email)
            editor.apply()
            android.util.Log.d("SignInFragment", "Login status updated")
        } catch (e: Exception) {
            android.util.Log.e("SignInFragment", "Error updating login status", e)
        }
    }

    private fun saveRememberMePreference(email: String) {
        try {
            val prefs = requireContext().getSharedPreferences("auth_prefs", android.content.Context.MODE_PRIVATE)
            val editor = prefs.edit()
            editor.putString("remembered_email", email)
            editor.putBoolean("remember_me", true)
            editor.apply()
            android.util.Log.d("SignInFragment", "Remember me preference saved")
        } catch (e: Exception) {
            android.util.Log.e("SignInFragment", "Error saving remember me preference", e)
        }
    }

    private fun showForgotPasswordDialog(email: String) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_forgot_password, null)
        
        val etResetEmail = dialogView.findViewById<TextInputEditText>(R.id.et_reset_email)
        val btnSendReset = dialogView.findViewById<Button>(R.id.btn_send_reset)
        val btnCancel = dialogView.findViewById<Button>(R.id.btn_cancel_reset)
        
        etResetEmail.setText(email)
        
        val dialog = androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Reset Password")
            .setMessage("Enter your email address and we'll send you a link to reset your password.")
            .setView(dialogView)
            .create()
        
        btnSendReset.setOnClickListener {
            val resetEmail = etResetEmail.text.toString().trim()
            if (resetEmail.isNotEmpty() && isValidEmail(resetEmail)) {
                Toast.makeText(requireContext(), "Password reset link sent to $resetEmail", Toast.LENGTH_LONG).show()
                dialog.dismiss()
            } else {
                etResetEmail.error = "Please enter a valid email"
            }
        }
        
        btnCancel.setOnClickListener {
            dialog.dismiss()
        }
        
        dialog.show()
    }

    private fun showError(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show()
    }
}
