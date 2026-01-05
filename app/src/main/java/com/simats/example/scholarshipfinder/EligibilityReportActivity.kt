package com.simats.example.scholarshipfinder

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.simats.example.scholarshipfinder.databinding.ActivityEligibilityReportBinding
import com.simats.example.scholarshipfinder.model.EligibilityResponse
import com.simats.example.scholarshipfinder.retrofit.ApiClient
import com.simats.example.scholarshipfinder.utils.SessionManager
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class EligibilityReportActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEligibilityReportBinding
    private lateinit var eligibleAdapter: ApiScholarshipAdapter
    private lateinit var notEligibleAdapter: NotEligibleScholarshipsAdapter
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEligibilityReportBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)

        setupToolbar()
        setupRecyclerViews()
        fetchEligibilityData()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Eligibility Report"
        binding.toolbar.setNavigationOnClickListener { 
            onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun setupRecyclerViews() {
        eligibleAdapter = ApiScholarshipAdapter(mutableListOf(), sessionManager)
        binding.eligibleScholarshipsRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.eligibleScholarshipsRecyclerView.adapter = eligibleAdapter

        notEligibleAdapter = NotEligibleScholarshipsAdapter(emptyList())
        binding.notEligibleScholarshipsRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.notEligibleScholarshipsRecyclerView.adapter = notEligibleAdapter
    }

    private fun fetchEligibilityData() {
        val studentId = sessionManager.getStudentId()
        if (studentId == -1) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // Fetch eligible scholarships
        fetchEligibleScholarships(studentId)
        
        // Fetch not eligible scholarships
        fetchNotEligibleScholarships(studentId)
    }

    private fun fetchEligibleScholarships(studentId: Int) {
        val call = ApiClient.apiService.getEligibleScholarships(studentId)
        call.enqueue(object : Callback<EligibilityResponse> {
            override fun onResponse(
                call: Call<EligibilityResponse>,
                response: Response<EligibilityResponse>
            ) {
                if (response.isSuccessful && response.body()?.status == "success") {
                    val scholarships = response.body()?.data ?: emptyList()
                    eligibleAdapter.updateList(scholarships)
                }
            }

            override fun onFailure(call: Call<EligibilityResponse>, t: Throwable) {
                // Handle error silently or show toast
            }
        })
    }

    private fun fetchNotEligibleScholarships(studentId: Int) {
        val call = ApiClient.apiService.getNotEligibleScholarships(studentId)
        call.enqueue(object : Callback<EligibilityResponse> {
            override fun onResponse(
                call: Call<EligibilityResponse>,
                response: Response<EligibilityResponse>
            ) {
                if (response.isSuccessful && response.body()?.status == "success") {
                    val scholarships = response.body()?.data ?: emptyList()
                    
                    // Convert ScholarshipItem to NotEligibleScholarship
                    val notEligibleList = scholarships.map { item ->
                        NotEligibleScholarship(
                            name = item.name,
                            provider = item.provider ?: "Unknown",
                            amount = item.amount ?: "N/A",
                            reasons = item.notEligibleReasons ?: listOf("Criteria mismatch")
                        )
                    }
                    
                    notEligibleAdapter = NotEligibleScholarshipsAdapter(notEligibleList)
                    binding.notEligibleScholarshipsRecyclerView.adapter = notEligibleAdapter
                }
            }

            override fun onFailure(call: Call<EligibilityResponse>, t: Throwable) {
                // Handle error silently or show toast
            }
        })
    }
}
