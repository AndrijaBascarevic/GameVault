package com.example.gamevault

import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import java.text.SimpleDateFormat
import java.util.Locale

class GameDetailsFragment : Fragment(R.layout.fragment_game_details) {

    private val viewModel: GameDetailsViewModel by viewModels()
    private lateinit var store: WishlistStore
    private var gameId = -1

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        store = WishlistStore(requireContext())
        gameId = arguments?.getInt(ARG_GAME_ID, -1) ?: -1

        view.findViewById<View>(R.id.btnBack).setOnClickListener {
            findNavController().popBackStack()
        }

        val progress = view.findViewById<ProgressBar>(R.id.progress)
        val error = view.findViewById<TextView>(R.id.tvError)
        val content = view.findViewById<View>(R.id.content)
        val wishlistButton = view.findViewById<MaterialButton>(R.id.btnAddToWishlist)
        val screenshotsAdapter = ScreenshotAdapter()
        view.findViewById<RecyclerView>(R.id.rvScreenshots).adapter = screenshotsAdapter

        error.setOnClickListener { viewModel.load(gameId) }

        viewModel.state.observe(viewLifecycleOwner) { state ->
            progress.isVisible = state is DetailsState.Loading
            error.isVisible = state is DetailsState.Error
            content.isVisible = state is DetailsState.Success
            wishlistButton.isVisible = state is DetailsState.Success

            when (state) {
                is DetailsState.Success -> {
                    bind(view, state.details)
                    screenshotsAdapter.submit(state.screenshots)
                    val shots = view.findViewById<View>(R.id.screenshotsHeader)
                    shots.isVisible = state.screenshots.isNotEmpty()
                    view.findViewById<TextView>(R.id.tvScreenshotsCount).text =
                        "${state.screenshots.size} photos"
                    setupWishlistButton(wishlistButton, state.details.toGame())
                }
                is DetailsState.Error -> error.text = state.message
                is DetailsState.Loading -> Unit
            }
        }

        // Don't refetch on rotation / coming back: the ViewModel keeps its state.
        if (viewModel.state.value == null) {
            if (gameId == -1) {
                error.isVisible = true
                error.text = "Game not found."
            } else {
                viewModel.load(gameId)
            }
        }
    }

    private fun bind(view: View, d: GameDetailsDto) {
        view.findViewById<android.widget.ImageView>(R.id.ivHero).load(d.backgroundImage)
        view.findViewById<TextView>(R.id.tvTagline).text =
            d.genres?.joinToString(" · ") { it.name }?.uppercase(Locale.getDefault()).orEmpty()
        view.findViewById<TextView>(R.id.tvTitle).text = d.name

        val developer = d.developers?.firstOrNull()?.name
        val released = formatDate(d.released)
        view.findViewById<TextView>(R.id.tvMeta).text =
            listOfNotNull(developer, released?.let { "Released $it" }).joinToString(" · ")

        view.findViewById<TextView>(R.id.tvRating).text =
            String.format(Locale.US, "%.1f / 5", d.rating)

        val metacritic = view.findViewById<TextView>(R.id.tvMetacritic)
        val metacriticLabel = view.findViewById<View>(R.id.tvMetacriticLabel)
        metacritic.isVisible = d.metacritic != null
        metacriticLabel.isVisible = d.metacritic != null
        metacritic.text = d.metacritic?.toString().orEmpty()

        val chips = view.findViewById<ChipGroup>(R.id.chipGroup)
        chips.removeAllViews()
        val labels = (d.platforms?.map { it.platform.name }.orEmpty()) +
                (d.genres?.map { it.name }.orEmpty())
        labels.forEach { label ->
            chips.addView(Chip(requireContext()).apply { text = label })
        }

        view.findViewById<TextView>(R.id.tvDescription).text =
            d.descriptionRaw?.takeIf { it.isNotBlank() } ?: "No description available."
    }

    private fun setupWishlistButton(button: MaterialButton, game: Game) {
        fun render() {
            button.text = if (store.contains(game.id)) "In your vault" else "Add to wishlist"
        }
        render()
        button.setOnClickListener {
            if (store.contains(game.id)) store.remove(game.id) else store.add(game)
            render()
        }
    }

    private fun formatDate(raw: String?): String? {
        if (raw.isNullOrBlank()) return null
        return try {
            val parsed = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(raw)
            SimpleDateFormat("MMM d, yyyy", Locale.US).format(parsed!!)
        } catch (e: Exception) {
            raw
        }
    }

    companion object {
        const val ARG_GAME_ID = "gameId"
    }
}
