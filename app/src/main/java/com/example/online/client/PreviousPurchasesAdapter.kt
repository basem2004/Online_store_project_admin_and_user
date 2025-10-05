package com.example.online.client

import Invoice
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.onlineshop.databinding.ItemPurchaseBinding

class PreviousPurchasesAdapter(
    private val purchases: List<Invoice>
) : RecyclerView.Adapter<PreviousPurchasesAdapter.PurchaseViewHolder>() {

    inner class PurchaseViewHolder(val binding: ItemPurchaseBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PurchaseViewHolder {
        val binding = ItemPurchaseBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return PurchaseViewHolder(binding)
    }

    override fun getItemCount(): Int = purchases.size

    override fun onBindViewHolder(holder: PurchaseViewHolder, position: Int) {
        val purchase = purchases[position]
        holder.binding.txtName.text = purchase.productName
        holder.binding.txtPrice.text = "${purchase.totalPrice} $"
        holder.binding.txtDate.text = purchase.date
    }
}
