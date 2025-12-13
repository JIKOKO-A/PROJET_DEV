package com.ringsizer.app.ui.profile

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.ringsizer.app.databinding.FragmentProfileBinding
import com.ringsizer.app.data.model.Measurement
import com.ringsizer.app.data.remote.ApiService
import com.ringsizer.app.ui.auth.LoginActivity
import com.ringsizer.app.util.PreferenceManager
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

class ProfileFragment : Fragment() {
    
    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private lateinit var measurementsAdapter: MeasurementsAdapter
    private val dateFormat = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupUserInfo()
        setupRecyclerView()
        loadMeasurements()
        
        binding.btnLogout.setOnClickListener {
            logout()
        }
        
        binding.swipeRefresh.setOnRefreshListener {
            loadMeasurements()
        }
    }
    
    private fun setupUserInfo() {
        val preferenceManager = PreferenceManager(requireContext())
        val user = preferenceManager.getUser()
        
        user?.let {
            binding.tvUserName.text = it.name
            binding.tvUserEmail.text = it.email
            
            val roleText = if (it.role == "admin") {
                "👑 Admin"
            } else {
                "Role: ${it.role}"
            }
            binding.tvUserRole.text = roleText
            
            // Highlight admin role
            if (it.role == "admin") {
                binding.tvUserRole.setTextColor(requireContext().getColor(android.R.color.holo_orange_dark))
                binding.tvUserRole.textSize = 16f
            }
        }
    }
    
    private fun setupRecyclerView() {
        measurementsAdapter = MeasurementsAdapter(dateFormat) { measurement ->
            // Handle measurement click
            context?.let {
                Toast.makeText(it, "Measurement: ${measurement.type}", Toast.LENGTH_SHORT).show()
            }
        }
        
        binding.recyclerViewMeasurements.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = measurementsAdapter
        }
    }
    
    private fun loadMeasurements() {
        if (_binding == null) return
        
        lifecycleScope.launch {
            try {
                if (_binding == null) return@launch
                binding.progressBar.visibility = View.VISIBLE
                
                val response = ApiService.api.getMeasurements()
                
                if (_binding == null) return@launch
                
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body != null) {
                        val measurements = body.data
                        if (_binding == null) return@launch
                        measurementsAdapter.submitList(measurements)
                        
                        if (measurements.isEmpty()) {
                            binding.tvEmpty.visibility = View.VISIBLE
                            binding.recyclerViewMeasurements.visibility = View.GONE
                        } else {
                            binding.tvEmpty.visibility = View.GONE
                            binding.recyclerViewMeasurements.visibility = View.VISIBLE
                        }
                    }
                } else {
                    // Show empty state if API fails
                    if (_binding != null) {
                        binding.tvEmpty.visibility = View.VISIBLE
                        binding.recyclerViewMeasurements.visibility = View.GONE
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                // Show empty state on error
                if (_binding != null) {
                    binding.tvEmpty.visibility = View.VISIBLE
                    binding.recyclerViewMeasurements.visibility = View.GONE
                }
            } finally {
                if (_binding != null) {
                    binding.progressBar.visibility = View.GONE
                    binding.swipeRefresh.isRefreshing = false
                }
            }
        }
    }
    
    private fun logout() {
        lifecycleScope.launch {
            try {
                ApiService.api.logout()
                val preferenceManager = PreferenceManager(requireContext())
                preferenceManager.clearAuth()
                ApiService.setAuthToken(null)
                
                startActivity(Intent(requireContext(), LoginActivity::class.java))
                requireActivity().finish()
            } catch (e: Exception) {
                // Even if logout fails, clear local data
                val preferenceManager = PreferenceManager(requireContext())
                preferenceManager.clearAuth()
                ApiService.setAuthToken(null)
                startActivity(Intent(requireContext(), LoginActivity::class.java))
                requireActivity().finish()
            }
        }
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
