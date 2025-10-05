package com.example.online.admin

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.onlineshop.databinding.ItemProductUpdataBinding
import com.example.online.model.Product

class ProductUpdateAdapter(
    private val products: List<Pair<String, Product>>,
    private val onItemClick: (String, Product) -> Unit
) : RecyclerView.Adapter<ProductUpdateAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemProductUpdataBinding) :
        RecyclerView.ViewHolder(binding.root) {

        init {
            binding.root.setOnClickListener {
                val pos = adapterPosition
                if (pos != RecyclerView.NO_POSITION) {
                    val (id, product) = products[pos]
                    onItemClick(id, product)
                }
            }
        }

        fun bind(product: Product) {
            binding.tvName.text = product.name
            binding.tvPrice.text = "${product.price} $"
            binding.tvRating.rating = product.rating.toFloat()

            if (product.imageUrl.isNotEmpty()) {
                Glide.with(binding.ivProduct.context)
                    .load(product.imageUrl)
                    .into(binding.ivProduct)
            } else {
                // الصورة الافتراضية من drawable
                binding.ivProduct.setImageResource(com.example.onlineshop.R.drawable.products)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemProductUpdataBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int = products.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val (_, product) = products[position]
        holder.bind(product)
    }
}
