package com.simats.example.scholarshipfinder

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.RadioGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.ChipGroup
import com.simats.example.scholarshipfinder.model.ScholarshipItem
import com.simats.example.scholarshipfinder.model.ScholarshipResponse
import com.simats.example.scholarshipfinder.retrofit.ApiClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class SmartFilteringActivity : AppCompatActivity() {
    
    private lateinit var categoryAutoComplete: AutoCompleteTextView
    private lateinit var incomeAutoComplete: AutoCompleteTextView
    private lateinit var genderAutoComplete: AutoCompleteTextView
    private lateinit var stateAutoComplete: AutoCompleteTextView
    private lateinit var educationAutoComplete: AutoCompleteTextView
    private lateinit var applyButton: Button
    private lateinit var resetButton: Button
    private lateinit var continueToRegisterButton: Button
    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var adapter: ApiScholarshipAdapter
    private var isOnboardingFlow = false
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_smart_filtering)
        
        // Check if this is onboarding flow (coming from EnterDetailsActivity)
        isOnboardingFlow = intent.getBooleanExtra("ONBOARDING_FLOW", false)
        
        initializeViews()
        setupDropdowns()
        setupButtons()
        setupRecyclerView()
        
        // Show continue button for onboarding flow
        if (isOnboardingFlow) {
            continueToRegisterButton.visibility = android.view.View.VISIBLE
            recyclerView.visibility = android.view.View.GONE
        }
    }
    
    private fun initializeViews() {
        categoryAutoComplete = findViewById(R.id.categoryAutoComplete)
        incomeAutoComplete = findViewById(R.id.incomeAutoComplete)
        genderAutoComplete = findViewById(R.id.genderAutoComplete)
        stateAutoComplete = findViewById(R.id.stateAutoComplete)
        educationAutoComplete = findViewById(R.id.educationAutoComplete)
        applyButton = findViewById(R.id.applyButton)
        resetButton = findViewById(R.id.resetButton)
        continueToRegisterButton = findViewById(R.id.continueToRegisterButton)
        recyclerView = findViewById(R.id.scholarshipsRecyclerView)
        progressBar = findViewById(R.id.progressBar)
        
        findViewById<ImageButton>(R.id.backButton).setOnClickListener {
            finish()
        }
    }
    
    private fun setupDropdowns() {
        // Category options
        val categoryOptions = arrayOf("General", "SC", "ST", "OBC", "Minority", "EWS")
        val categoryAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, categoryOptions)
        categoryAutoComplete.setAdapter(categoryAdapter)
        
        // Income options
        val incomeOptions = arrayOf("Below 2.5 LPA", "2.5-5 LPA", "5-8 LPA", "8-10 LPA", "Above 10 LPA")
        val incomeAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, incomeOptions)
        incomeAutoComplete.setAdapter(incomeAdapter)
        
        // Gender options
        val genderOptions = resources.getStringArray(R.array.gender_options)
        val genderAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, genderOptions)
        genderAutoComplete.setAdapter(genderAdapter)
        
        // State options
        val stateOptions = resources.getStringArray(R.array.india_states)
        val stateAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, stateOptions)
        stateAutoComplete.setAdapter(stateAdapter)
        
        // Education options
        val educationOptions = arrayOf("Class 10", "Class 12", "Undergraduate", "Postgraduate", "PhD", "Diploma", "Any")
        val educationAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, educationOptions)
        educationAutoComplete.setAdapter(educationAdapter)
    }
    
    private fun setupButtons() {
        applyButton.setOnClickListener {
            applyFilters()
        }
        
        resetButton.setOnClickListener {
            resetFilters()
        }
        
        continueToRegisterButton.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }
    
    private fun setupRecyclerView() {
        val sessionManager = com.simats.example.scholarshipfinder.utils.SessionManager(this)
        adapter = ApiScholarshipAdapter(mutableListOf(), sessionManager)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
    }
    
    private fun applyFilters() {
        progressBar.visibility = View.VISIBLE
        recyclerView.visibility = View.GONE
        
        val category = categoryAutoComplete.text.toString().trim()
        val incomeRange = incomeAutoComplete.text.toString().trim()
        val educationLevel = educationAutoComplete.text.toString().trim()
        
        // Note: Gender and State filters might need to be handled differently in backend
        // For now, using category, income, and education
        val call = ApiClient.apiService.filterScholarships(
            null, // parent_job_type
            if (incomeRange.isNotEmpty()) incomeRange else null,
            if (category.isNotEmpty()) category else null,
            if (educationLevel.isNotEmpty()) educationLevel else null
        )
        
        call.enqueue(object : Callback<ScholarshipResponse> {
            override fun onResponse(call: Call<ScholarshipResponse>, response: Response<ScholarshipResponse>) {
                progressBar.visibility = View.GONE
                
                if (response.isSuccessful && response.body()?.status == "success") {
                    val scholarships = response.body()?.data ?: emptyList()
                    if (scholarships.isEmpty()) {
                        Toast.makeText(this@SmartFilteringActivity, "No scholarships found matching your filters", Toast.LENGTH_SHORT).show()
                        recyclerView.visibility = View.GONE
                    } else {
                        adapter.updateList(scholarships)
                        recyclerView.visibility = View.VISIBLE
                        Toast.makeText(this@SmartFilteringActivity, "Found ${scholarships.size} scholarships", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(this@SmartFilteringActivity, "Error loading scholarships", Toast.LENGTH_SHORT).show()
                }
            }
            
            override fun onFailure(call: Call<ScholarshipResponse>, t: Throwable) {
                progressBar.visibility = View.GONE
                Toast.makeText(this@SmartFilteringActivity, "Connection error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
    
    private fun resetFilters() {
        categoryAutoComplete.setText("", false)
        incomeAutoComplete.setText("", false)
        genderAutoComplete.setText("", false)
        stateAutoComplete.setText("", false)
        educationAutoComplete.setText("", false)
        adapter.updateList(emptyList())
        recyclerView.visibility = View.GONE
    }
}

