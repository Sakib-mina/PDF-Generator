package com.example.pdf

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.pdf.databinding.ItemComplaintBinding

class ChiefComplaintAdapter(
    private val complaints: MutableList<String>,
    private val onItemClick: (Int) -> Unit
) : RecyclerView.Adapter<ChiefComplaintAdapter.ComplaintViewHolder>() {

    inner class ComplaintViewHolder(val binding: ItemComplaintBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(item: String, position: Int) {
            binding.tvComplaint.text = item
            binding.root.setOnClickListener {
                onItemClick(position)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ComplaintViewHolder {
        val binding = ItemComplaintBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ComplaintViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ComplaintViewHolder, position: Int) {
        holder.bind(complaints[position], position)
    }

    override fun getItemCount() = complaints.size
}
