package com.simats.example.scholarshipfinder

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.simats.example.scholarshipfinder.databinding.ActivitySettingsBinding
import com.simats.example.scholarshipfinder.retrofit.ApiClient
import com.simats.example.scholarshipfinder.utils.SessionManager
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import org.json.JSONObject

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)

        binding.backButton.setOnClickListener {
            finish()
        }

        binding.editProfileButton.setOnClickListener {
            // Open Review Profile for editing
            startActivity(Intent(this, ReviewProfileActivity::class.java))
        }

        // Load profile data
        loadProfileData()

        setupBottomNavigation()
        setupLogoutButton()
    }

    override fun onResume() {
        super.onResume()
        // Refresh profile data when returning from edit
        loadProfileData()
    }

    private fun loadProfileData() {
        val studentId = sessionManager.getStudentId()
        if (studentId == -1) return

        binding.userName.text = sessionManager.getStudentName() ?: "User"

        ApiClient.apiService.getProfile(studentId)
            .enqueue(object : Callback<com.simats.example.scholarshipfinder.model.FullProfileResponse> {
                override fun onResponse(
                    call: Call<com.simats.example.scholarshipfinder.model.FullProfileResponse>,
                    response: Response<com.simats.example.scholarshipfinder.model.FullProfileResponse>
                ) {
                    if (response.isSuccessful && response.body()?.status == "success") {
                        val data = response.body()?.data
                        updateProfileUI(data)
                    } else {
                        Log.e("Settings", "Failed to fetch profile: ${response.message()}")
                    }
                }

                override fun onFailure(call: Call<com.simats.example.scholarshipfinder.model.FullProfileResponse>, t: Throwable) {
                    Log.e("Settings", "API call failed", t)
                    Toast.makeText(this@SettingsActivity, "Failed to load profile", Toast.LENGTH_SHORT).show()
                }
            })
    }

    private fun updateProfileUI(data: com.simats.example.scholarshipfinder.model.ProfileData?) {
        data?.let { profile ->
            // Header
            binding.userName.text = profile.name ?: sessionManager.getStudentName() ?: "User"
            
            val education = profile.academic_details?.education_level ?: ""
            val category = profile.category_details?.category ?: ""
            
            if (education.isNotEmpty() || category.isNotEmpty()) {
                binding.userDetails.text = listOf(education, category)
                    .filter { it.isNotEmpty() }
                    .joinToString(" • ")
            }

            // Fields
            try {
                // Find views
                val profileAge = findViewById<TextView>(R.id.profileAge)
                val profileGender = findViewById<TextView>(R.id.profileGender)
                val profileState = findViewById<TextView>(R.id.profileState)
                val profileEducation = findViewById<TextView>(R.id.profileEducation)
                val profileMarks = findViewById<TextView>(R.id.profileMarks)
                val profileParentJob = findViewById<TextView>(R.id.profileParentJob)
                val profileIncome = findViewById<TextView>(R.id.profileIncome)
                val profileCategory = findViewById<TextView>(R.id.profileCategory)
                val profileFullName = findViewById<TextView>(R.id.profileFullName)

                profileFullName.text = profile.name ?: "N/A"
                
                // Basic
                val basic = profile.basic_details
                profileAge.text = basic?.dob ?: "N/A" // Using DOB as Age placeholder as per layout
                profileGender.text = basic?.gender ?: "N/A"
                profileState.text = basic?.state ?: "N/A"

                // Academic
                val academic = profile.academic_details
                profileEducation.text = academic?.education_level ?: "N/A"
                profileMarks.text = if (academic?.percentage != null) "${academic.percentage}%" else "N/A"

                // Parent
                val parent = profile.parent_details
                profileParentJob.text = parent?.parent_job_type ?: "N/A"

                // Income
                val income = profile.income_details
                profileIncome.text = income?.income_range ?: "N/A"

                // Category
                val cat = profile.category_details
                profileCategory.text = cat?.category ?: "N/A"

            } catch (e: Exception) {
                Log.e("Settings", "Error updating fields", e)
            }
        }
    }

    private fun setupBottomNavigation() {
        binding.bottomNavigation.selectedItemId = R.id.navigation_settings

        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navigation_home -> {
                    startActivity(Intent(this, HomeActivity::class.java))
                    finish()
                    true
                }
                R.id.navigation_search -> {
                    startActivity(Intent(this, SearchActivity::class.java))
                    finish()
                    true
                }
                R.id.navigation_saved -> {
                    startActivity(Intent(this, SavedScholarshipsActivity::class.java))
                    finish()
                    true
                }
                R.id.navigation_settings -> {
                    true
                }
                else -> false
            }
        }
    }

    private fun setupLogoutButton() {
        // Find logout option if exists and set click listener
        // For now, we'll add logout to edit profile button long press
        binding.editProfileButton.setOnLongClickListener {
            showLogoutDialog()
            true
        }
    }

    private fun showLogoutDialog() {
        AlertDialog.Builder(this)
            .setTitle("Logout")
            .setMessage("Are you sure you want to logout?")
            .setPositiveButton("Yes") { _, _ ->
                sessionManager.clearSession()
                val intent = Intent(this, SplashActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
