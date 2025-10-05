package com.example.online.client

import Invoice
import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.onlineshop.databinding.FragmentCartBinding
import com.example.online.model.CartItem
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class CartFragment : Fragment() {

    private var _binding: FragmentCartBinding? = null
    private val binding get() = _binding!!

    private val cartViewModel: CartViewModel by activityViewModels()

    private val LOCATION_REQUEST_CODE = 1001
    private var selectedLocation: String? = null

    private val cartItems = mutableListOf<CartItem>()
    private lateinit var adapter: CartAdapter

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCartBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()

        loadCartFromFireStore()
        cartViewModel.cartItems.observe(viewLifecycleOwner) { items ->
            cartItems.clear()
            cartItems.addAll(items)
            adapter.notifyDataSetChanged()
            updateTotal()
        }

        binding.btnCheckout.setOnClickListener {
            checkout()
        }

        updateTotal()
    }

    private fun setupRecyclerView() {
        adapter = CartAdapter(cartItems) { updateTotal() }
        binding.recyclerViewCart.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerViewCart.adapter = adapter
    }


    private fun pickLocation(onLocationPicked: (String) -> Unit) {
        val dialog = LocationPickerDialogFragment { locationString ->
            onLocationPicked(locationString)
        }
        dialog.show(childFragmentManager, "LocationPicker")
    }


    private fun choosePaymentMethod(onSelected: (String) -> Unit) {
        val bottomSheet = PaymentMethodBottomSheet { paymentMethod ->
            onSelected(paymentMethod)
        }

        bottomSheet.show(childFragmentManager, "PaymentMethod")
    }


    private fun checkout() {
        if (cartItems.isEmpty()) {
            Toast.makeText(requireContext(), "السلة فارغة ❌", Toast.LENGTH_SHORT).show()
            return
        }
        pickLocation { location ->
            selectedLocation = location

            choosePaymentMethod { paymentMethod ->
                val total = cartItems.sumOf { it.price * it.quantity }

                val userEmail = CurrentUser.user?.email ?: run {
                    Toast.makeText(requireContext(), "يجب تسجيل الدخول أولًا ❌", Toast.LENGTH_SHORT).show()
                    return@choosePaymentMethod
                }

                val invoice = Invoice(
                    id = UUID.randomUUID().toString(),
                    productName = cartItems.joinToString { it.name },
                    productImage = "",
                    quantity = cartItems.sumOf { it.quantity },
                    totalPrice = total.toFloat(),
                    date = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date()),
                    location = location,
                    paymentMethod = paymentMethod,
                    email = userEmail.toString()
                )
                db.collection("purchases")
                    .add(invoice)
                    .addOnSuccessListener {
                        Toast.makeText(requireContext(), "تم إتمام الطلب ✅", Toast.LENGTH_SHORT)
                            .show()
                        cartItems.clear()
                        adapter.notifyDataSetChanged()
                        updateTotal()
                        selectedLocation = null
                    }
                    .addOnFailureListener {
                        Toast.makeText(requireContext(), "فشل إتمام الطلب ❌", Toast.LENGTH_SHORT)
                            .show()
                    }
            }
        }
    }


    private fun loadCartFromFireStore() {
        val userId = auth.currentUser?.uid ?: return
        db.collection("orders")
            .whereEqualTo("userId", userId)
            .addSnapshotListener { snapshots, e ->
                if (e != null) {
                    Toast.makeText(requireContext(), "خطأ في المزامنة ❌", Toast.LENGTH_SHORT).show()
                    return@addSnapshotListener
                }

                cartItems.clear()
                for (doc in snapshots!!) {
                    val item = doc.toObject(CartItem::class.java)
                    item.id = doc.id
                    cartItems.add(item)
                }
                adapter.notifyDataSetChanged()
                updateTotal()
            }
    }


    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == LOCATION_REQUEST_CODE && resultCode == Activity.RESULT_OK) {
            selectedLocation = ""
        }
    }

    private fun updateTotal() {
        val total = cartItems.sumOf { it.price * it.quantity }
        binding.txtTotalSold.text = "$total  $"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

