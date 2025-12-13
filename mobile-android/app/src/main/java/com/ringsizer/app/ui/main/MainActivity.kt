package com.ringsizer.app.ui.main

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.ringsizer.app.R
import com.ringsizer.app.databinding.ActivityMainBinding
import com.ringsizer.app.ui.auth.LoginActivity
import com.ringsizer.app.ui.products.ProductsFragment
import com.ringsizer.app.ui.profile.ProfileFragment
import com.ringsizer.app.ui.dashboard.DashboardFragment
import com.ringsizer.app.ui.admin.AdminProductsFragment
import com.ringsizer.app.util.PreferenceManager
import com.ringsizer.app.data.remote.ApiService

class MainActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityMainBinding
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        try {
            // Check authentication
            val preferenceManager = PreferenceManager(this)
            val token = preferenceManager.getAuthToken()
            
            if (token == null) {
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
                return
            }
            
            // Set auth token for API calls
            ApiService.setAuthToken(token)
            
            binding = ActivityMainBinding.inflate(layoutInflater)
            setContentView(binding.root)
            
            setupBottomNavigation()
            
            // Load default fragment
            if (savedInstanceState == null) {
                loadFragment(DashboardFragment())
            }
        } catch (e: Exception) {
            // If anything fails during initialization, go to login
            e.printStackTrace()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }
    
    private fun setupBottomNavigation() {
        // Check if user is admin and show admin tab
        val preferenceManager = PreferenceManager(this)
        val user = preferenceManager.getUser()
        val isAdmin = user?.role == "admin"
        
        val menu = binding.bottomNavigation.menu
        val adminMenuItem = menu.findItem(R.id.nav_admin)
        adminMenuItem?.isVisible = isAdmin
        
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    loadFragment(DashboardFragment())
                    true
                }
                R.id.nav_products -> {
                    loadFragment(ProductsFragment())
                    true
                }
                R.id.nav_admin -> {
                    if (isAdmin) {
                        loadFragment(AdminProductsFragment())
                        true
                    } else {
                        false
                    }
                }
                R.id.nav_profile -> {
                    loadFragment(ProfileFragment())
                    true
                }
                else -> false
            }
        }
    }
    
    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }
    
    fun selectBottomNavigationItem(itemId: Int) {
        binding.bottomNavigation.selectedItemId = itemId
    }
}
