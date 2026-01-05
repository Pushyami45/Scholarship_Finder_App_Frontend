package com.simats.example.scholarshipfinder

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.simats.example.scholarshipfinder.utils.SessionManager

class SplashActivity : AppCompatActivity() {
    
    private lateinit var sessionManager: SessionManager
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        sessionManager = SessionManager(this)
        
        // If user is already logged in, skip to appropriate screen
        if (sessionManager.isLoggedIn()) {
            if (sessionManager.isProfileCompleted()) {
                // Go to Home if profile is complete
                val intent = Intent(this, HomeActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
            } else {
                // Go to profile setup if profile is incomplete
                val intent = Intent(this, BasicProfileActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
            }
            finish()
            return
        }
        
        setContentView(R.layout.activity_splash)

        // Option 1: Get Started - Onboarding flow
        val getStartedButton = findViewById<MaterialButton>(R.id.getStartedButton)
        getStartedButton.setOnClickListener {
            startActivity(Intent(this, EnterDetailsActivity::class.java))
        }

        // Option 2: Login - Existing student login  
        val loginButton = findViewById<MaterialButton>(R.id.loginButton)
        loginButton.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            intent.putExtra("USER_TYPE", "Student")
            startActivity(intent)
        }

        // Option 3: Admin Login - Admin access
        val adminLoginButton = findViewById<TextView>(R.id.adminLoginButton)
        adminLoginButton.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            intent.putExtra("USER_TYPE", "Admin")
            startActivity(intent)
        }
    }
}
