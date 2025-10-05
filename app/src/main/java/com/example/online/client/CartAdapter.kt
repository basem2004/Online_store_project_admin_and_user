package com.example.online.client

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.online.model.CartItem
import com.example.onlineshop.databinding.ItemCartBinding

class CartAdapter(
    private val cartItems: MutableList<CartItem>,
    private val onQuantityChanged: () -> Unit
) : RecyclerView.Adapter<CartAdapter.CartViewHolder>() {

    inner class CartViewHolder(val binding: ItemCartBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val binding = ItemCartBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CartViewHolder(binding)
    }

    override fun getItemCount(): Int = cartItems.size

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        val item = cartItems[position]
        with(holder.binding) {
            tvName.text = item.name
            tvPrice.text = "${item.price} $"
            tvQuantity.text = item.quantity.toString()

            // تحميل صورة المنتج (إذا متوفرة)
            if (item.imageUrl.isNotEmpty()) {
                Glide.with(ivProduct.context)
                    .load(item.imageUrl)
                    .into(ivProduct)
            } else {
                ivProduct.setImageResource(com.example.onlineshop.R.drawable.products)
            }

            btnIncrease.setOnClickListener {
                item.quantity++
                notifyItemChanged(position)
                onQuantityChanged()
            }

            btnDecrease.setOnClickListener {
                if (item.quantity > 1) {
                    item.quantity--
                    notifyItemChanged(position)
                } else {
                    cartItems.removeAt(position)
                    notifyItemRemoved(position)
                }
                onQuantityChanged()
            }
        }
    }
}
