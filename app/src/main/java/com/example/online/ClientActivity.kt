package com.example.online

import android.os.Bundle
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.onlineshop.R
import com.example.online.client.*
import com.google.android.material.bottomnavigation.BottomNavigationView

class ClientActivity : AppCompatActivity() {

    private lateinit var bottomNavigation: BottomNavigationView
    private lateinit var rvFilters: RecyclerView
    private lateinit var filterAdapter: FilterAdapter

    private val filters = listOf("أعلى سعراً", "أقل سعراً", "أعلى تقييم", "أقل تقييم")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_client)

        bottomNavigation = findViewById(R.id.bottomNavigation)
        rvFilters = findViewById(R.id.rvFilters)


        val edtSearch = findViewById<EditText>(R.id.edtSearch)
        val btnSearch = findViewById<ImageButton>(R.id.btnSearch)
        val txtAdminName = findViewById<TextView>(R.id.txtHiName)

        txtAdminName.text = CurrentUser.user?.email.toString()

        setupFilters()
        replaceFragment(ProductsFragment())


        bottomNavigation.setOnItemSelectedListener { item ->
            when(item.itemId){
                R.id.nav_home -> replaceFragment(ProductsFragment())
                R.id.nav_purchases -> replaceFragment(PreviousPurchasesFragment())
                R.id.nav_cart -> replaceFragment(CartFragment())
            }
            true
        }

        btnSearch.setOnClickListener {
            val query = edtSearch.text.toString()
            val fragment = supportFragmentManager.findFragmentById(R.id.fragmentContainer)
            if (fragment is ProductsFragment) {
                fragment.searchProducts(query)
            }
        }
    }

    private fun setupFilters() {
        rvFilters.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        filterAdapter = FilterAdapter(filters) { filter ->
            val fragment = supportFragmentManager.findFragmentById(R.id.fragmentContainer)
            if (fragment is ProductsFragment) {
                fragment.sortProducts(filter)
            }
        }
        rvFilters.adapter = filterAdapter
    }

    private fun replaceFragment(fragment: Fragment){
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }
}
