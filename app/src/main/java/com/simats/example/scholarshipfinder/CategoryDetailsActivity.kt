package com.simats.example.scholarshipfinder

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.Toast
import com.google.android.material.chip.ChipGroup
import com.simats.example.scholarshipfinder.model.GenericResponse
import com.simats.example.scholarshipfinder.retrofit.ApiClient
import com.simats.example.scholarshipfinder.utils.SessionManager
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class CategoryDetailsActivity : AppCompatActivity() {
    
    private lateinit var sessionManager: SessionManager
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_category_details)
        
        sessionManager = SessionManager(this)
        
        if (!sessionManager.isLoggedIn()) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        val nextButton = findViewById<Button>(R.id.nextButtonPage)
        nextButton.setOnClickListener {
            val selectedChip = findViewById<ChipGroup>(R.id.categoryChipGroup).checkedChipId
            val category = when (selectedChip) {
                R.id.generalChip -> "General"
                R.id.scChip -> "SC"
                R.id.stChip -> "ST"
                R.id.obcChip -> "OBC"
                R.id.ewsChip -> "Minority"
                else -> ""
            }
            
            if (category.isEmpty()) {
                Toast.makeText(this, "Please select a category", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            saveCategoryDetails(category)
        }

        val backButton = findViewById<ImageButton>(R.id.backButton)
        backButton.setOnClickListener {
            finish()
        }

        val backButtonPage = findViewById<Button>(R.id.backButtonPage)
        backButtonPage.setOnClickListener {
            finish()
        }
    }
    
    private fun saveCategoryDetails(category: String) {
        val nextButton = findViewById<Button>(R.id.nextButtonPage)
        nextButton.isEnabled = false
        nextButton.text = "Saving..."
        
        val studentId = sessionManager.getStudentId()
        
        val call = ApiClient.apiService.saveCategoryDetails(studentId, category)
        
        call.enqueue(object : Callback<GenericResponse> {
            override fun onResponse(call: Call<GenericResponse>, response: Response<GenericResponse>) {
                nextButton.isEnabled = true
                nextButton.text = "Finish"
                
                if (response.isSuccessful && response.body()?.status == "success") {
                    sessionManager.setProfileCompleted(true)
                    Toast.makeText(this@CategoryDetailsActivity, "Profile completed!", Toast.LENGTH_SHORT).show()
                    
                    // Navigate to home
                    val intent = Intent(this@CategoryDetailsActivity, HomeActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                } else {
                    Toast.makeText(this@CategoryDetailsActivity, 
                        response.body()?.message ?: "Failed to save category", 
                        Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<GenericResponse>, t: Throwable) {
                nextButton.isEnabled = true
                nextButton.text = "Finish"
                Toast.makeText(this@CategoryDetailsActivity, "Connection error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}
