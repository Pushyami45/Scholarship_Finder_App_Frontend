package com.simats.example.scholarshipfinder

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.simats.example.scholarshipfinder.databinding.ActivitySavedScholarshipsBinding
import com.simats.example.scholarshipfinder.model.ScholarshipItem
import com.simats.example.scholarshipfinder.model.ScholarshipResponse
import com.simats.example.scholarshipfinder.retrofit.ApiClient
import com.simats.example.scholarshipfinder.utils.SessionManager
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class SavedScholarshipsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySavedScholarshipsBinding
    private lateinit var adapter: ApiScholarshipAdapter
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySavedScholarshipsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)

        setupToolbar()
        setupRecyclerView()
        setupBottomNavigation()
    }

    override fun onResume() {
        super.onResume()
        fetchSavedScholarships()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { onBackPressed() }
    }

    private fun setupRecyclerView() {
        adapter = ApiScholarshipAdapter(mutableListOf(), sessionManager) { scholarship, isSaved ->
            // When a scholarship is unsaved, remove it from the list
            if (!isSaved) {
                fetchSavedScholarships()
            }
        }
        binding.savedScholarshipsRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.savedScholarshipsRecyclerView.adapter = adapter
    }

    private fun setupBottomNavigation() {
        binding.bottomNavigation.selectedItemId = R.id.navigation_saved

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

    private fun fetchSavedScholarships() {
        val studentId = sessionManager.getStudentId()
        if (studentId == -1) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        binding.progressBar.visibility = View.VISIBLE
        binding.savedScholarshipsRecyclerView.visibility = View.GONE
        binding.emptyStateLayout.visibility = View.GONE

        val call = ApiClient.apiService.getSavedScholarships(studentId)

        call.enqueue(object : Callback<ScholarshipResponse> {
            override fun onResponse(
                call: Call<ScholarshipResponse>,
                response: Response<ScholarshipResponse>
            ) {
                binding.progressBar.visibility = View.GONE

                if (response.isSuccessful && response.body()?.status == "success") {
                    val scholarships = response.body()?.data ?: emptyList()
                    if (scholarships.isEmpty()) {
                        binding.emptyStateLayout.visibility = View.VISIBLE
                        binding.savedScholarshipsRecyclerView.visibility = View.GONE
                    } else {
                        binding.emptyStateLayout.visibility = View.GONE
                        binding.savedScholarshipsRecyclerView.visibility = View.VISIBLE
                        // Mark all as saved since they come from saved list
                        val savedList = scholarships.map { it.copy(isSaved = true) }
                        adapter.updateList(savedList)
                    }
                } else {
                    binding.emptyStateLayout.visibility = View.VISIBLE
                }
            }

            override fun onFailure(call: Call<ScholarshipResponse>, t: Throwable) {
                binding.progressBar.visibility = View.GONE
                binding.emptyStateLayout.visibility = View.VISIBLE
                Toast.makeText(this@SavedScholarshipsActivity, "Connection error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}
