package com.simats.example.scholarshipfinder

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.simats.example.scholarshipfinder.databinding.ActivityAdminScholarshipListBinding
import com.simats.example.scholarshipfinder.model.AdminScholarshipListResponse
import com.simats.example.scholarshipfinder.model.Scholarship
import com.simats.example.scholarshipfinder.retrofit.ApiClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AdminScholarshipListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminScholarshipListBinding
    private lateinit var adapter: AdminScholarshipAdapter
    private var filterStatus: String = "all"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminScholarshipListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        filterStatus = intent.getStringExtra("STATUS") ?: "all"

        setupToolbar()
        setupRecyclerView()
        fetchScholarships()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = when (filterStatus) {
            "active" -> "Active Scholarships"
            "expired" -> "Expired Scholarships"
            else -> "All Scholarships"
        }
        binding.toolbar.setNavigationOnClickListener { onBackPressed() }
    }

    private fun setupRecyclerView() {
        adapter = AdminScholarshipAdapter(emptyList()) // Initialize with empty
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter
    }

    private fun fetchScholarships() {
        binding.progressBar.visibility = View.VISIBLE

        ApiClient.apiService.getAdminScholarships(filterStatus).enqueue(object : Callback<AdminScholarshipListResponse?> {
            override fun onResponse(call: Call<AdminScholarshipListResponse?>, response: Response<AdminScholarshipListResponse?>) {
                binding.progressBar.visibility = View.GONE
                if (response.isSuccessful) {
                    val responseBody = response.body()
                    if (responseBody != null && responseBody.status == "success") {
                        val scholarshipList: List<Scholarship> = responseBody.scholarships ?: emptyList()
                        if (scholarshipList.isEmpty()) {
                            binding.emptyView.visibility = View.VISIBLE
                            binding.recyclerView.visibility = View.GONE
                        } else {
                            binding.emptyView.visibility = View.GONE
                            binding.recyclerView.visibility = View.VISIBLE
                            adapter = AdminScholarshipAdapter(scholarshipList)
                            binding.recyclerView.adapter = adapter
                        }
                    } else {
                        Toast.makeText(this@AdminScholarshipListActivity, "Failed to load data: Invalid response", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(this@AdminScholarshipListActivity, "Failed to load data with error code: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<AdminScholarshipListResponse?>, t: Throwable) {
                binding.progressBar.visibility = View.GONE
                Toast.makeText(this@AdminScholarshipListActivity, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}
