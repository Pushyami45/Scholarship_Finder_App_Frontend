package com.simats.example.scholarshipfinder

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.simats.example.scholarshipfinder.databinding.ActivitySmartFilterBinding
import com.simats.example.scholarshipfinder.model.ScholarshipResponse
import com.simats.example.scholarshipfinder.retrofit.ApiClient
import com.simats.example.scholarshipfinder.utils.SessionManager
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class SmartFilterActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySmartFilterBinding
    private lateinit var sessionManager: SessionManager
    
    private var selectedCategory: String? = null
    private var selectedIncome: String? = null
    private var selectedEducation: String? = null
    private var selectedJobType: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySmartFilterBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        sessionManager = SessionManager(this)

        binding.backButton.setOnClickListener {
            finish()
        }

        binding.resetButton.setOnClickListener {
            resetFilters()
        }

        binding.applyFiltersButton.setOnClickListener {
            applyFilters()
        }

        binding.menuButton.setOnClickListener {
            openOptionsMenu()
        }
        
        setupChipListeners()
    }
    
    private fun setupChipListeners() {
        // Set up chip click listeners if chip groups exist in layout
        try {
            // Category chips
            val categoryChipGroup = binding.root.findViewById<ChipGroup>(
                resources.getIdentifier("categoryChipGroup", "id", packageName)
            )
            categoryChipGroup?.setOnCheckedStateChangeListener { group, checkedIds ->
                if (checkedIds.isNotEmpty()) {
                    val chip = group.findViewById<Chip>(checkedIds[0])
                    selectedCategory = chip?.text?.toString()
                }
            }
            
            // Income chips
            val incomeChipGroup = binding.root.findViewById<ChipGroup>(
                resources.getIdentifier("incomeChipGroup", "id", packageName)
            )
            incomeChipGroup?.setOnCheckedStateChangeListener { group, checkedIds ->
                if (checkedIds.isNotEmpty()) {
                    val chip = group.findViewById<Chip>(checkedIds[0])
                    selectedIncome = when (chip?.text?.toString()) {
                        "Below 2.5L" -> "Below 2.5 LPA"
                        "2.5L - 5L" -> "2.5-5 LPA"
                        "5L - 8L" -> "5-8 LPA"
                        "Above 8L" -> "Above 8 LPA"
                        else -> chip?.text?.toString()
                    }
                }
            }
        } catch (e: Exception) {
            // Chip groups might not exist in layout
        }
    }
    
    private fun resetFilters() {
        selectedCategory = null
        selectedIncome = null
        selectedEducation = null
        selectedJobType = null
        
        // Clear all chip selections
        try {
            val categoryChipGroup = binding.root.findViewById<ChipGroup>(
                resources.getIdentifier("categoryChipGroup", "id", packageName)
            )
            categoryChipGroup?.clearCheck()
            
            val incomeChipGroup = binding.root.findViewById<ChipGroup>(
                resources.getIdentifier("incomeChipGroup", "id", packageName)
            )
            incomeChipGroup?.clearCheck()
        } catch (e: Exception) {
            // Ignore
        }
        
        Toast.makeText(this, "Filters reset", Toast.LENGTH_SHORT).show()
    }
    
    private fun applyFilters() {
        // Show loading
        binding.applyFiltersButton.isEnabled = false
        binding.applyFiltersButton.text = "Applying..."
        
        ApiClient.apiService.filterScholarships(
            selectedJobType,
            selectedIncome,
            selectedCategory,
            selectedEducation
        ).enqueue(object : Callback<ScholarshipResponse> {
            override fun onResponse(call: Call<ScholarshipResponse>, response: Response<ScholarshipResponse>) {
                binding.applyFiltersButton.isEnabled = true
                binding.applyFiltersButton.text = "Apply Filters"
                
                if (response.isSuccessful && response.body()?.status == "success") {
                    val count = response.body()?.count ?: 0
                    Toast.makeText(this@SmartFilterActivity, "$count scholarships found", Toast.LENGTH_SHORT).show()
                    
                    // Return to login with results
                    val intent = Intent(this@SmartFilterActivity, LoginActivity::class.java)
                    startActivity(intent)
                    finish()
                } else {
                    Toast.makeText(this@SmartFilterActivity, 
                        response.body()?.message ?: "Filter failed", 
                        Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<ScholarshipResponse>, t: Throwable) {
                binding.applyFiltersButton.isEnabled = true
                binding.applyFiltersButton.text = "Apply Filters"
                Toast.makeText(this@SmartFilterActivity, "Connection error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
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
