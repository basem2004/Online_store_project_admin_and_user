package com.example.online.admin


import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.onlineshop.databinding.FragmentUpdateProductBinding
import com.example.online.model.Product
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.firestore.FirebaseFirestore
import java.util.*

class UpdateProductFragment : Fragment() {

    private var _binding: FragmentUpdateProductBinding? = null
    private val binding get() = _binding!!

    private val db = FirebaseFirestore.getInstance()
    private lateinit var adapter: ProductUpdateAdapter
    private var productList = mutableListOf<Pair<String, Product>>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentUpdateProductBinding.inflate(inflater, container, false)

        binding.recyclerUpdate.layoutManager = LinearLayoutManager(requireContext())
        adapter = ProductUpdateAdapter(productList) { id, product ->
            ProductUpdateBottomSheet(id, product) { updatedId, data ->
                saveUpdate(updatedId, data)
            }.show(parentFragmentManager, "update_bottom_sheet")
        }
        binding.recyclerUpdate.adapter = adapter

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
            .addOnFailureListener {
                Snackbar.make(binding.root, "فشل تحميل المنتجات ❌", Snackbar.LENGTH_LONG).show()
            }
    }

    private fun saveUpdate(id: String, productData: HashMap<String, Any>) {
        db.collection("products").document(id)
            .update(productData as Map<String, Any>)
            .addOnSuccessListener {
                Snackbar.make(binding.root, "تم التحديث ✅", Snackbar.LENGTH_LONG).show()
                loadProducts()
            }
            .addOnFailureListener {
                Snackbar.make(binding.root, "فشل التحديث ❌", Snackbar.LENGTH_LONG).show()
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}