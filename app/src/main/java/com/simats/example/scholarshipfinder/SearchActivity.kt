package com.simats.example.scholarshipfinder

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.simats.example.scholarshipfinder.databinding.ActivitySearchBinding
import com.simats.example.scholarshipfinder.model.ScholarshipItem
import com.simats.example.scholarshipfinder.model.ScholarshipResponse
import com.simats.example.scholarshipfinder.retrofit.ApiClient
import com.simats.example.scholarshipfinder.utils.SessionManager
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class SearchActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySearchBinding
    private lateinit var adapter: ApiScholarshipAdapter
    private lateinit var sessionManager: SessionManager
    private var searchJob: android.os.Handler? = null
    private var searchRunnable: Runnable? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySearchBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)
        searchJob = android.os.Handler(mainLooper)

        setupRecyclerView()
        setupSearch()
        setupBottomNavigation()
        setupClickListeners()

        // Load all scholarships initially
        fetchAllScholarships()
    }

    private fun setupRecyclerView() {
        adapter = ApiScholarshipAdapter(mutableListOf(), sessionManager)
        binding.scholarshipsRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@SearchActivity)
            adapter = this@SearchActivity.adapter
        }
    }

    private fun setupClickListeners() {
        binding.backButton.setOnClickListener {
            finish()
        }

        binding.filterButton.setOnClickListener {
            startActivity(Intent(this, SmartFilterActivity::class.java))
        }

        binding.menuButton.setOnClickListener {
            // Could open menu if needed
        }
    }

    private fun setupSearch() {
        binding.searchEditText.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                // Debounce search
                searchRunnable?.let { searchJob?.removeCallbacks(it) }
                searchRunnable = Runnable {
                    val query = s?.toString()?.trim() ?: ""
                    if (query.length >= 2) {
                        searchScholarships(query)
                    } else if (query.isEmpty()) {
                        fetchAllScholarships()
                    }
                }
                searchJob?.postDelayed(searchRunnable!!, 500)
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    private fun fetchAllScholarships() {
        showLoading(true)

        val call = ApiClient.apiService.getAllScholarships(1, 50)

        call.enqueue(object : Callback<ScholarshipResponse> {
            override fun onResponse(
                call: Call<ScholarshipResponse>,
                response: Response<ScholarshipResponse>
            ) {
                showLoading(false)

                if (response.isSuccessful && response.body()?.status == "success") {
                    val scholarships = response.body()?.data ?: emptyList()
                    updateList(scholarships)
                } else {
                    Toast.makeText(this@SearchActivity, "Error loading scholarships", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<ScholarshipResponse>, t: Throwable) {
                showLoading(false)
                Toast.makeText(this@SearchActivity, "Connection error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun searchScholarships(query: String) {
        showLoading(true)

        val call = ApiClient.apiService.searchScholarships(query)

        call.enqueue(object : Callback<ScholarshipResponse> {
            override fun onResponse(
                call: Call<ScholarshipResponse>,
                response: Response<ScholarshipResponse>
            ) {
                showLoading(false)

                if (response.isSuccessful && response.body()?.status == "success") {
                    val scholarships = response.body()?.data ?: emptyList()
                    updateList(scholarships)
                } else {
                    Toast.makeText(this@SearchActivity, "No results found", Toast.LENGTH_SHORT).show()
                    adapter.updateList(emptyList())
                }
            }

            override fun onFailure(call: Call<ScholarshipResponse>, t: Throwable) {
                showLoading(false)
                Toast.makeText(this@SearchActivity, "Search failed: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun updateList(scholarships: List<ScholarshipItem>) {
        if (scholarships.isEmpty()) {
            binding.scholarshipsRecyclerView.visibility = View.GONE
            // Show empty state if you have one
        } else {
            binding.scholarshipsRecyclerView.visibility = View.VISIBLE
            adapter.updateList(scholarships)
        }
    }

    private fun showLoading(show: Boolean) {
        // If you have a progressbar in activity_search.xml
        // binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
    }

    private fun setupBottomNavigation() {
        binding.bottomNavigation.selectedItemId = R.id.navigation_search

        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navigation_home -> {
                    startActivity(Intent(this, HomeActivity::class.java))
                    true
                }
                R.id.navigation_search -> {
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
}
