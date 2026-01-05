package com.simats.example.scholarshipfinder

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import com.simats.example.scholarshipfinder.databinding.ActivityHomeBinding
import com.simats.example.scholarshipfinder.utils.SessionManager

class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)

        setupClickListeners()
        setupBottomNavigation()
    }

    private fun setupBottomNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navigation_home -> {
                    // Already on Home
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
        // Ensure Home is selected by default
        binding.bottomNavigation.selectedItemId = R.id.navigation_home
    }

    private fun setupClickListeners() {
        binding.searchActionCard.setOnClickListener {
            startActivity(Intent(this, SearchActivity::class.java))
        }

        binding.savedActionCard.setOnClickListener {
            startActivity(Intent(this, SavedScholarshipsActivity::class.java))
        }

        binding.deadlinesActionCard.setOnClickListener {
            startActivity(Intent(this, DeadlineCalendarActivity::class.java))
        }

        binding.reportActionCard.setOnClickListener {
            startActivity(Intent(this, EligibilityReportActivity::class.java))
        }

        binding.allScholarshipsCard.setOnClickListener {
            startActivity(Intent(this, SearchActivity::class.java))
        }

        binding.trendingScholarshipsCard.setOnClickListener {
            startActivity(Intent(this, TrendingScholarshipsActivity::class.java))
        }

        binding.eligibleSummaryCard.setOnClickListener {
            startActivity(Intent(this, EligibleScholarshipsActivity::class.java))
        }

        binding.savedSummaryCard.setOnClickListener {
            startActivity(Intent(this, SavedScholarshipsActivity::class.java))
        }

        binding.eligibleScholarshipsIcon.setOnClickListener {
            startActivity(Intent(this, EligibleScholarshipsActivity::class.java))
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
