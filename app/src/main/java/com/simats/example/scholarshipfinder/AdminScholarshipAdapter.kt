package com.simats.example.scholarshipfinder

import android.app.AlertDialog
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.simats.example.scholarshipfinder.model.Scholarship
import com.simats.example.scholarshipfinder.retrofit.ApiClient
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AdminScholarshipAdapter(private val scholarships: List<Scholarship>) :
    RecyclerView.Adapter<AdminScholarshipAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val nameTextView: TextView = view.findViewById(R.id.scholarshipName)
        val descriptionTextView: TextView = view.findViewById(R.id.scholarshipDescription)
        val eligibilityTextView: TextView = view.findViewById(R.id.scholarshipEligibility)
        val amountTextView: TextView = view.findViewById(R.id.scholarshipAmount)
        val adminActionLayout: LinearLayout = view.findViewById(R.id.adminActionLayout)
        val editButton: Button = view.findViewById(R.id.editButton)
        val deleteButton: Button = view.findViewById(R.id.deleteButton)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.scholarship_list_item, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val scholarship = scholarships[position]
        holder.nameTextView.text = scholarship.name
        holder.descriptionTextView.text = scholarship.description
        holder.eligibilityTextView.text = scholarship.eligibility
        holder.amountTextView.text = scholarship.amount

        // Show Admin Actions
        holder.adminActionLayout.visibility = View.VISIBLE

        holder.itemView.setOnClickListener {
             val context = holder.itemView.context
             val intent = Intent(context, ScholarshipDetailsActivity::class.java).apply {
                putExtra("SCHOLARSHIP_TITLE", scholarship.name)
                putExtra("SCHOLARSHIP_AMOUNT", scholarship.amount)
                putExtra("SCHOLARSHIP_PROVIDER", scholarship.organization)
                putExtra("SCHOLARSHIP_DEADLINE", scholarship.deadline)
                putExtra("SCHOLARSHIP_DESCRIPTION", scholarship.description)
                putExtra("SCHOLARSHIP_ID", scholarship.id)
            }
            context.startActivity(intent)
        }

        holder.editButton.setOnClickListener {
            val context = holder.itemView.context
            val intent = Intent(context, EditScholarshipActivity::class.java).apply {
                putExtra("SCHOLARSHIP_ID", scholarship.id)
                putExtra("SCHOLARSHIP_NAME", scholarship.name)
                putExtra("SCHOLARSHIP_PROVIDER", scholarship.organization)
                putExtra("SCHOLARSHIP_AMOUNT", scholarship.amount)
                putExtra("SCHOLARSHIP_DEADLINE", scholarship.deadline)
                putExtra("SCHOLARSHIP_DESCRIPTION", scholarship.description)
                // Add more fields if needed
            }
            context.startActivity(intent)
        }

        holder.deleteButton.setOnClickListener {
            showDeleteConfirmation(holder.itemView.context, scholarship.id)
        }
    }

    private fun showDeleteConfirmation(context: android.content.Context, scholarshipId: String) {
        AlertDialog.Builder(context)
            .setTitle("Delete Scholarship")
            .setMessage("Are you sure you want to delete this scholarship?")
            .setPositiveButton("Yes") { _, _ ->
                deleteScholarship(context, scholarshipId)
            }
            .setNegativeButton("No", null)
            .show()
    }

    private fun deleteScholarship(context: android.content.Context, scholarshipId: String) {
        // Implement API call for delete
        // Note: You need to add deleteScholarship to ApiService
         ApiClient.apiService.deleteScholarship(scholarshipId).enqueue(object : Callback<ResponseBody> {
             override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {
                 if (response.isSuccessful) {
                     Toast.makeText(context, "Deleted successfully. Please refresh.", Toast.LENGTH_SHORT).show()
                     // In a real app, remove item from list and notify adapter
                 } else {
                     Toast.makeText(context, "Failed to delete", Toast.LENGTH_SHORT).show()
                 }
             }

             override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
                 Toast.makeText(context, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
             }
         })
    }

    override fun getItemCount() = scholarships.size
}
