package com.simats.example.scholarshipfinder

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.simats.example.scholarshipfinder.databinding.ActivityEligibleScholarshipsBinding
import com.simats.example.scholarshipfinder.model.EligibilityResponse
import com.simats.example.scholarshipfinder.model.ScholarshipItem
import com.simats.example.scholarshipfinder.retrofit.ApiClient
import com.simats.example.scholarshipfinder.utils.SessionManager
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class EligibleScholarshipsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEligibleScholarshipsBinding
    private lateinit var adapter: ApiScholarshipAdapter
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEligibleScholarshipsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)

        setupToolbar()
        setupRecyclerView()
        setupClickListeners()
        setupBottomNavigation()
        fetchEligibleScholarships()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { onBackPressed() }
    }

    private fun setupRecyclerView() {
        adapter = ApiScholarshipAdapter(mutableListOf(), sessionManager)
        binding.scholarshipsRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.scholarshipsRecyclerView.adapter = adapter
    }

    private fun setupBottomNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navigation_home -> {
                    startActivity(Intent(this, HomeActivity::class.java))
                    true
                }
                R.id.navigation_search -> {
                    startActivity(Intent(this, SearchActivity::class.java))
                    true
                }
                R.id.navigation_saved -> {
                    startActivity(Intent(this, SavedScholarshipsActivity::class.java))
                    true
                }
                R.id.navigation_settings -> {
                    startActivity(Intent(this, SettingsActivity::class.java))
                    true
                }
                else -> false
            }
        }
    }

    private fun fetchEligibleScholarships() {
        val studentId = sessionManager.getStudentId()
        if (studentId == -1) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        binding.progressBar.visibility = View.VISIBLE
        binding.scholarshipsRecyclerView.visibility = View.GONE
        binding.emptyView.visibility = View.GONE

        val call = ApiClient.apiService.getEligibleScholarships(studentId)

        call.enqueue(object : Callback<EligibilityResponse> {
            override fun onResponse(
                call: Call<EligibilityResponse>,
                response: Response<EligibilityResponse>
            ) {
                binding.progressBar.visibility = View.GONE

                if (response.isSuccessful && response.body()?.status == "success") {
                    val scholarships = response.body()?.data ?: emptyList()
                    if (scholarships.isEmpty()) {
                        binding.emptyView.visibility = View.VISIBLE
                        binding.scholarshipsRecyclerView.visibility = View.GONE
                        binding.scholarshipsFoundText.text = "0 Scholarships Found"
                    } else {
                        adapter.updateList(scholarships)
                        binding.scholarshipsRecyclerView.visibility = View.VISIBLE
                        binding.scholarshipsFoundText.text = "${scholarships.size} Scholarships Found"
                    }
                } else {
                    binding.emptyView.visibility = View.VISIBLE
                    Toast.makeText(this@EligibleScholarshipsActivity, "Error loading scholarships", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<EligibilityResponse>, t: Throwable) {
                binding.progressBar.visibility = View.GONE
                binding.emptyView.visibility = View.VISIBLE
                Toast.makeText(this@EligibleScholarshipsActivity, "Connection error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun setupClickListeners() {
        binding.viewNotEligibleButton.setOnClickListener {
            startActivity(Intent(this, NotEligibleActivity::class.java))
        }
    }
}
