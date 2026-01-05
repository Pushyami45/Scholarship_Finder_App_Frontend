package com.simats.example.scholarshipfinder

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText
import com.simats.example.scholarshipfinder.model.GenericResponse
import com.simats.example.scholarshipfinder.retrofit.ApiClient
import com.simats.example.scholarshipfinder.utils.SessionManager
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AcademicDetailsActivity : AppCompatActivity() {
    
    private lateinit var sessionManager: SessionManager
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_academic_details)
        
        sessionManager = SessionManager(this)
        
        if (!sessionManager.isLoggedIn()) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        val educationEditText = findViewById<AutoCompleteTextView>(R.id.educationEditText)
        val educationOptions = arrayOf("Class 10", "Class 12", "Undergraduate", "Postgraduate", "PhD", "Diploma", "Other")
        val educationAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, educationOptions)
        educationEditText.setAdapter(educationAdapter)

        val marksEditText = findViewById<TextInputEditText>(R.id.marksEditText)
        val boardEditText = findViewById<TextInputEditText>(R.id.boardEditText)

        val backButton = findViewById<ImageButton>(R.id.backButton)
        backButton.setOnClickListener {
            finish()
        }

        val nextButton = findViewById<Button>(R.id.nextButtonPage)
        nextButton.setOnClickListener {
            val educationLevel = educationEditText.text.toString().trim()
            val percentage = marksEditText.text.toString().trim()
            val college = boardEditText.text.toString().trim() // Using board field for college
            
            if (educationLevel.isEmpty()) {
                Toast.makeText(this, "Please select education level", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (percentage.isEmpty()) {
                Toast.makeText(this, "Please enter marks/percentage", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (college.isEmpty()) {
                Toast.makeText(this, "Please enter board/university", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Fix: Pass "N/A" for course and year since they are required by PHP but not in UI
            saveAcademicDetails(educationLevel, college, "N/A", "2024", percentage)
        }

        val backButtonPage = findViewById<Button>(R.id.backButtonPage)
        backButtonPage.setOnClickListener {
            finish()
        }
    }
    
    private fun saveAcademicDetails(educationLevel: String, college: String, course: String, year: String, percentage: String) {
        val nextButton = findViewById<Button>(R.id.nextButtonPage)
        nextButton.isEnabled = false
        nextButton.text = "Saving..."
        
        val studentId = sessionManager.getStudentId()
        
        val call = ApiClient.apiService.saveAcademicDetails(
            studentId, educationLevel, college, course, year, percentage
        )
        
        call.enqueue(object : Callback<GenericResponse> {
            override fun onResponse(call: Call<GenericResponse>, response: Response<GenericResponse>) {
                nextButton.isEnabled = true
                nextButton.text = "Next"
                
                if (response.isSuccessful && response.body()?.status == "success") {
                    Toast.makeText(this@AcademicDetailsActivity, "Academic details saved!", Toast.LENGTH_SHORT).show()
                    
                    // Navigate to parent details
                    val intent = Intent(this@AcademicDetailsActivity, ParentDetailsActivity::class.java)
                    startActivity(intent)
                } else {
                    Toast.makeText(this@AcademicDetailsActivity, 
                        response.body()?.message ?: "Failed to save details", 
                        Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<GenericResponse>, t: Throwable) {
                nextButton.isEnabled = true
                nextButton.text = "Next"
                Toast.makeText(this@AcademicDetailsActivity, "Connection error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}
