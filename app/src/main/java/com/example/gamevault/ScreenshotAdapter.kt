package com.example.gamevault

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import coil.load

class ScreenshotAdapter : RecyclerView.Adapter<ScreenshotAdapter.ViewHolder>() {

    private var urls: List<String> = emptyList()

    fun submit(newUrls: List<String>) {
        urls = newUrls
        notifyDataSetChanged()
    }

    class ViewHolder(val image: ImageView) : RecyclerView.ViewHolder(image)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val image = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_screenshot, parent, false) as ImageView
        return ViewHolder(image)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.image.load(urls[position])
    }

    override fun getItemCount() = urls.size
}
