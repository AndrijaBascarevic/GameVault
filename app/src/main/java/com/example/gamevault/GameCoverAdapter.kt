package com.example.gamevault

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import coil.load

class GameCoverAdapter(
    private val onClick: (Game) -> Unit
) : RecyclerView.Adapter<GameCoverAdapter.ViewHolder>() {

    private var games: List<Game> = emptyList()

    fun submit(newGames: List<Game>) {
        games = newGames
        notifyDataSetChanged()
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val cover: ImageView = view.findViewById(R.id.ivCover)
        val title: TextView = view.findViewById(R.id.tvTitle)
        val genre: TextView = view.findViewById(R.id.tvGenre)
        val rating: TextView = view.findViewById(R.id.tvRating)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_game_cover, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val game = games[position]
        holder.cover.load(game.imageUrl)
        holder.title.text = game.title
        holder.genre.text = game.genre
        holder.rating.text = game.rating.toString()
        holder.itemView.setOnClickListener { onClick(game) }
    }

    override fun getItemCount() = games.size
}