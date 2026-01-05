package com.simats.example.scholarshipfinder

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.util.Patterns
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import com.simats.example.scholarshipfinder.databinding.ActivityLoginBinding
import com.simats.example.scholarshipfinder.model.LoginResponse
import com.simats.example.scholarshipfinder.retrofit.ApiClient
import com.simats.example.scholarshipfinder.utils.SessionManager
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private var userType: String = "Student"
    private lateinit var sessionManager: SessionManager

    companion object {
        private const val TAG = "LoginActivity"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        try {
            sessionManager = SessionManager(this)

            if (sessionManager.isLoggedIn()) {
                if (sessionManager.getUserType() == "Admin") {
                    navigateToAdminDashboard()
                } else {
                    navigateToHome()
                }
                return
            }

            binding = ActivityLoginBinding.inflate(layoutInflater)
            setContentView(binding.root)

            initializeUI()

        } catch (e: Exception) {
            Log.e(TAG, "Error in onCreate", e)
            Toast.makeText(this, "Error loading login screen", Toast.LENGTH_LONG).show()
        }
    }

    private fun initializeUI() {
        loadRememberedEmail()
        setupToggleButton()
        setupClickListeners()
    }

    private fun loadRememberedEmail() {
        try {
            val savedEmail = sessionManager.getSavedEmail()
            if (savedEmail.isNotEmpty()) {
                binding.emailEditText.setText(savedEmail)
                binding.rememberMeCheckbox.isChecked = true
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error loading remembered email", e)
        }
    }

    private fun setupToggleButton() {
        try {
            val passedUserType = intent.getStringExtra("USER_TYPE") ?: "Student"
            userType = passedUserType

            if (passedUserType == "Admin") {
                binding.toggleButton.check(R.id.adminButton)
                binding.emailLayout.hint = "Username"
            } else {
                binding.toggleButton.check(R.id.studentButton)
                binding.emailLayout.hint = "Email Address"
            }

            binding.toggleButton.addOnButtonCheckedListener { _, checkedId, isChecked ->
                if (isChecked) {
                    userType = when (checkedId) {
                        R.id.studentButton -> "Student"
                        R.id.adminButton -> "Admin"
                        else -> "Student"
                    }
                    binding.emailLayout.hint = if (userType == "Admin") "Username" else "Email Address"
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error setting up toggle button", e)
        }
    }

    private fun setupClickListeners() {
        binding.loginButton.setOnClickListener {
            validateAndLogin()
        }

        binding.registerText.setOnClickListener {
            try {
                startActivity(Intent(this, RegisterActivity::class.java))
            } catch (e: Exception) {
                Log.e(TAG, "Error navigating to register", e)
                Toast.makeText(this, "Unable to open registration", Toast.LENGTH_SHORT).show()
            }
        }

        binding.forgotPasswordText.setOnClickListener {
            Toast.makeText(this, "Password reset feature coming soon!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun validateAndLogin() {
        val email = binding.emailEditText.text.toString().trim()
        val password = binding.passwordEditText.text.toString()

        binding.emailLayout.error = null
        binding.passwordLayout.error = null

        when {
            email.isEmpty() -> {
                binding.emailLayout.error = "Email is required"
                binding.emailEditText.requestFocus()
                return
            }
            userType == "Student" && !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                binding.emailLayout.error = "Please enter a valid email address"
                binding.emailEditText.requestFocus()
                return
            }
            password.isEmpty() -> {
                binding.passwordLayout.error = "Password is required"
                binding.passwordEditText.requestFocus()
                return
            }
            password.length < 4 -> {
                binding.passwordLayout.error = "Password must be at least 4 characters"
                binding.passwordEditText.requestFocus()
                return
            }
        }

        loginUser(email, password)
    }

    private fun showLoading(show: Boolean) {
        try {
            binding.loadingOverlay.visibility = if (show) View.VISIBLE else View.GONE
            binding.loginButton.isEnabled = !show
        } catch (e: Exception) {
            Log.e(TAG, "Error showing/hiding loading", e)
        }
    }

    private fun loginUser(email: String, password: String) {
        showLoading(true)
        Log.d(TAG, "Attempting login with email: $email, type: $userType")

        try {
            val call = ApiClient.apiService.login(email, password, userType)

            call.enqueue(object : Callback<ResponseBody> {
                override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {
                    showLoading(false)

                    if (response.isSuccessful) {
                        val responseBody = response.body()?.string()
                        Log.d(TAG, "Response: $responseBody")

                        if (responseBody.isNullOrEmpty()) {
                            showError("Empty response from server")
                            return
                        }

                        try {
                            val loginResponse = Gson().fromJson(responseBody, LoginResponse::class.java)

                            if (loginResponse.status == "success") {
                                if (binding.rememberMeCheckbox.isChecked) {
                                    sessionManager.saveRememberMe(email)
                                } else {
                                    sessionManager.clearRememberedEmail()
                                }

                                val studentId = loginResponse.student_id ?: loginResponse.userId ?: -1
                                val name = loginResponse.name ?: ""
                                val profileCompleted = loginResponse.profile_completed ?: false
                                val type = if (loginResponse.userType == "Admin" || userType == "Admin") "Admin" else "Student"

                                if (studentId != -1) {
                                    sessionManager.saveStudentSession(studentId, name, email, profileCompleted, type)
                                }

                                Toast.makeText(this@LoginActivity, "Welcome, $name!", Toast.LENGTH_SHORT).show()

                                if (type == "Admin") {
                                    navigateToAdminDashboard()
                                } else if (profileCompleted) {
                                    navigateToHome()
                                } else {
                                    navigateToProfileSetup()
                                }
                            } else {
                                showError(loginResponse.message)
                            }
                        } catch (e: JsonSyntaxException) {
                            Log.e(TAG, "JSON parse error", e)
                            showError("Server returned invalid data")
                        }
                    } else {
                        val errorCode = response.code()
                        when (errorCode) {
                            404 -> showError("Server not found. Please check your connection.")
                            500 -> showError("Server error. Please try again later.")
                            else -> showError("Error: $errorCode")
                        }
                    }
                }

                override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
                    showLoading(false)
                    Log.e(TAG, "Connection error", t)

                    val message = when {
                        t.message?.contains("Unable to resolve host") == true ->
                            "No internet connection. Please check your network."
                        t.message?.contains("timeout") == true ->
                            "Connection timed out. Please try again."
                        else ->
                            "Connection error: ${t.message}"
                    }
                    showError(message)
                }
            })
        } catch (e: Exception) {
            showLoading(false)
            Log.e(TAG, "Error making login request", e)
            showError("Unable to connect to server")
        }
    }

    private fun navigateToHome() {
        try {
            val intent = Intent(this, HomeActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        } catch (e: Exception) {
            Log.e(TAG, "Error navigating to home", e)
        }
    }

    private fun navigateToAdminDashboard() {
        try {
            val intent = Intent(this, AdminDashboardActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        } catch (e: Exception) {
            Log.e(TAG, "Error navigating to admin dashboard", e)
        }
    }

    private fun navigateToProfileSetup() {
        try {
            val intent = Intent(this, BasicProfileActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        } catch (e: Exception) {
            Log.e(TAG, "Error navigating to profile setup", e)
        }
    }

    private fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
}
