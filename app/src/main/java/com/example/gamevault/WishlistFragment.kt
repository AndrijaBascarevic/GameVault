package com.example.gamevault

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.widget.PopupMenu
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder

enum class WishlistSort(val label: String) {
    RECENT("Recently added"),
    TITLE("Title A-Z"),
    RATING("Highest rated")
}

class WishlistFragment : Fragment(R.layout.fragment_wishlist) {

    private lateinit var store: WishlistStore
    private lateinit var adapter: WishlistAdapter
    private var filter: GameStatus? = null // null = All
    private var sort = WishlistSort.RECENT

    private lateinit var tabs: List<Pair<TextView, GameStatus?>>
    private lateinit var tvSubtitle: TextView
    private lateinit var tvCount: TextView
    private lateinit var tvSort: TextView
    private lateinit var tvEmpty: TextView

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        store = WishlistStore(requireContext())

        tvSubtitle = view.findViewById(R.id.tvSubtitle)
        tvCount = view.findViewById(R.id.tvCount)
        tvSort = view.findViewById(R.id.tvSort)
        tvEmpty = view.findViewById(R.id.tvEmpty)
        tabs = listOf(
            view.findViewById<TextView>(R.id.tabAll) to null,
            view.findViewById<TextView>(R.id.tabWishlist) to GameStatus.WISHLIST,
            view.findViewById<TextView>(R.id.tabPlaying) to GameStatus.PLAYING,
            view.findViewById<TextView>(R.id.tabCompleted) to GameStatus.COMPLETED
        )
        tabs.forEach { (tab, status) ->
            tab.setOnClickListener { filter = status; refresh() }
        }

        tvSort.setOnClickListener { showSortDialog() }
        view.findViewById<View>(R.id.btnMore).setOnClickListener { showMoreMenu(it) }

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
                val pos = vh.adapterPosition
                if (pos == RecyclerView.NO_POSITION) return
                val item = adapter.itemAt(pos)
                store.remove(item.game.id)
                refresh()
                showSnack("Removed ${item.game.title}", "Undo") {
                    store.add(item.game, item.status)
                    refresh()
                }
            }
        }).attachToRecyclerView(rv)

        // The cloud vault finished loading after this screen opened.
        VaultSync.changes.observe(viewLifecycleOwner) { refresh() }
    }

    override fun onResume() {
        super.onResume()
        refresh() // picks up games added from other screens
    }

    private fun showSortDialog() {
        val options = WishlistSort.values()
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Sort by")
            .setSingleChoiceItems(
                options.map { it.label }.toTypedArray(),
                sort.ordinal
            ) { dialog, which ->
                sort = options[which]
                refresh()
                dialog.dismiss()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showMoreMenu(anchor: View) {
        val menu = PopupMenu(requireContext(), anchor)
        menu.menu.add(0, MENU_REMOVE_COMPLETED, 0, "Remove completed games")
        menu.menu.add(0, MENU_CLEAR, 1, "Clear entire vault")
        menu.setOnMenuItemClickListener {
            when (it.itemId) {
                MENU_REMOVE_COMPLETED -> confirmRemoveCompleted()
                MENU_CLEAR -> confirmClear()
            }
            true
        }
        menu.show()
    }

    private fun confirmRemoveCompleted() {
        val count = store.getAll().count { it.status == GameStatus.COMPLETED }
        if (count == 0) {
            showSnack("No completed games to remove.")
            return
        }
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Remove completed games?")
            .setMessage("This removes $count completed game(s) from your vault.")
            .setPositiveButton("Remove") { _, _ ->
                store.removeWhere { it.status == GameStatus.COMPLETED }
                refresh()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun confirmClear() {
        if (store.getAll().isEmpty()) {
            showSnack("Your vault is already empty.")
            return
        }
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Clear your vault?")
            .setMessage("Every game will be removed from your vault. This can't be undone.")
            .setPositiveButton("Clear") { _, _ ->
                store.clear()
                refresh()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun refresh() {
        val all = store.getAll()
        val filtered = filter?.let { f -> all.filter { it.status == f } } ?: all
        val shown = when (sort) {
            WishlistSort.RECENT -> filtered
            WishlistSort.TITLE -> filtered.sortedBy { it.game.title.lowercase() }
            WishlistSort.RATING -> filtered.sortedByDescending { it.game.rating }
        }
        adapter.submit(shown)

        tvSubtitle.text = when (all.size) {
            0 -> "Your vault is empty. Add games from Discover."
            1 -> "1 game. Endless possibilities."
            else -> "${all.size} games. Endless possibilities."
        }
        tvCount.text = "${filter?.label ?: "All games"} · ${shown.size}"
        tvSort.text = sort.label

        tvEmpty.isVisible = shown.isEmpty()
        tvEmpty.text = if (all.isEmpty()) {
            "Nothing here yet.\nTap the heart on any game in Discover to save it."
        } else {
            "No games with this status yet."
        }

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

    private companion object {
        const val MENU_REMOVE_COMPLETED = 1
        const val MENU_CLEAR = 2
    }
}
