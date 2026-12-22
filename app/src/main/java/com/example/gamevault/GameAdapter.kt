package com.example.gamevault

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import coil.load

class GameAdapter(
    private val onClick: (Game) -> Unit,
    private val onToggleWishlist: (Game) -> Unit = {}
) : RecyclerView.Adapter<GameAdapter.ViewHolder>() {

    private var games: List<Game> = emptyList()
    private var wishlisted: Set<Int> = emptySet()

    fun submit(newGames: List<Game>) {
        games = newGames
        notifyDataSetChanged()
    }

    fun setWishlisted(ids: Set<Int>) {
        wishlisted = ids
        notifyDataSetChanged()
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val cover: ImageView = view.findViewById(R.id.ivCover)
        val title: TextView = view.findViewById(R.id.tvTitle)
        val meta: TextView = view.findViewById(R.id.tvMeta)
        val rating: TextView = view.findViewById(R.id.tvRating)
        val badge: TextView = view.findViewById(R.id.tvInWishlist)
        val heart: ImageButton = view.findViewById(R.id.btnWishlist)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_game, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val game = games[position]
        val context = holder.itemView.context
        val saved = game.id in wishlisted

        holder.cover.load(game.imageUrl)
        holder.title.text = game.title
        holder.meta.text = "${game.genre} · ${game.year}"
        holder.rating.text = game.rating.toString()

        holder.badge.isVisible = saved
        holder.heart.setImageResource(if (saved) R.drawable.ic_heart else R.drawable.ic_heart_outline)
        holder.heart.imageTintList = ColorStateList.valueOf(
            ContextCompat.getColor(context, if (saved) R.color.error else R.color.text_secondary)
        )
        holder.heart.contentDescription =
            if (saved) "Remove from wishlist" else "Add to wishlist"
        holder.heart.setOnClickListener { onToggleWishlist(game) }

        holder.itemView.setOnClickListener { onClick(game) }
    }

    override fun getItemCount() = games.size
}
