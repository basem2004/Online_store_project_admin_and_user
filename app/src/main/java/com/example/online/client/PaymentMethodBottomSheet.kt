package com.example.online.client

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.onlineshop.databinding.FragmentPaymentMethodBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class PaymentMethodBottomSheet(
    private val onSelected: (String) -> Unit
) : BottomSheetDialogFragment() {

    private lateinit var binding: FragmentPaymentMethodBinding

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentPaymentMethodBinding.inflate(inflater, container, false)

        binding.btnCash.setOnClickListener {
            onSelected("نقداً عند الاستلام")
            dismiss()
        }

        binding.btnCard.setOnClickListener {
            onSelected("بطاقة ائتمان")
            dismiss()
        }

        binding.btnPaypal.setOnClickListener {
            onSelected("بايبال")
            dismiss()
        }

        return binding.root
    }
}
