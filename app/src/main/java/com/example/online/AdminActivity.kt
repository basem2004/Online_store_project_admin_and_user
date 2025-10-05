package com.example.online

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.onlineshop.R
import com.example.online.admin.DeleteProductFragment
import com.example.onlineshop.databinding.ActivityAdminBinding
import com.example.online.admin.AddProductFragment
import com.example.online.admin.DashboardFragment
import com.example.online.admin.UpdateProductFragment
import com.example.online.client.CurrentUser

class AdminActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminBinding.inflate(layoutInflater)
        setContentView(binding.root)

        openFragment(DashboardFragment())
        binding.txtAdminName.text = CurrentUser.user?.email.toString()

        binding.adminBottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_dashboard -> openFragment(DashboardFragment())
                R.id.nav_add -> openFragment(AddProductFragment())
                R.id.nav_delete -> openFragment(DeleteProductFragment())
                R.id.nav_update -> openFragment(UpdateProductFragment())
            }
            true
        }
    }

    private fun openFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.admin_fragment_container, fragment)
            .commit()
    }
}
