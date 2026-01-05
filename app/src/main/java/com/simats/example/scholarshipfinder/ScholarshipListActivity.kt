package com.simats.example.scholarshipfinder

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.simats.example.scholarshipfinder.model.ScholarshipItem
import com.simats.example.scholarshipfinder.model.ScholarshipResponse
import com.simats.example.scholarshipfinder.retrofit.ApiClient
import com.simats.example.scholarshipfinder.utils.SessionManager
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ScholarshipListActivity : AppCompatActivity() {
    
    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var adapter: ApiScholarshipAdapter
    private lateinit var sessionManager: SessionManager
    private var currentPage = 1
    private val pageSize = 20
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_scholarship_list)
        
        sessionManager = SessionManager(this)
        
        initializeViews()
        setupRecyclerView()
        fetchScholarships()
    }
    
    private fun initializeViews() {
        recyclerView = findViewById(R.id.scholarshipsRecyclerView)
        progressBar = findViewById(R.id.progressBar)
        
        findViewById<android.widget.ImageButton>(R.id.backButton).setOnClickListener {
            finish()
        }

        val bottomNav = findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottomNavigation)
        bottomNav.setOnItemSelectedListener { item ->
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
    
    private fun setupRecyclerView() {
        adapter = ApiScholarshipAdapter(mutableListOf(), sessionManager)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
    }
    
    private fun fetchScholarships() {
        progressBar.visibility = View.VISIBLE
        recyclerView.visibility = View.GONE
        
        val call = ApiClient.apiService.getAllScholarships(currentPage, pageSize)
        
        call.enqueue(object : Callback<ScholarshipResponse> {
            override fun onResponse(
                call: Call<ScholarshipResponse>,
                response: Response<ScholarshipResponse>
            ) {
                progressBar.visibility = View.GONE
                
                if (response.isSuccessful && response.body()?.status == "success") {
                    val scholarships = response.body()?.data ?: emptyList()
                    if (scholarships.isEmpty()) {
                        Toast.makeText(this@ScholarshipListActivity, "No scholarships available", Toast.LENGTH_SHORT).show()
                        recyclerView.visibility = View.GONE
                    } else {
                        adapter.updateList(scholarships)
                        recyclerView.visibility = View.VISIBLE
                    }
                } else {
                    Toast.makeText(this@ScholarshipListActivity, "Error loading scholarships", Toast.LENGTH_SHORT).show()
                }
            }
            
            override fun onFailure(call: Call<ScholarshipResponse>, t: Throwable) {
                progressBar.visibility = View.GONE
                Toast.makeText(this@ScholarshipListActivity, "Connection error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}


