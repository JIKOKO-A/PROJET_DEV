package com.ringsizer.app.ui.admin

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.ringsizer.app.R
import com.ringsizer.app.util.ImageExtensions.loadProductImage

class ProductImagesAdapter(
    private val images: List<String>,
    private val onRemoveClick: (Int) -> Unit
) : RecyclerView.Adapter<ProductImagesAdapter.ImageViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ImageViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_product_image, parent, false)
        return ImageViewHolder(view)
    }

    override fun onBindViewHolder(holder: ImageViewHolder, position: Int) {
        holder.bind(images[position], position)
    }

    override fun getItemCount() = images.size

    inner class ImageViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val imageView: ImageView = itemView.findViewById(R.id.ivProductImage)
        private val btnRemove: View = itemView.findViewById(R.id.btnRemoveImage)

        fun bind(imageUri: String, position: Int) {
            // Load image using utility extension
            imageView.loadProductImage(imageUri)
            
            btnRemove.setOnClickListener { onRemoveClick(position) }
        }
    }
}

