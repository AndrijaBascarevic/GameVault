package com.example.gamevault

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import coil.load

class GameAdapter(
    private val onClick: (Game) -> Unit
) : RecyclerView.Adapter<GameAdapter.ViewHolder>() {

    private var games: List<Game> = emptyList()

    fun submit(newGames: List<Game>) {
        games = newGames
        notifyDataSetChanged()
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val cover: ImageView = view.findViewById(R.id.ivCover)
        val title: TextView = view.findViewById(R.id.tvTitle)
        val meta: TextView = view.findViewById(R.id.tvMeta)
        val rating: TextView = view.findViewById(R.id.tvRating)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_game, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val game = games[position]
        holder.cover.load(game.imageUrl)
        holder.title.text = game.title
        holder.meta.text = "${game.genre} · ${game.year}"
        holder.rating.text = game.rating.toString()
        holder.itemView.setOnClickListener { onClick(game) }
    }

    override fun getItemCount() = games.size
}