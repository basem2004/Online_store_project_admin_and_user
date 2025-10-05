package com.example.online.admin

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import com.example.online.model.Product
import com.example.onlineshop.databinding.FragmentUpdateProductBottomsheetBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.snackbar.Snackbar
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class ProductUpdateBottomSheet(
    private val productId: String,
    private val product: Product,
    private val onUpdate: (String, HashMap<String, Any>) -> Unit
) : BottomSheetDialogFragment() {

    private lateinit var binding: FragmentUpdateProductBottomsheetBinding
    private var imageUri: Uri? = null

    private val pickImageLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                imageUri = result.data?.data
                binding.imgPreview.setImageURI(imageUri)
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentUpdateProductBottomsheetBinding.inflate(inflater, container, false)

        binding.edtName.setText(product.name)
        binding.edtDescription.setText(product.description)
        binding.edtPrice.setText(product.price.toString())
        binding.edtRating.setText(product.rating.toString())

        binding.btnSelectImage.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK).apply { type = "image/*" }
            pickImageLauncher.launch(intent)
        }

        binding.btnUpdateProduct.setOnClickListener {
            val name = binding.edtName.text.toString().trim()
            val description = binding.edtDescription.text.toString().trim()
            val price = binding.edtPrice.text.toString().toDoubleOrNull()
            val rating = binding.edtRating.text.toString().toDoubleOrNull()

            if (name.isEmpty() || description.isEmpty() || price == null || rating == null) {
                Snackbar.make(binding.root, "يرجى إدخال جميع الحقول ✅", Snackbar.LENGTH_LONG).show()
                return@setOnClickListener
            }

            val productData = hashMapOf<String, Any>(
                "name" to name,
                "description" to description,
                "price" to price,
                "rating" to rating,
            )

            if (imageUri != null) {
                val imagePath = saveImageLocally(imageUri!!)
                productData["imageUrl"] = imagePath
            }

            onUpdate(productId, productData)
            dismiss()
        }

        return binding.root
    }

    private fun saveImageLocally(uri: Uri): String {
        val inputStream = requireContext().contentResolver.openInputStream(uri)
        val file = File(requireContext().filesDir, UUID.randomUUID().toString() + ".jpg")
        val outputStream = FileOutputStream(file)
        inputStream?.copyTo(outputStream)
        inputStream?.close()
        outputStream.close()
        return file.absolutePath
    }
}
