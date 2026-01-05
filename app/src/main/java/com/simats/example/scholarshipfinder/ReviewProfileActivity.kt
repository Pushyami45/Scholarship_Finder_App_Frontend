package com.simats.example.scholarshipfinder

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.simats.example.scholarshipfinder.databinding.ActivityReviewProfileBinding
import com.simats.example.scholarshipfinder.retrofit.ApiClient
import com.simats.example.scholarshipfinder.utils.SessionManager
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import org.json.JSONObject

class ReviewProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityReviewProfileBinding
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityReviewProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)
        val studentId = sessionManager.getStudentId()

        fetchProfileData(studentId)
        setupEditListeners()

        binding.confirmButton.setOnClickListener {
            // Mark profile as complete
            sessionManager.setProfileCompleted(true)
            val intent = Intent(this, HomeActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }

        binding.backButton.setOnClickListener { finish() }
        binding.backButtonPage.setOnClickListener { finish() }
    }

    override fun onResume() {
        super.onResume()
        // Refresh profile data when returning from edit screens
        val studentId = sessionManager.getStudentId()
        fetchProfileData(studentId)
    }

    private fun fetchProfileData(studentId: Int) {
        if (studentId == -1) return

        ApiClient.apiService.getFullProfile(studentId)
            .enqueue(object : Callback<okhttp3.ResponseBody> {
                override fun onResponse(
                    call: Call<okhttp3.ResponseBody>,
                    response: Response<okhttp3.ResponseBody>
                ) {
                    if (response.isSuccessful) {
                        try {
                            val jsonString = response.body()?.string() ?: return
                            val jsonObject = JSONObject(jsonString)
                            
                            if (jsonObject.optString("status") == "success") {
                                val data = jsonObject.optJSONObject("data")
                                updateUI(data)
                            }
                        } catch (e: Exception) {
                            Log.e("ReviewProfile", "Error parsing response", e)
                        }
                    }
                }

                override fun onFailure(call: Call<okhttp3.ResponseBody>, t: Throwable) {
                    Toast.makeText(this@ReviewProfileActivity, "Failed to load profile", Toast.LENGTH_SHORT).show()
                    Log.e("ReviewProfile", "API call failed", t)
                }
            })
    }

    private fun updateUI(data: JSONObject?) {
        data?.let {
            // Get student name from session or API
            val name = it.optString("name", "N/A")
            binding.nameValue.text = if (name.isNotEmpty()) name else sessionManager.getStudentName()

            // Get sections data
            val sections = it.optJSONObject("sections")
            
            // Basic profile
            sections?.optJSONObject("basic")?.optJSONObject("data")?.let { basic ->
                binding.ageValue.text = basic.optString("dob", "N/A")
                binding.genderValue.text = basic.optString("gender", "N/A")
                binding.stateValue.text = basic.optString("state", "N/A")
            }
            
            // Academic details
            sections?.optJSONObject("academic")?.optJSONObject("data")?.let { academic ->
                binding.educationValue.text = academic.optString("education_level", "N/A")
                binding.marksValue.text = academic.optString("percentage", "N/A")
                binding.boardValue.text = academic.optString("college", academic.optString("course", "N/A"))
            }
            
            // Parent details
            sections?.optJSONObject("parent")?.optJSONObject("data")?.let { parent ->
                binding.parentJobValue.text = parent.optString("parent_job_type", "N/A")
            }
            
            // Income details
            sections?.optJSONObject("income")?.optJSONObject("data")?.let { income ->
                binding.incomeValue.text = income.optString("income_range", "N/A")
            }
            
            // Category details
            sections?.optJSONObject("category")?.optJSONObject("data")?.let { category ->
                binding.categoryValue.text = category.optString("category", "N/A")
            }
        }
    }

    private fun setupEditListeners() {
        // Basic profile edits
        binding.editName.setOnClickListener { openActivityForResult(BasicProfileActivity::class.java) }
        binding.editAge.setOnClickListener { openActivityForResult(BasicProfileActivity::class.java) }
        binding.editGender.setOnClickListener { openActivityForResult(BasicProfileActivity::class.java) }
        binding.editState.setOnClickListener { openActivityForResult(BasicProfileActivity::class.java) }
        
        // Academic edits
        binding.editEducation.setOnClickListener { openActivityForResult(AcademicDetailsActivity::class.java) }
        binding.editMarks.setOnClickListener { openActivityForResult(AcademicDetailsActivity::class.java) }
        binding.editBoard.setOnClickListener { openActivityForResult(AcademicDetailsActivity::class.java) }
        
        // Parent details edit
        binding.editParentJob.setOnClickListener { openActivityForResult(ParentDetailsActivity::class.java) }
        
        // Income details edit
        binding.editIncome.setOnClickListener { openActivityForResult(IncomeDetailsActivity::class.java) }
        
        // Category details edit
        binding.editCategory.setOnClickListener { openActivityForResult(CategoryDetailsActivity::class.java) }
    }

    private fun openActivityForResult(clazz: Class<*>) {
        val intent = Intent(this, clazz)
        intent.putExtra("EDIT_MODE", true)
        startActivity(intent)
    }
}
