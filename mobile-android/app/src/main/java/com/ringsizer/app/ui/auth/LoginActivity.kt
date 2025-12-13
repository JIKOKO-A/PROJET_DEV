package com.ringsizer.app.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.ringsizer.app.databinding.ActivityLoginBinding
import com.ringsizer.app.ui.main.MainActivity
import com.ringsizer.app.data.remote.ApiService
import com.ringsizer.app.data.repository.AuthRepository
import com.ringsizer.app.ui.auth.viewmodel.AuthViewModel
import com.ringsizer.app.util.PreferenceManager
import com.ringsizer.app.util.ViewModelFactory
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityLoginBinding
    private val viewModel: AuthViewModel by viewModels {
        val preferenceManager = PreferenceManager(this)
        val authRepository = AuthRepository(ApiService, preferenceManager)
        ViewModelFactory(authRepository)
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        try {
            binding = ActivityLoginBinding.inflate(layoutInflater)
            setContentView(binding.root)
            
            // Check if already logged in
            try {
                if (viewModel.isLoggedIn()) {
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                    return
                }
            } catch (e: Exception) {
                e.printStackTrace()
                // Continue to show login screen if check fails
            }
            
            setupObservers()
            setupClickListeners()
        } catch (e: Exception) {
            e.printStackTrace()
            // If anything fails, show error and finish
            Toast.makeText(this, "App initialization error. Please restart.", Toast.LENGTH_LONG).show()
            finish()
        }
    }
    
    private fun setupObservers() {
        lifecycleScope.launch {
            try {
                viewModel.loginState.collect { state ->
                    try {
                        when (state) {
                            is AuthViewModel.AuthState.Loading -> {
                                binding.progressBar.visibility = android.view.View.VISIBLE
                                binding.btnLogin.isEnabled = false
                            }
                            is AuthViewModel.AuthState.Success -> {
                                binding.progressBar.visibility = android.view.View.GONE
                                binding.btnLogin.isEnabled = true
                                Toast.makeText(this@LoginActivity, "Login successful", Toast.LENGTH_SHORT).show()
                                startActivity(Intent(this@LoginActivity, MainActivity::class.java))
                                finish()
                            }
                            is AuthViewModel.AuthState.Error -> {
                                binding.progressBar.visibility = android.view.View.GONE
                                binding.btnLogin.isEnabled = true
                                Toast.makeText(this@LoginActivity, state.message, Toast.LENGTH_LONG).show()
                            }
                            else -> {}
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    
    private fun setupClickListeners() {
        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString()
            
            if (validateInput(email, password)) {
                viewModel.login(email, password)
            }
        }
        
        binding.tvRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }
    
    private fun validateInput(email: String, password: String): Boolean {
        if (email.isEmpty()) {
            binding.etEmail.error = "Email is required"
            return false
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.etEmail.error = "Invalid email"
            return false
        }
        if (password.isEmpty()) {
            binding.etPassword.error = "Password is required"
            return false
        }
        return true
    }
}

