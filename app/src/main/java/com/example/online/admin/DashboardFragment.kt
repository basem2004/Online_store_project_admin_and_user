package com.example.online.admin

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.onlineshop.databinding.FragmentDashboardBinding
import com.example.online.model.Product
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class DashboardFragment : Fragment() {

    private lateinit var binding: FragmentDashboardBinding
    private val db = FirebaseFirestore.getInstance()

    private lateinit var topRatedAdapter: ProductAdapter
    private lateinit var mostOrderedAdapter: ProductAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentDashboardBinding.inflate(inflater, container, false)

        // RecyclerViews
        binding.recyclerTopRated.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerMostOrdered.layoutManager = LinearLayoutManager(requireContext())

        topRatedAdapter = ProductAdapter(emptyList())
        mostOrderedAdapter = ProductAdapter(emptyList())

        binding.recyclerTopRated.adapter = topRatedAdapter
        binding.recyclerMostOrdered.adapter = mostOrderedAdapter

        loadDashboardData()

        return binding.root
    }

    private fun loadDashboardData() {
        db.collection("products")
            .get()
            .addOnSuccessListener { snapshot ->
                val products = snapshot.toObjects(Product::class.java)
                var count = 0
                products.forEach { p ->
                    count += p.ordersCount
                }
                binding.txtTotalSold.text = "$count"
            }

        db.collection("products")
            .orderBy("rating", Query.Direction.DESCENDING)
            .limit(5)
            .get()
            .addOnSuccessListener { snapshot ->
                val products = snapshot.toObjects(Product::class.java)
                topRatedAdapter.updateData(products)
            }

        db.collection("products")
            .orderBy("ordersCount", Query.Direction.DESCENDING)
            .limit(5)
            .get()
            .addOnSuccessListener { snapshot ->
                val products = snapshot.toObjects(Product::class.java)
                mostOrderedAdapter.updateData(products)
            }


    }
}
