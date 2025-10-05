package com.example.online

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.online.client.CurrentUser
import com.example.onlineshop.databinding.ActivityMainBinding
import com.example.online.model.User
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val pass = binding.etPassword.text.toString().trim()

            if (email.isEmpty()) {
                Toast.makeText(this, "Enter email", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (pass.isEmpty()) {
                Toast.makeText(this, "Enter password", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            loginUser(email, pass)
        }
    }

    private fun loginUser(email: String, pass: String) {
        db.collection("users")
            .whereEqualTo("email", email)
            .get()
            .addOnSuccessListener { snapshot ->
                if (!snapshot.isEmpty) {
                    var found = false
                    for (document in snapshot.documents) {
                        val user = document.toObject(User::class.java)
                        if (user != null && user.email == email && user.password == pass) {
                            found = true
                            CurrentUser.user = user
                            when (user.role) {
                                "admin" -> startActivity(Intent(this, AdminActivity::class.java))
                                "client" -> startActivity(Intent(this, ClientActivity::class.java))
                                else -> Toast.makeText(this, "Role not found", Toast.LENGTH_SHORT)
                                    .show()
                            }

                            finish()
                            break
                        }
                    }

                    if (!found) {
                        Toast.makeText(this, "Incorrect email or password", Toast.LENGTH_SHORT)
                            .show()
                    }
                } else {
                    Toast.makeText(this, "User not found", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Database connection failed", Toast.LENGTH_SHORT).show()
            }
    }

}