package com.ringsizer.app.ui.products

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.ringsizer.app.databinding.FragmentProductsBinding
import com.ringsizer.app.data.model.Product
import com.ringsizer.app.data.remote.ApiService
import kotlinx.coroutines.launch

class ProductsFragment : Fragment() {
    
    private var _binding: FragmentProductsBinding? = null
    private val binding get() = _binding!!
    private lateinit var productsAdapter: ProductsAdapter
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProductsBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupRecyclerView()
        loadProducts()
        
        binding.swipeRefresh.setOnRefreshListener {
            loadProducts()
        }
    }
    
    private fun setupRecyclerView() {
        productsAdapter = ProductsAdapter { product ->
            // Handle product click - show details (handled in adapter)
        }
        
        binding.recyclerViewProducts.apply {
            layoutManager = GridLayoutManager(context, 2)
            adapter = productsAdapter
        }
    }
    
    private fun loadProducts() {
        if (_binding == null) return
        
        lifecycleScope.launch {
            try {
                if (_binding == null) return@launch
                binding.progressBar.visibility = View.VISIBLE
                
                val response = ApiService.api.getProducts()
                
                if (_binding == null) return@launch
                
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body != null) {
                        try {
                            val productsData = body.data
                            val productsList = productsData.data
                            
                            if (_binding == null) return@launch
                            productsAdapter.submitList(productsList)
                            
                            if (productsList.isEmpty()) {
                                binding.tvEmpty.visibility = View.VISIBLE
                                binding.recyclerViewProducts.visibility = View.GONE
                            } else {
                                binding.tvEmpty.visibility = View.GONE
                                binding.recyclerViewProducts.visibility = View.VISIBLE
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                            if (_binding != null && context != null) {
                                binding.tvEmpty.visibility = View.VISIBLE
                                binding.recyclerViewProducts.visibility = View.GONE
                            }
                        }
                    }
                } else {
                    if (_binding != null && context != null) {
                        Toast.makeText(context, "Failed to load products", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                if (_binding != null && context != null) {
                    try {
                        com.ringsizer.app.util.ErrorHandler.handleError(requireContext(), e, "Failed to load products")
                    } catch (ex: Exception) {
                        // Context might be null, ignore
                    }
                }
            } finally {
                if (_binding != null) {
                    binding.progressBar.visibility = View.GONE
                    binding.swipeRefresh.isRefreshing = false
                }
            }
        }
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
