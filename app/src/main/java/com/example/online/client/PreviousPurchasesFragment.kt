package com.example.online.client

import Invoice
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.onlineshop.databinding.FragmentPreviousPurchasesBinding
import com.google.firebase.firestore.FirebaseFirestore

class PreviousPurchasesFragment : Fragment() {

    private var _binding: FragmentPreviousPurchasesBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: PreviousPurchasesAdapter
    private val purchases = mutableListOf<Invoice>()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPreviousPurchasesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        loadPurchases()
    }

    private fun setupRecyclerView() {
        adapter = PreviousPurchasesAdapter(purchases)
        binding.recyclerViewPurchases.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerViewPurchases.adapter = adapter
    }

    private fun loadPurchases() {
        val userEmail = CurrentUser.user?.email
        if (userEmail == null) {
            Toast.makeText(requireContext(), "يجب تسجيل الدخول أولًا ❌", Toast.LENGTH_SHORT).show()
            return
        }

        db . collection ("purchases").whereEqualTo("email", userEmail).get()
            .addOnSuccessListener { result ->
                purchases.clear()
                for (doc in result) purchases.add(doc.toObject(Invoice::class.java))

                binding.txtNoPurchases.visibility =
                    if (purchases.isEmpty()) View.VISIBLE else View.GONE
                binding.recyclerViewPurchases.visibility =
                    if (purchases.isEmpty()) View.GONE else View.VISIBLE

                adapter.notifyDataSetChanged()
            }
            .addOnFailureListener {
                Toast.makeText(requireContext(), "فشل تحميل المشتريات", Toast.LENGTH_SHORT).show()
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
