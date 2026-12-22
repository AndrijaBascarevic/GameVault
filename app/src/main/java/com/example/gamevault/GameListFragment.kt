package com.example.gamevault

import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class GameListFragment : Fragment(R.layout.fragment_game_list) {

    private val viewModel: GameListViewModel by viewModels()
    private lateinit var store: WishlistStore
    private lateinit var adapter: GameAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        store = WishlistStore(requireContext())
        val args = requireArguments()

        view.findViewById<TextView>(R.id.tvTitle).text = args.getString(ARG_TITLE, "Games")
        view.findViewById<View>(R.id.btnBack).setOnClickListener {
            findNavController().popBackStack()
        }

        viewModel.start(
            ordering = args.getString(ARG_ORDERING),
            genre = args.getString(ARG_GENRE),
            search = args.getString(ARG_SEARCH),
            releasedOnly = args.getBoolean(ARG_RELEASED_ONLY, false)
        )

        adapter = GameAdapter(
            onClick = { game ->
                findNavController().navigate(
                    R.id.action_list_to_details,
                    bundleOf(GameDetailsFragment.ARG_GAME_ID to game.id)
                )
            },
            onToggleWishlist = ::toggleWishlist
        )
        val rv = view.findViewById<RecyclerView>(R.id.rvGames)
        rv.adapter = adapter
        refreshWishlisted()

        rv.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                if (dy <= 0) return
                val lm = recyclerView.layoutManager as LinearLayoutManager
                if (lm.findLastVisibleItemPosition() >= adapter.itemCount - 5) {
                    viewModel.loadMore()
                }
            }
        })

        val progress = view.findViewById<ProgressBar>(R.id.progress)
        val error = view.findViewById<TextView>(R.id.tvError)
        val empty = view.findViewById<TextView>(R.id.tvEmpty)
        error.setOnClickListener { viewModel.loadMore() }

        viewModel.state.observe(viewLifecycleOwner) { state ->
            adapter.submit(state.games)
            progress.isVisible = state.loading
            error.isVisible = state.error != null
            error.text = state.error.orEmpty()
            empty.isVisible = state.games.isEmpty() && !state.loading && state.error == null
        }
    }

    override fun onResume() {
        super.onResume()
        refreshWishlisted()
    }

    private fun toggleWishlist(game: Game) {
        if (store.contains(game.id)) {
            val status = store.getAll().firstOrNull { it.game.id == game.id }?.status
                ?: GameStatus.WISHLIST
            store.remove(game.id)
            showSnack("Removed ${game.title}", "Undo") {
                store.add(game, status)
                refreshWishlisted()
            }
        } else {
            store.add(game)
            showSnack("Added ${game.title} to your wishlist")
        }
        refreshWishlisted()
    }

    private fun refreshWishlisted() {
        adapter.setWishlisted(store.getAll().map { it.game.id }.toSet())
    }

    companion object {
        const val ARG_TITLE = "title"
        const val ARG_ORDERING = "ordering"
        const val ARG_GENRE = "genre"
        const val ARG_SEARCH = "search"
        const val ARG_RELEASED_ONLY = "releasedOnly"
    }
}
