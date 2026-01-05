package com.simats.example.scholarshipfinder

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import com.simats.example.scholarshipfinder.databinding.ActivityDeadlineCalendarBinding
import com.simats.example.scholarshipfinder.utils.SessionManager
import java.util.Calendar

class DeadlineCalendarActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDeadlineCalendarBinding
    private val calendar: Calendar = Calendar.getInstance()
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDeadlineCalendarBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        sessionManager = SessionManager(this)

        updateMonthYearText()

        binding.backButton.setOnClickListener {
            finish()
        }

        binding.previousMonthButton.setOnClickListener {
            calendar.add(Calendar.MONTH, -1)
            updateMonthYearText()
        }

        binding.nextMonthButton.setOnClickListener {
            calendar.add(Calendar.MONTH, 1)
            updateMonthYearText()
        }

        binding.setRemindersButton.setOnClickListener {
            startActivity(Intent(this, ReminderSettingsActivity::class.java))
        }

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

    private fun updateMonthYearText() {
        val month = calendar.getDisplayName(Calendar.MONTH, Calendar.LONG, resources.configuration.locales[0])
        val year = calendar.get(Calendar.YEAR)
        binding.monthYearText.text = "$month\n$year"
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
