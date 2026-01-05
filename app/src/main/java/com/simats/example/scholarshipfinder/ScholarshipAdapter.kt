package com.simats.example.scholarshipfinder

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Filter
import android.widget.Filterable
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.simats.example.scholarshipfinder.model.GenericResponse
import com.simats.example.scholarshipfinder.model.ScholarshipItem
import com.simats.example.scholarshipfinder.retrofit.ApiClient
import com.simats.example.scholarshipfinder.utils.SessionManager
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ScholarshipAdapter(private var scholarships: List<Scholarship>) : RecyclerView.Adapter<ScholarshipAdapter.ViewHolder>(), Filterable {

    private var scholarshipsFiltered: List<Scholarship> = scholarships

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.scholarshipName)
        val description: TextView = view.findViewById(R.id.scholarshipDescription)
        val eligibility: TextView = view.findViewById(R.id.scholarshipEligibility)
        val amount: TextView = view.findViewById(R.id.scholarshipAmount)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.scholarship_list_item, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val scholarship = scholarshipsFiltered[position]
        holder.name.text = scholarship.name
        holder.description.text = scholarship.description
        holder.eligibility.text = scholarship.eligibility
        holder.amount.text = scholarship.amount

        holder.itemView.setOnClickListener {
            val context = holder.itemView.context
            val intent = android.content.Intent(context, ScholarshipDetailsActivity::class.java).apply {
                putExtra("title", scholarship.name)
                putExtra("amount", scholarship.amount)
                putExtra("provider", scholarship.provider)
                putExtra("deadline", scholarship.deadline)
                putExtra("description", scholarship.description)
            }
            context.startActivity(intent)
        }
    }

    override fun getItemCount() = scholarshipsFiltered.size
    
    fun updateList(newList: List<Scholarship>) {
        scholarships = newList
        scholarshipsFiltered = newList
        notifyDataSetChanged()
    }

    override fun getFilter(): Filter {
        return object : Filter() {
            override fun performFiltering(constraint: CharSequence?): FilterResults {
                val charString = constraint?.toString() ?: ""
                scholarshipsFiltered = if (charString.isEmpty()) {
                    scholarships
                } else {
                    val filteredList = mutableListOf<Scholarship>()
                    scholarships
                        .filter { it.name.contains(charString, true) || it.description.contains(charString, true) }
                        .forEach { filteredList.add(it) }
                    filteredList
                }
                return FilterResults().apply { values = scholarshipsFiltered }
            }

            override fun publishResults(constraint: CharSequence?, results: FilterResults?) {
                scholarshipsFiltered = if (results?.values == null) {
                    ArrayList()
                } else {
                    results.values as List<Scholarship>
                }
                notifyDataSetChanged()
            }
        }
    }
}

// Enhanced adapter for API-based scholarships with save functionality
class ApiScholarshipAdapter(
    private var scholarships: MutableList<ScholarshipItem>,
    private val sessionManager: SessionManager,
    private val onSaveToggle: ((ScholarshipItem, Boolean) -> Unit)? = null
) : RecyclerView.Adapter<ApiScholarshipAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.scholarshipName)
        val provider: TextView = view.findViewById(R.id.scholarshipProvider)
        val amount: TextView = view.findViewById(R.id.scholarshipAmount)
        val deadline: TextView = view.findViewById(R.id.scholarshipDeadline)
        val description: TextView? = view.findViewById(R.id.scholarshipDescription)
        val eligibleChip: com.google.android.material.chip.Chip? = view.findViewById(R.id.eligibleChip)
        val saveButton: ImageButton? = view.findViewById(R.id.saveButton)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_api_scholarship, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val scholarship = scholarships[position]
        holder.name.text = scholarship.name
        holder.provider.text = scholarship.provider ?: "Unknown Provider"
        holder.amount.text = scholarship.amount ?: "Amount varies"
        
        // Format deadline
        val deadlineText = scholarship.deadline ?: "N/A"
        holder.deadline.text = deadlineText
        
        // Set description
        holder.description?.text = scholarship.description ?: ""
        
        // Show eligible chip if this is in eligible list
        holder.eligibleChip?.visibility = View.VISIBLE
        
        // Update save button state
        holder.saveButton?.let { btn ->
            updateSaveButtonState(btn, scholarship.isSaved == true)
            
            btn.setOnClickListener {
                val isSaved = scholarship.isSaved == true
                toggleSaveScholarship(holder.itemView, scholarship, position, !isSaved)
            }
        }
        
        holder.itemView.setOnClickListener {
            val context = holder.itemView.context
            val intent = android.content.Intent(context, ScholarshipDetailsActivity::class.java).apply {
                putExtra("title", scholarship.name)
                putExtra("amount", scholarship.amount)
                putExtra("provider", scholarship.provider)
                putExtra("deadline", scholarship.deadline)
                putExtra("description", scholarship.description)
                putExtra("id", scholarship.scholarshipId)
                putExtra("apply_url", scholarship.applyUrl)
            }
            context.startActivity(intent)
        }
    }
    
    private fun updateSaveButtonState(button: ImageButton, isSaved: Boolean) {
        if (isSaved) {
            button.setImageResource(android.R.drawable.btn_star_big_on)
        } else {
            button.setImageResource(android.R.drawable.btn_star_big_off)
        }
    }
    
    private fun toggleSaveScholarship(view: View, scholarship: ScholarshipItem, position: Int, save: Boolean) {
        val studentId = sessionManager.getStudentId()
        if (studentId == -1) {
            Toast.makeText(view.context, "Please login first", Toast.LENGTH_SHORT).show()
            return
        }
        
        val call = if (save) {
            ApiClient.apiService.saveScholarship(studentId, scholarship.scholarshipId)
        } else {
            ApiClient.apiService.unsaveScholarship(studentId, scholarship.scholarshipId)
        }
        
        call.enqueue(object : Callback<com.simats.example.scholarshipfinder.model.GenericResponse> {
            override fun onResponse(call: Call<com.simats.example.scholarshipfinder.model.GenericResponse>, response: Response<com.simats.example.scholarshipfinder.model.GenericResponse>) {
                if (response.isSuccessful && response.body()?.status == "success") {
                    scholarship.isSaved = save
                    notifyItemChanged(position)
                    onSaveToggle?.invoke(scholarship, save)
                    Toast.makeText(view.context, 
                        if (save) "Scholarship saved!" else "Scholarship removed", 
                        Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(view.context, response.body()?.message ?: "Failed", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<com.simats.example.scholarshipfinder.model.GenericResponse>, t: Throwable) {
                Toast.makeText(view.context, "Connection error", Toast.LENGTH_SHORT).show()
            }
        })
    }

    override fun getItemCount() = scholarships.size
    
    fun updateList(newList: List<ScholarshipItem>) {
        scholarships.clear()
        scholarships.addAll(newList)
        notifyDataSetChanged()
    }
    
    fun removeItem(position: Int) {
        if (position >= 0 && position < scholarships.size) {
            scholarships.removeAt(position)
            notifyItemRemoved(position)
        }
    }
}
