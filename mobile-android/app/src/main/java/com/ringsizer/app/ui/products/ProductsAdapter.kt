package com.ringsizer.app.ui.products

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.ringsizer.app.R
import com.ringsizer.app.data.model.Product
import com.ringsizer.app.util.CurrencyExtensions.formatPrice
import com.ringsizer.app.util.ImageExtensions.loadProductImage

class ProductsAdapter(
    private val onItemClick: (Product) -> Unit
) : ListAdapter<Product, ProductsAdapter.ProductViewHolder>(ProductDiffCallback()) {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_product, parent, false)
        return ProductViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        holder.bind(getItem(position), onItemClick)
    }
    
    class ProductViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val imageView: ImageView = itemView.findViewById(R.id.ivProductImage)
        private val tvName: TextView = itemView.findViewById(R.id.tvProductName)
        private val tvPurity: TextView = itemView.findViewById(R.id.tvPurity)
        private val tvWeight: TextView = itemView.findViewById(R.id.tvWeight)
        private val tvPrice: TextView = itemView.findViewById(R.id.tvPrice)
        
        fun bind(product: Product, onItemClick: (Product) -> Unit) {
            tvName.text = product.name
            tvPurity.text = product.purity
            tvWeight.text = "${product.weightGrams}g"
            
            // Format price with correct currency using utility
            val price = product.currentEstimatedPrice ?: product.estimatedPrice ?: 0.0
            tvPrice.text = formatPrice(price, product.currency)
            
            // Load image using utility extension
            imageView.loadProductImage(product.images?.firstOrNull())
            
            itemView.setOnClickListener {
                Intent(itemView.context, ProductDetailActivity::class.java).apply {
                    putExtra("product", product)
                }.let { itemView.context.startActivity(it) }
            }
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

