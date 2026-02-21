package com.example.greenpay.ui.dashboard

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.greenpay.data.model.Transaction
import com.example.greenpay.databinding.ListItemCustomBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TransactionAdapter(private var transactions: List<Transaction>) :
    RecyclerView.Adapter<TransactionAdapter.ViewHolder>() {

    class ViewHolder(val binding: ListItemCustomBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ListItemCustomBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val transaction = transactions[position]
        
        val sdf = SimpleDateFormat("dd MMM, yyyy HH:mm", Locale.getDefault())
        val dateStr = sdf.format(Date(transaction.date))
        
        holder.binding.tvItemTitle.text = "${transaction.wasteType}: +${transaction.points} Points"
        holder.binding.tvItemSubtitle.text = "Date: $dateStr | Code: ${transaction.code}"
    }

    override fun getItemCount() = transactions.size

    fun updateList(newList: List<Transaction>) {
        transactions = newList
        notifyDataSetChanged()
    }
}