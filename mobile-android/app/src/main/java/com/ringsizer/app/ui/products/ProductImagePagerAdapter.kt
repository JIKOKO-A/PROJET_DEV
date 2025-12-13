package com.ringsizer.app.ui.products

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.ringsizer.app.R
import com.ringsizer.app.util.ImageExtensions.loadProductImage

class ProductImagePagerAdapter(private val images: List<String>) :
    ListAdapter<String, ProductImagePagerAdapter.ImageViewHolder>(ImageDiffCallback()) {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ImageViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_product_image_pager, parent, false)
        return ImageViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: ImageViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    
    override fun getItemCount(): Int = images.size
    
    init {
        submitList(images)
    }
    
    class ImageViewHolder(itemView: android.view.View) :
        RecyclerView.ViewHolder(itemView) {
        
        private val imageView: ImageView = itemView.findViewById(R.id.imageView)
        
        fun bind(imageUrl: String) {
            // Load image using utility extension
            imageView.loadProductImage(imageUrl)
        }
    }
    
    class ImageDiffCallback : DiffUtil.ItemCallback<String>() {
        override fun areItemsTheSame(oldItem: String, newItem: String): Boolean {
            return oldItem == newItem
        }
        
        override fun areContentsTheSame(oldItem: String, newItem: String): Boolean {
            return oldItem == newItem
        }
    }
}

