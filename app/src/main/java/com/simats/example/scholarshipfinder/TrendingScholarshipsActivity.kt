package com.simats.example.scholarshipfinder

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.simats.example.scholarshipfinder.databinding.ActivityTrendingScholarshipsBinding
import com.simats.example.scholarshipfinder.utils.SessionManager

class TrendingScholarshipsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTrendingScholarshipsBinding
    private lateinit var trendingScholarshipAdapter: TrendingScholarshipAdapter
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTrendingScholarshipsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        sessionManager = SessionManager(this)

        setupRecyclerView()

        binding.backButton.setOnClickListener {
            finish()
        }
    }

    private fun setupRecyclerView() {
        val trendingScholarships = listOf(
            TrendingScholarship(1, "Central Sector Scholarship Scheme", "Ministry of Education", "Merit-based scholarship for students from government employee families", "12,000 - 20,000 per year", "31/01/2025", true, true),
            TrendingScholarship(2, "Post Matric Scholarship for SC Students", "Ministry of Social Justice", "Financial assistance for SC category students pursuing higher education", "15,000 - 35,000 per year", "15/02/2025", true, true),
            TrendingScholarship(3, "Prime Minister Research Fellowship", "Ministry of Human Resource Development", "For Ph.D. scholars in technical disciplines", "Up to 80,000 per month", "31/03/2025", false, true),
            TrendingScholarship(4, "INSPIRE Scholarship", "Department of Science and Technology", "For students pursuing bachelor's and master's in natural sciences", "80,000 per year", "31/12/2024", true, false)
        )

        trendingScholarshipAdapter = TrendingScholarshipAdapter(trendingScholarships)
        binding.trendingScholarshipsRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@TrendingScholarshipsActivity)
            adapter = trendingScholarshipAdapter
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_logout -> {
                sessionManager.clearSession()
                val intent = Intent(this, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
