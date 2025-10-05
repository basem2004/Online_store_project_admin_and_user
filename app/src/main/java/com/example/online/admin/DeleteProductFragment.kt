package com.example.online.admin

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.onlineshop.databinding.FragmentDeleteProductBinding
import com.example.online.model.Product
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.firestore.FirebaseFirestore

class DeleteProductFragment : Fragment(), ProductDeleteAdapter.OnProductClickListener {

    private lateinit var binding: FragmentDeleteProductBinding
    private val db = FirebaseFirestore.getInstance()
    private lateinit var adapter: ProductDeleteAdapter
    private var productList = mutableListOf<Pair<String, Product>>() // id + product

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentDeleteProductBinding.inflate(inflater, container, false)

        binding.recyclerDelete.layoutManager = LinearLayoutManager(requireContext())
        adapter = ProductDeleteAdapter(productList, this)
        binding.recyclerDelete.adapter = adapter

        loadProducts()

        return binding.root
    }

    private fun loadProducts() {
        db.collection("products")
            .get()
            .addOnSuccessListener { snapshot ->
                productList.clear()
                for (doc in snapshot.documents) {
                    val product = doc.toObject(Product::class.java)
                    if (product != null) {
                        productList.add(Pair(doc.id, product))
                    }
                }
                adapter.notifyDataSetChanged()
            }
    }

    override fun onProductClick(productId: String, product: Product) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Product")
            .setMessage("Are you sure you want to delete ${product.name} ?")
            .setPositiveButton("Yes") { _, _ ->
                db.collection("products").document(productId)
                    .delete()
                    .addOnSuccessListener {
                        Snackbar.make(binding.root, "Deletion Successful ✅", Snackbar.LENGTH_LONG).show()
                        loadProducts()
                    }
                    .addOnFailureListener {
                        Snackbar.make(binding.root, "Deletion Failed ❌", Snackbar.LENGTH_LONG).show()
                    }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
