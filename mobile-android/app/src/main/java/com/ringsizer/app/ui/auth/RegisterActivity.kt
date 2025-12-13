package com.ringsizer.app.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.ringsizer.app.databinding.ActivityRegisterBinding
import com.ringsizer.app.ui.main.MainActivity
import com.ringsizer.app.data.remote.ApiService
import com.ringsizer.app.data.repository.AuthRepository
import com.ringsizer.app.ui.auth.viewmodel.AuthViewModel
import com.ringsizer.app.util.PreferenceManager
import com.ringsizer.app.util.ViewModelFactory
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityRegisterBinding
    private val viewModel: AuthViewModel by viewModels {
        val preferenceManager = PreferenceManager(this)
        val authRepository = AuthRepository(ApiService, preferenceManager)
        ViewModelFactory(authRepository)
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        try {
            binding = ActivityRegisterBinding.inflate(layoutInflater)
            setContentView(binding.root)
            
            setupObservers()
            setupClickListeners()
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "App initialization error. Please restart.", Toast.LENGTH_LONG).show()
            finish()
        }
    }
    
    private fun setupObservers() {
        lifecycleScope.launch {
            try {
                viewModel.registerState.collect { state ->
                    try {
                        when (state) {
                            is AuthViewModel.AuthState.Loading -> {
                                binding.progressBar.visibility = android.view.View.VISIBLE
                                binding.btnRegister.isEnabled = false
                            }
                            is AuthViewModel.AuthState.Success -> {
                                binding.progressBar.visibility = android.view.View.GONE
                                binding.btnRegister.isEnabled = true
                                Toast.makeText(this@RegisterActivity, "Registration successful", Toast.LENGTH_SHORT).show()
                                startActivity(Intent(this@RegisterActivity, MainActivity::class.java))
                                finish()
                            }
                            is AuthViewModel.AuthState.Error -> {
                                binding.progressBar.visibility = android.view.View.GONE
                                binding.btnRegister.isEnabled = true
                                Toast.makeText(this@RegisterActivity, state.message, Toast.LENGTH_LONG).show()
                            }
                            else -> {}
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        binding.progressBar.visibility = android.view.View.GONE
                        binding.btnRegister.isEnabled = true
                        Toast.makeText(this@RegisterActivity, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                binding.progressBar.visibility = android.view.View.GONE
                binding.btnRegister.isEnabled = true
                Toast.makeText(this@RegisterActivity, "Error observing registration state: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
    
    private fun setupClickListeners() {
        binding.btnRegister.setOnClickListener {
            val name = binding.etName.text.toString().trim()
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString()
            val confirmPassword = binding.etConfirmPassword.text.toString()
            
            if (validateInput(name, email, password, confirmPassword)) {
                viewModel.register(name, email, password)
            }
        }
        
        binding.tvLogin.setOnClickListener {
            finish()
        }
    }
    
    private fun validateInput(name: String, email: String, password: String, confirmPassword: String): Boolean {
        if (name.isEmpty()) {
            binding.etName.error = "Name is required"
            return false
        }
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
        if (password.length < 8) {
            binding.etPassword.error = "Password must be at least 8 characters"
            return false
        }
        if (password != confirmPassword) {
            binding.etConfirmPassword.error = "Passwords do not match"
            return false
        }
        return true
    }
}

