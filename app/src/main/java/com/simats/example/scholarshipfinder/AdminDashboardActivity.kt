package com.simats.example.scholarshipfinder

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.simats.example.scholarshipfinder.databinding.ActivityAdminDashboardBinding
import com.simats.example.scholarshipfinder.model.Scholarship

class AdminDashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminDashboardBinding
    private lateinit var scholarshipAdapter: AdminScholarshipAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupClickListeners()
    }

    private fun setupRecyclerView() {
        // Create dummy data
        val scholarships = listOf(
            Scholarship(id = "1", name = "Central Sector Scholarship Scheme", organization = "Ministry of Education", amount = "₹12,000 - ₹20,000 per year", deadline = "31/01/2025", eligibility = "Government, SC, ST", expired = "Expired 309 days ago", description = "This is a description for the Central Sector Scholarship Scheme."),
            Scholarship(id = "2", name = "Post Matric Scholarship for Students with Disabilities", organization = "Ministry of Social Justice", amount = "Up to ₹4,000 per month", deadline = "31/12/2024", eligibility = "Disability", expired = "Expires in 180 days", description = "This is a description for the Post Matric Scholarship.")
        )

        scholarshipAdapter = AdminScholarshipAdapter(scholarships)
        binding.scholarshipsRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@AdminDashboardActivity)
            adapter = scholarshipAdapter
        }
    }

    private fun setupClickListeners() {
        binding.addScholarshipButton.setOnClickListener {
            startActivity(Intent(this, AddScholarshipActivity::class.java))
        }

        binding.searchButton.setOnClickListener {
            startActivity(Intent(this, AdminSearchActivity::class.java))
        }

        binding.logoutButton.setOnClickListener {
            com.simats.example.scholarshipfinder.utils.SessionManager(this).clearSession()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }

        binding.cardTotalScholarships.setOnClickListener {
            val intent = Intent(this, AdminScholarshipListActivity::class.java)
            intent.putExtra("STATUS", "all")
            startActivity(intent)
        }

        binding.cardActiveScholarships.setOnClickListener {
            val intent = Intent(this, AdminScholarshipListActivity::class.java)
            intent.putExtra("STATUS", "active")
            startActivity(intent)
        }

        binding.cardExpiredScholarships.setOnClickListener {
            val intent = Intent(this, AdminScholarshipListActivity::class.java)
            intent.putExtra("STATUS", "expired")
            startActivity(intent)
        }
    }
}
