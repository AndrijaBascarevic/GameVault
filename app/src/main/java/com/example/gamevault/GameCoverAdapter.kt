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

class GameCoverAdapter(
    private val onClick: (Game) -> Unit,
    private val onToggleWishlist: (Game) -> Unit = {}
) : RecyclerView.Adapter<GameCoverAdapter.ViewHolder>() {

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
        val genre: TextView = view.findViewById(R.id.tvGenre)
        val rating: TextView = view.findViewById(R.id.tvRating)
        val badge: TextView = view.findViewById(R.id.tvBadge)
        val heart: ImageButton = view.findViewById(R.id.btnWishlist)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_game_cover, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val game = games[position]
        val context = holder.itemView.context
        val saved = game.id in wishlisted

        holder.cover.load(game.imageUrl)
        holder.title.text = game.title
        holder.genre.text = game.genre
        holder.rating.text = game.rating.toString()

        holder.badge.isVisible = saved
        holder.heart.setImageResource(if (saved) R.drawable.ic_heart else R.drawable.ic_heart_outline)
        holder.heart.imageTintList =
            if (saved) ColorStateList.valueOf(ContextCompat.getColor(context, R.color.error)) else null
        holder.heart.contentDescription =
            if (saved) "Remove from wishlist" else "Add to wishlist"
        holder.heart.setOnClickListener { onToggleWishlist(game) }

        holder.itemView.setOnClickListener { onClick(game) }
    }

    override fun getItemCount() = games.size
}
