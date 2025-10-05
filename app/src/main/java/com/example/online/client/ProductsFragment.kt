package com.example.online.client

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.online.model.CartItem
import com.example.onlineshop.databinding.FragmentProductsBinding
import com.example.online.model.Product
import com.google.firebase.firestore.FirebaseFirestore
import com.google.android.material.snackbar.Snackbar

class ProductsFragment : Fragment() {

    private var _binding: FragmentProductsBinding? = null
    private val binding get() = _binding!!
    private val cartViewModel: CartViewModel by activityViewModels()

    private lateinit var adapter: ProductAdapter
    private val products = mutableListOf<Product>()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProductsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        loadProducts()
    }

    private fun setupRecyclerView() {
        adapter = ProductAdapter(products) { product ->
            val cartItem = CartItem(
                productId = product.id,
                name = product.name,
                price = product.price,
                quantity = 1,
                imageUrl = product.imageUrl
            )
            cartViewModel.addToCart(cartItem)
            Snackbar.make(binding.root, "تم الإضافة إلى السلة ", Snackbar.LENGTH_LONG).show()
        }
        binding.recyclerViewProducts.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerViewProducts.adapter = adapter
    }



    private fun loadProducts() {
        db.collection("products")
            .get()
            .addOnSuccessListener { result ->
                products.clear()
                for (doc in result) {
                    val product = doc.toObject(Product::class.java)
                    products.add(product)
                }
                adapter.notifyDataSetChanged()
            }
            .addOnFailureListener {
                Toast.makeText(requireContext(), "فشل تحميل المنتجات", Toast.LENGTH_SHORT).show()
            }
    }

    fun searchProducts(query: String) {
        val filtered = products.filter {
            it.name.contains(query, ignoreCase = true) ||
                    it.price.toString().contains(query) ||
                    it.rating.toString().contains(query)
        }
        adapter.updateList(filtered)
    }

    fun sortProducts(type: String) {
        val sorted = when (type) {
            "أعلى سعراً" -> products.sortedByDescending { it.price }
            "أقل سعراً" -> products.sortedBy { it.price }
            "أعلى تقييم" -> products.sortedByDescending { it.rating }
            "أقل تقييم" -> products.sortedBy { it.rating }
            else -> products
        }
        adapter.updateList(sorted)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
