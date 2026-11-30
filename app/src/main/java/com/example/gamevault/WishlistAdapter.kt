package com.example.gamevault

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import coil.load

class WishlistAdapter(
    private val onClick: (WishlistItem) -> Unit,
    private val onLongClick: (WishlistItem) -> Unit
) : RecyclerView.Adapter<WishlistAdapter.ViewHolder>() {

    private var items: List<WishlistItem> = emptyList()

    fun submit(newItems: List<WishlistItem>) {
        items = newItems
        notifyDataSetChanged()
    }

    fun itemAt(position: Int) = items[position]

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val cover: ImageView = view.findViewById(R.id.ivCover)
        val title: TextView = view.findViewById(R.id.tvTitle)
        val meta: TextView = view.findViewById(R.id.tvMeta)
        val rating: TextView = view.findViewById(R.id.tvRating)
        val status: TextView = view.findViewById(R.id.tvStatus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_wishlist_game, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        val game = item.game
        val context = holder.itemView.context

        holder.cover.load(game.imageUrl)
        holder.title.text = game.title
        holder.meta.text = "${game.genre} · ${game.year}"
        holder.rating.text = game.rating.toString()

        holder.status.text = item.status.label
        holder.status.setTextColor(ContextCompat.getColor(context, item.status.textColor))
        holder.status.backgroundTintList =
            ColorStateList.valueOf(ContextCompat.getColor(context, item.status.bgColor))

        holder.itemView.setOnClickListener { onClick(item) }
        holder.itemView.setOnLongClickListener { onLongClick(item); true }
    }

    override fun getItemCount() = items.size
}
