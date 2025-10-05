package com.example.online.admin

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import com.example.onlineshop.databinding.FragmentAddProductBinding
import com.example.online.model.Product
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.firestore.FirebaseFirestore
import java.io.File
import java.io.FileOutputStream
import java.util.*

class AddProductFragment : Fragment() {
    private lateinit var binding: FragmentAddProductBinding
    private val db = FirebaseFirestore.getInstance()
    private var imageUri: Uri? = null
    private lateinit var imagePickerLauncher: ActivityResultLauncher<Intent>

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        binding = FragmentAddProductBinding.inflate(inflater, container, false)

        imagePickerLauncher =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
                if (result.resultCode == Activity.RESULT_OK) {
                    val data = result.data
                    imageUri = data?.data
                    binding.imgPreview.setImageURI(imageUri)
                }
            }

        binding.btnSelectImage.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK)
            intent.type = "image/*"
            startActivityForResult(intent, 100)
        }

        binding.btnAddProduct.setOnClickListener { addProduct() }

        return binding.root
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 100 && resultCode == Activity.RESULT_OK) {
            imageUri = data?.data
            binding.imgPreview.setImageURI(imageUri)
        }
    }

    private fun addProduct() {
        val name = binding.edtName.text.toString()
        val description = binding.edtDescription.text.toString()
        val price = binding.edtPrice.text.toString().toDoubleOrNull() ?: 0.0
        val rating = binding.edtRating.text.toString().toFloatOrNull() ?: 0.0f


        if (name.isEmpty() || description.isEmpty()) {
            Snackbar.make(binding.root, "Please enter all information", Snackbar.LENGTH_LONG).show()
            return
        }
        val id = UUID.randomUUID().toString()

        val imagePath =
            if (imageUri != null) saveImageLocally(imageUri!!) else saveDefaultImage(com.example.onlineshop.R.drawable.products)


        saveProduct(id, name, description, price, rating, imagePath.toString())
    }

    private fun saveProduct(
        id: String,
        name: String,
        description: String,
        price: Double,
        rating: Float,
        imagePath: String?
    ) {
        val product = Product(
            id, name, description, imagePath ?: "",
            price, rating, 0
        )
        db.collection("products").document(id).set(product).addOnSuccessListener {
            Snackbar.make(binding.root, "Added successfully ✅", Snackbar.LENGTH_LONG).show()
            clearFields()
        }.addOnFailureListener {
            Snackbar.make(binding.root, "Addition failed ❌", Snackbar.LENGTH_LONG).show()
        }
    }


    private fun clearFields() {
        binding.edtName.text?.clear()
        binding.edtDescription.text?.clear()
        binding.edtPrice.text?.clear()
        binding.edtRating.text?.clear()
        binding.imgPreview.setImageResource(0)
        imageUri = null
    }

    private fun saveImageLocally(uri: Uri): String {
        val inputStream = requireContext().contentResolver.openInputStream(uri)
        val file = File(requireContext().filesDir, UUID.randomUUID().toString() + ".jpg")
        val outputStream = FileOutputStream(file)

        inputStream?.copyTo(outputStream)
        inputStream?.close()
        outputStream.close()

        return file.absolutePath // بنرجع المسار الكامل
    }

    private fun saveDefaultImage(resId: Int): String {
        val drawable = requireContext().getDrawable(resId) ?: return ""
        val bitmap = (drawable as android.graphics.drawable.BitmapDrawable).bitmap

        val file = File(requireContext().filesDir, UUID.randomUUID().toString() + ".jpg")
        val outputStream = FileOutputStream(file)

        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, outputStream)
        outputStream.close()

        return file.absolutePath
    }

}
