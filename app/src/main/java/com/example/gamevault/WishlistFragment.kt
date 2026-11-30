package com.example.gamevault

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView

class WishlistFragment : Fragment(R.layout.fragment_wishlist) {

    private lateinit var store: WishlistStore
    private lateinit var adapter: WishlistAdapter
    private var filter: GameStatus? = null // null = All

    private lateinit var tabs: List<Pair<TextView, GameStatus?>>
    private lateinit var tvSubtitle: TextView
    private lateinit var tvCount: TextView

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        store = WishlistStore(requireContext())

        tvSubtitle = view.findViewById(R.id.tvSubtitle)
        tvCount = view.findViewById(R.id.tvCount)
        tabs = listOf(
            view.findViewById<TextView>(R.id.tabAll) to null,
            view.findViewById<TextView>(R.id.tabWishlist) to GameStatus.WISHLIST,
            view.findViewById<TextView>(R.id.tabPlaying) to GameStatus.PLAYING,
            view.findViewById<TextView>(R.id.tabCompleted) to GameStatus.COMPLETED
        )
        tabs.forEach { (tab, status) ->
            tab.setOnClickListener { filter = status; refresh() }
        }

        adapter = WishlistAdapter(
            onClick = {
                findNavController().navigate(
                    R.id.action_wishlist_to_details,
                    bundleOf(GameDetailsFragment.ARG_GAME_ID to it.game.id)
                )
            },
            onLongClick = { item ->
                val all = GameStatus.values()
                val next = all[(item.status.ordinal + 1) % all.size]
                store.setStatus(item.game.id, next)
                refresh()
            }
        )
        val rv = view.findViewById<RecyclerView>(R.id.rvWishlist)
        rv.adapter = adapter

        ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {
            override fun onMove(
                r: RecyclerView, vh: RecyclerView.ViewHolder, t: RecyclerView.ViewHolder
            ) = false

            override fun onSwiped(vh: RecyclerView.ViewHolder, direction: Int) {
                val pos = vh.bindingAdapterPosition
                if (pos == RecyclerView.NO_POSITION) return
                store.remove(adapter.itemAt(pos).game.id)
                refresh()
            }
        }).attachToRecyclerView(rv)
    }

    override fun onResume() {
        super.onResume()
        refresh() // picks up games added from the details screen
    }

    private fun refresh() {
        val all = store.getAll()
        val shown = filter?.let { f -> all.filter { it.status == f } } ?: all
        adapter.submit(shown)

        tvSubtitle.text = when (all.size) {
            0 -> "Your vault is empty. Add games from Discover."
            1 -> "1 game. Endless possibilities."
            else -> "${all.size} games. Endless possibilities."
        }
        tvCount.text = "${filter?.label ?: "All games"} · ${shown.size}"

        val ctx = requireContext()
        tabs.forEach { (tab, status) ->
            val selected = status == filter
            if (selected) {
                tab.setBackgroundResource(R.drawable.bg_chip)
                tab.backgroundTintList = ColorStateList.valueOf(
                    ContextCompat.getColor(ctx, R.color.surface_variant)
                )
            } else {
                tab.background = null
            }
            tab.setTextColor(
                ContextCompat.getColor(ctx, if (selected) R.color.text_primary else R.color.text_secondary)
            )
        }
    }
}
