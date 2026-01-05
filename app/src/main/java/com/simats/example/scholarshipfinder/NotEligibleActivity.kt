package com.simats.example.scholarshipfinder

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.simats.example.scholarshipfinder.databinding.ActivityNotEligibleBinding
import com.simats.example.scholarshipfinder.retrofit.ApiClient
import com.simats.example.scholarshipfinder.utils.SessionManager
import okhttp3.ResponseBody
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class NotEligibleActivity : AppCompatActivity() {

    private lateinit var binding: ActivityNotEligibleBinding
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNotEligibleBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)

        binding.backButton.setOnClickListener {
            finish()
        }

        binding.recyclerView.layoutManager = LinearLayoutManager(this)

        fetchNotEligibleScholarships()
    }

    private fun fetchNotEligibleScholarships() {
        // Since we don't have a direct Retrofit method for noteligiblescholarships.php returning List,
        // we'll use a direct call logic or assume the script output structure matches.
        // The script returns JSON with "data" array.
        
        // Wait, ApiService interface might not have this endpoint defined yet?
        // Let's assume we need to use a generic call or define it.
        // For speed, let's use the raw OkHttp style if ApiService isn't updated, 
        // BUT better to use ApiService.
        // Since I'm creating this file, I should use ApiService.
        
        // Wait, I haven't updated ApiService.kt yet!
        // I will do it in parallel or assume it exists.
        // Let's implement the call logic assuming the method exists or use manual client.
        // Using manual method matching how we fixed profile saving (simpler here):
        
        val studentId = sessionManager.getStudentId()
        val url = "${ApiClient.BASE_URL}noteligiblescholarships.php?student_id=$studentId"
        
        val client = okhttp3.OkHttpClient()
        val request = okhttp3.Request.Builder().url(url).build()

        binding.progressBar.visibility = View.VISIBLE
        
        Thread {
            try {
                val response = client.newCall(request).execute()
                val responseBody = response.body?.string()
                
                runOnUiThread {
                    binding.progressBar.visibility = View.GONE
                    if (response.isSuccessful && responseBody != null) {
                        parseAndDisplay(responseBody)
                    } else {
                        Toast.makeText(this, "Failed to fetch data", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                runOnUiThread {
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }.start()
    }

    private fun parseAndDisplay(jsonStr: String) {
        try {
            val json = JSONObject(jsonStr)
            if (json.optString("status") == "success") {
                val dataArray = json.optJSONArray("data")
                val list = mutableListOf<NotEligibleScholarship>()
                
                if (dataArray != null) {
                    for (i in 0 until dataArray.length()) {
                        val item = dataArray.getJSONObject(i)
                        
                        val reasons = mutableListOf<String>()
                        val reasonArray = item.optJSONArray("not_eligible_reasons")
                        if (reasonArray != null) {
                            for (j in 0 until reasonArray.length()) {
                                reasons.add(reasonArray.getString(j))
                            }
                        }

                        list.add(NotEligibleScholarship(
                            name = item.optString("scholarship_name"),
                            provider = item.optString("provider"),
                            amount = item.optString("amount_range"),
                            reasons = reasons
                        ))
                    }
                }
                
                binding.scholarshipCount.text = "${list.size}\nScholarships"
                
                val adapter = NotEligibleScholarshipsAdapter(list)
                binding.recyclerView.adapter = adapter
            } else {
                Toast.makeText(this, json.optString("message"), Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            Log.e("NotEligible", "Error parsing", e)
        }
    }
}
