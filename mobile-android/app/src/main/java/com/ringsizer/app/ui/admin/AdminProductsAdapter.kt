package com.ringsizer.app.ui.admin

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.ringsizer.app.R
import com.ringsizer.app.data.model.Product
import com.ringsizer.app.util.CurrencyExtensions.formatPriceWithLabel
import com.ringsizer.app.util.ImageExtensions.loadProductImage

class AdminProductsAdapter(
    private val onEditClick: (Product) -> Unit,
    private val onDeleteClick: (Product) -> Unit,
    private val onTogglePublish: (Product) -> Unit
) : ListAdapter<Product, AdminProductsAdapter.ProductViewHolder>(ProductDiffCallback()) {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_admin_product, parent, false)
        return ProductViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        holder.bind(getItem(position), onEditClick, onDeleteClick, onTogglePublish)
    }
    
    class ProductViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvName: TextView = itemView.findViewById(R.id.tvProductName)
        private val tvType: TextView = itemView.findViewById(R.id.tvProductType)
        private val tvPurity: TextView = itemView.findViewById(R.id.tvPurity)
        private val tvWeight: TextView = itemView.findViewById(R.id.tvWeight)
        private val tvPrice: TextView = itemView.findViewById(R.id.tvPrice)
        private val tvStatus: TextView = itemView.findViewById(R.id.tvStatus)
        private val ivProductImage: ImageView? = itemView.findViewById(R.id.ivProductImage)
        private val btnEdit: View = itemView.findViewById(R.id.btnEdit)
        private val btnDelete: View = itemView.findViewById(R.id.btnDelete)
        private val btnTogglePublish: View = itemView.findViewById(R.id.btnTogglePublish)
        
        fun bind(
            product: Product,
            onEditClick: (Product) -> Unit,
            onDeleteClick: (Product) -> Unit,
            onTogglePublish: (Product) -> Unit
        ) {
            tvName.text = product.name
            tvType.text = "Type: ${product.type.replaceFirstChar { it.uppercaseChar() }}"
            tvPurity.text = "Purity: ${product.purity}"
            tvWeight.text = "Weight: ${product.weightGrams}g"
            
            // Format price using utility
            val price = product.currentEstimatedPrice ?: product.estimatedPrice ?: 0.0
            tvPrice.text = formatPriceWithLabel(price, product.currency)
            
            // Status
            tvStatus.text = if (product.isPublished) "Published" else "Draft"
            tvStatus.setTextColor(
                ContextCompat.getColor(
                    itemView.context,
                    if (product.isPublished) android.R.color.holo_green_dark
                    else android.R.color.darker_gray
                )
            )
            
            // Load image using utility extension
            ivProductImage?.loadProductImage(product.images?.firstOrNull())
            
            btnEdit.setOnClickListener { onEditClick(product) }
            btnDelete.setOnClickListener { onDeleteClick(product) }
            btnTogglePublish.setOnClickListener { onTogglePublish(product) }
        }
    }
    
    class ProductDiffCallback : DiffUtil.ItemCallback<Product>() {
        override fun areItemsTheSame(oldItem: Product, newItem: Product): Boolean {
            return oldItem.id == newItem.id
        }
        
        override fun areContentsTheSame(oldItem: Product, newItem: Product): Boolean {
            return oldItem == newItem
        }
    }
}

