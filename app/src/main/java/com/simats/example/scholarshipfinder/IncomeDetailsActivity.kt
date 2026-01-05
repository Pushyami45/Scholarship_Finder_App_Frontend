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

class IncomeDetailsActivity : AppCompatActivity() {
    
    private lateinit var sessionManager: SessionManager
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_income_details)
        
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
            val incomeRange = when (findViewById<RadioGroup>(R.id.incomeRadioGroup).checkedRadioButtonId) {
                R.id.below2_5 -> "Below 2.5 LPA"
                R.id.between2_5and5 -> "2.5-5 LPA"
                R.id.between5and8 -> "5-8 LPA"
                R.id.between8and10 -> "8-10 LPA"
                R.id.above10 -> "Above 10 LPA"
                else -> ""
            }
            
            if (incomeRange.isEmpty()) {
                Toast.makeText(this, "Please select income range", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            saveIncomeDetails(incomeRange)
        }

        val backButtonPage = findViewById<Button>(R.id.backButtonPage)
        backButtonPage.setOnClickListener {
            finish()
        }
    }
    
    private fun saveIncomeDetails(incomeRange: String) {
        val nextButton = findViewById<Button>(R.id.nextButtonPage)
        nextButton.isEnabled = false
        nextButton.text = "Saving..."
        
        val studentId = sessionManager.getStudentId()
        
        val call = ApiClient.apiService.saveIncomeDetails(studentId, incomeRange)
        
        call.enqueue(object : Callback<GenericResponse> {
            override fun onResponse(call: Call<GenericResponse>, response: Response<GenericResponse>) {
                nextButton.isEnabled = true
                nextButton.text = "Next"
                
                if (response.isSuccessful && response.body()?.status == "success") {
                    Toast.makeText(this@IncomeDetailsActivity, "Income details saved!", Toast.LENGTH_SHORT).show()
                    
                    val intent = Intent(this@IncomeDetailsActivity, CategoryDetailsActivity::class.java)
                    startActivity(intent)
                } else {
                    Toast.makeText(this@IncomeDetailsActivity, 
                        response.body()?.message ?: "Failed to save details", 
                        Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<GenericResponse>, t: Throwable) {
                nextButton.isEnabled = true
                nextButton.text = "Next"
                Toast.makeText(this@IncomeDetailsActivity, "Connection error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}
