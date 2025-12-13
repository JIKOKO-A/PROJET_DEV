package com.ringsizer.app.ui.admin

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.ringsizer.app.databinding.FragmentAdminProductsBinding
import com.ringsizer.app.data.model.Product
import com.ringsizer.app.data.remote.ApiService
import kotlinx.coroutines.launch

class AdminProductsFragment : Fragment() {
    
    private var _binding: FragmentAdminProductsBinding? = null
    private val binding get() = _binding!!
    private lateinit var adminProductsAdapter: AdminProductsAdapter
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminProductsBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupRecyclerView()
        setupClickListeners()
        loadProducts()
        
        binding.swipeRefresh.setOnRefreshListener {
            loadProducts()
        }
    }
    
    private fun setupRecyclerView() {
        adminProductsAdapter = AdminProductsAdapter(
            onEditClick = { product ->
                val intent = Intent(requireContext(), AddEditProductActivity::class.java)
                intent.putExtra("product_id", product.id)
                startActivity(intent)
            },
            onDeleteClick = { product ->
                deleteProduct(product)
            },
            onTogglePublish = { product ->
                togglePublishStatus(product)
            }
        )
        
        binding.recyclerViewProducts.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = adminProductsAdapter
        }
    }
    
    private fun setupClickListeners() {
        binding.fabAddProduct.setOnClickListener {
            val intent = Intent(requireContext(), AddEditProductActivity::class.java)
            startActivity(intent)
        }
    }
    
    private fun loadProducts() {
        if (_binding == null) return
        
        lifecycleScope.launch {
            try {
                if (_binding == null) return@launch
                binding.progressBar.visibility = View.VISIBLE
                
                val response = ApiService.api.getAdminProducts()
                
                if (_binding == null) return@launch
                
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body != null) {
                        try {
                            val productsData = body.data
                            val productsList = productsData.data
                            
                            if (_binding == null) return@launch
                            adminProductsAdapter.submitList(productsList)
                            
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
                        val errorMsg = try {
                            response.errorBody()?.string() ?: "Failed to load products"
                        } catch (e: Exception) {
                            "Failed to load products: ${response.code()}"
                        }
                        Toast.makeText(context, errorMsg, Toast.LENGTH_SHORT).show()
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
    
    private fun deleteProduct(product: Product) {
        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Delete Product")
            .setMessage("Are you sure you want to delete ${product.name}?")
            .setPositiveButton("Delete") { _, _ ->
                lifecycleScope.launch {
                    try {
                        val response = ApiService.api.deleteProduct(product.id)
                        if (response.isSuccessful) {
                            Toast.makeText(context, "Product deleted", Toast.LENGTH_SHORT).show()
                            loadProducts()
                        } else {
                            Toast.makeText(context, "Failed to delete product", Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        com.ringsizer.app.util.ErrorHandler.handleError(requireContext(), e, "Failed to delete product")
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun togglePublishStatus(product: Product) {
        lifecycleScope.launch {
            try {
                val updateRequest = com.ringsizer.app.data.model.UpdateProductRequest(
                    isPublished = !product.isPublished
                )
                val response = ApiService.api.updateProduct(product.id, updateRequest)
                if (response.isSuccessful) {
                    Toast.makeText(context, if (!product.isPublished) "Product published" else "Product unpublished", Toast.LENGTH_SHORT).show()
                    loadProducts()
                } else {
                    Toast.makeText(context, "Failed to update product", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                com.ringsizer.app.util.ErrorHandler.handleError(requireContext(), e, "Failed to update product")
            }
        }
    }
    
    override fun onResume() {
        super.onResume()
        loadProducts()
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

