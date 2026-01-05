package com.simats.example.scholarshipfinder

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.simats.example.scholarshipfinder.model.GenericResponse
import com.simats.example.scholarshipfinder.retrofit.ApiClient
import com.simats.example.scholarshipfinder.utils.SessionManager
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ParentDetailsActivity : AppCompatActivity() {
    
    private lateinit var sessionManager: SessionManager
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_parent_details)
        
        sessionManager = SessionManager(this)
        
        if (!sessionManager.isLoggedIn()) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        val backButton = findViewById<ImageButton>(R.id.backButton)
        backButton.setOnClickListener {
            finish()
        }

        val nextButton = findViewById<Button>(R.id.nextButtonPage)
        nextButton.setOnClickListener {
            val parentJob = when (findViewById<RadioGroup>(R.id.parentJobRadioGroup).checkedRadioButtonId) {
                R.id.governmentRadioButton -> "Govt"
                R.id.privateRadioButton -> "Private"
                R.id.selfEmployedRadioButton -> "Self-Employed"
                R.id.dailyWageRadioButton -> "Daily Wage"
                R.id.unemployedRadioButton -> "Farmer"
                else -> ""
            }
            
            if (parentJob.isEmpty()) {
                Toast.makeText(this, "Please select parent job type", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            saveParentDetails(parentJob, parentJob) // Using job type as occupation for now
        }

        val backButtonPage = findViewById<Button>(R.id.backButtonPage)
        backButtonPage.setOnClickListener {
            finish()
        }
    }
    
    private fun saveParentDetails(parentJobType: String, occupation: String) {
        val nextButton = findViewById<Button>(R.id.nextButtonPage)
        nextButton.isEnabled = false
        nextButton.text = "Saving..."
        
        val studentId = sessionManager.getStudentId()
        
        val call = ApiClient.apiService.saveParentDetails(studentId, parentJobType, occupation)
        
        call.enqueue(object : Callback<GenericResponse> {
            override fun onResponse(call: Call<GenericResponse>, response: Response<GenericResponse>) {
                nextButton.isEnabled = true
                nextButton.text = "Next"
                
                if (response.isSuccessful && response.body()?.status == "success") {
                    Toast.makeText(this@ParentDetailsActivity, "Parent details saved!", Toast.LENGTH_SHORT).show()
                    
                    val intent = Intent(this@ParentDetailsActivity, IncomeDetailsActivity::class.java)
                    startActivity(intent)
                } else {
                    Toast.makeText(this@ParentDetailsActivity, 
                        response.body()?.message ?: "Failed to save details", 
                        Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<GenericResponse>, t: Throwable) {
                nextButton.isEnabled = true
                nextButton.text = "Next"
                Toast.makeText(this@ParentDetailsActivity, "Connection error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}
