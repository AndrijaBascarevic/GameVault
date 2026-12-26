package com.example.gamevault

import android.content.Context
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.Chip
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import android.content.res.ColorStateList

class DiscoverFragment : Fragment(R.layout.fragment_discover) {

    private val viewModel: DiscoverViewModel by viewModels()
    private lateinit var store: WishlistStore
    private lateinit var coverAdapter: GameCoverAdapter
    private lateinit var gameAdapter: GameAdapter
    private var chips: List<Pair<Chip, String?>> = emptyList()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        store = WishlistStore(requireContext())

        val openDetails = { game: Game ->
            findNavController().navigate(
                R.id.action_discover_to_details,
                bundleOf(GameDetailsFragment.ARG_GAME_ID to game.id)
            )
        }
        coverAdapter = GameCoverAdapter(openDetails, ::toggleWishlist)
        gameAdapter = GameAdapter(openDetails, ::toggleWishlist)
        view.findViewById<RecyclerView>(R.id.rvTopRated).adapter = coverAdapter
        view.findViewById<RecyclerView>(R.id.rvGames).adapter = gameAdapter
        refreshWishlisted()

        setupSearch(view)
        setupChips(view)

        view.findViewById<View>(R.id.btnTune).setOnClickListener { showSortDialog() }
        view.findViewById<View>(R.id.ivSearchTune).setOnClickListener { showSortDialog() }

        view.findViewById<View>(R.id.tvViewAll).setOnClickListener {
            openList("Top rated", "-rating", false, null)
        }
        view.findViewById<View>(R.id.tvExplore).setOnClickListener {
            val search = viewModel.query.ifEmpty { null }
            val ordering = if (search != null && viewModel.sort == SortOption.METACRITIC) {
                null
            } else {
                viewModel.sort.ordering
            }
            val title = if (search != null) "Results for \"$search\"" else "Worth your time"
            openList(title, ordering, viewModel.sort.releasedOnly, search)
        }

        val progress = view.findViewById<ProgressBar>(R.id.progress)
        val error = view.findViewById<TextView>(R.id.tvError)
        val empty = view.findViewById<TextView>(R.id.tvEmpty)
        val topHeader = view.findViewById<View>(R.id.headerTopRated)
        val topList = view.findViewById<View>(R.id.rvTopRated)
        val worthTitle = view.findViewById<TextView>(R.id.tvWorthTitle)
        val explore = view.findViewById<TextView>(R.id.tvExplore)
        error.setOnClickListener { viewModel.load() }

        viewModel.state.observe(viewLifecycleOwner) { state ->
            progress.isVisible = state is DiscoverState.Loading
            error.isVisible = state is DiscoverState.Error

            when (state) {
                is DiscoverState.Success -> {
                    coverAdapter.submit(state.topRated)
                    gameAdapter.submit(state.worthYourTime)
                    topHeader.isVisible = !state.isSearch && state.topRated.isNotEmpty()
                    topList.isVisible = !state.isSearch && state.topRated.isNotEmpty()
                    worthTitle.text = if (state.isSearch) "Results" else "Worth your time"
                    explore.text = if (state.isSearch) "See all" else "Explore"
                    explore.isVisible = state.worthYourTime.isNotEmpty()
                    empty.isVisible = state.worthYourTime.isEmpty()
                    empty.text = if (state.isSearch) {
                        "No games found for \"${state.query}\"."
                    } else {
                        "No games found."
                    }
                }
                is DiscoverState.Error -> {
                    error.text = state.message
                    empty.isVisible = false
                }
                is DiscoverState.Loading -> empty.isVisible = false
            }
        }

        // The cloud vault finished loading after this screen opened.
        VaultSync.changes.observe(viewLifecycleOwner) { refreshWishlisted() }
    }

    override fun onResume() {
        super.onResume()
        refreshWishlisted() // picks up changes made on the details screen
    }

    private fun setupSearch(view: View) {
        val search = view.findViewById<EditText>(R.id.etSearch)
        if (search.text.isNullOrEmpty() && viewModel.query.isNotEmpty()) {
            search.setText(viewModel.query)
        }
        search.doAfterTextChanged { viewModel.setQuery(it?.toString().orEmpty()) }
        search.setOnEditorActionListener { v, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                val imm = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE)
                        as InputMethodManager
                imm.hideSoftInputFromWindow(v.windowToken, 0)
                v.clearFocus()
                true
            } else false
        }
    }

    private fun setupChips(view: View) {
        chips = listOf(
            view.findViewById<Chip>(R.id.chipForYou) to null,
            view.findViewById<Chip>(R.id.chipRpg) to "role-playing-games-rpg",
            view.findViewById<Chip>(R.id.chipAction) to "action",
            view.findViewById<Chip>(R.id.chipAdventure) to "adventure",
            view.findViewById<Chip>(R.id.chipIndie) to "indie"
        )
        chips.forEach { (chip, slug) ->
            chip.setOnClickListener {
                viewModel.setGenre(slug)
                styleChips()
            }
        }
        styleChips()
    }

    private fun styleChips() {
        val ctx = requireContext()
        fun color(id: Int) = ColorStateList.valueOf(ContextCompat.getColor(ctx, id))
        chips.forEach { (chip, slug) ->
            val selected = slug == viewModel.genre
            chip.chipBackgroundColor = color(if (selected) R.color.chip_wishlist_bg else R.color.surface)
            chip.chipStrokeColor = color(if (selected) R.color.primary else R.color.surface_variant)
            chip.setTextColor(
                ContextCompat.getColor(ctx, if (selected) R.color.text_primary else R.color.text_secondary)
            )
            chip.chipIconTint = color(R.color.text_primary)
            chip.isChipIconVisible = selected
        }
    }

    private fun showSortDialog() {
        val options = SortOption.values()
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Sort by")
            .setSingleChoiceItems(
                options.map { it.label }.toTypedArray(),
                viewModel.sort.ordinal
            ) { dialog, which ->
                viewModel.setSort(options[which])
                dialog.dismiss()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun openList(title: String, ordering: String?, releasedOnly: Boolean, search: String?) {
        findNavController().navigate(
            R.id.action_discover_to_list,
            bundleOf(
                GameListFragment.ARG_TITLE to title,
                GameListFragment.ARG_ORDERING to ordering,
                GameListFragment.ARG_GENRE to viewModel.genre,
                GameListFragment.ARG_SEARCH to search,
                GameListFragment.ARG_RELEASED_ONLY to releasedOnly
            )
        )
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
            showSnack("Added ${game.title} to your wishlist", "View") {
                findNavController().navigate(R.id.wishlistFragment)
            }
        }
        refreshWishlisted()
    }

    private fun refreshWishlisted() {
        val ids = store.getAll().map { it.game.id }.toSet()
        coverAdapter.setWishlisted(ids)
        gameAdapter.setWishlisted(ids)
    }
}
