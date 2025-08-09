package com.example.pdf

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.pdf.databinding.ItemRxBinding

class RxAdapter(
    private val medicines: MutableList<Medicine>,
    private val onItemClick: (Int) -> Unit
) : RecyclerView.Adapter<RxAdapter.RxViewHolder>() {

    inner class RxViewHolder(val binding: ItemRxBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(item: Medicine, position: Int) {
            binding.tvMedicineName.text = item.name
            binding.tvDose.text = item.dosage
            binding.tvDuration.text = item.duration
            binding.root.setOnClickListener {
                onItemClick(position)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RxViewHolder {
        val binding = ItemRxBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return RxViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RxViewHolder, position: Int) {
        holder.bind(medicines[position], position)
    }

    override fun getItemCount() = medicines.size
}