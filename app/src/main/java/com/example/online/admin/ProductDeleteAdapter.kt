package com.example.online.admin

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.onlineshop.databinding.ItemProductDeleteBinding
import com.example.online.model.Product

class ProductDeleteAdapter(
    private val products: List<Pair<String, Product>>,
    private val listener: OnProductClickListener
) : RecyclerView.Adapter<ProductDeleteAdapter.ViewHolder>() {

    interface OnProductClickListener {
        fun onProductClick(productId: String, product: Product)
    }

    class ViewHolder(val binding: ItemProductDeleteBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemProductDeleteBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun getItemCount() = products.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val (id, product) = products[position]
        holder.binding.txtName.text = product.name
        holder.binding.txtPrice.text = "${product.price} $"
        holder.binding.tvRating.rating =  product.rating


        Glide.with(holder.itemView.context)
            .load(product.imageUrl)
            .into(holder.binding.imgProduct)

        holder.itemView.setOnClickListener {
            listener.onProductClick(id, product)
        }
    }
}
