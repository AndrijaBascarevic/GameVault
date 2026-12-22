package com.example.gamevault

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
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
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.text.SimpleDateFormat
import java.util.Locale

class GameDetailsFragment : Fragment(R.layout.fragment_game_details) {

    private val viewModel: GameDetailsViewModel by viewModels()
    private lateinit var store: WishlistStore
    private var gameId = -1
    private var details: GameDetailsDto? = null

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
        wishlistButton.setOnClickListener { toggleVault() }
        view.findViewById<View>(R.id.tvInWishlist).setOnClickListener { showStatusDialog() }
        view.findViewById<View>(R.id.btnShare).setOnClickListener { details?.let { share(it) } }

        viewModel.state.observe(viewLifecycleOwner) { state ->
            progress.isVisible = state is DetailsState.Loading
            error.isVisible = state is DetailsState.Error
            content.isVisible = state is DetailsState.Success
            wishlistButton.isVisible = state is DetailsState.Success

            when (state) {
                is DetailsState.Success -> {
                    details = state.details
                    bind(view, state.details)
                    screenshotsAdapter.submit(state.screenshots)
                    view.findViewById<View>(R.id.screenshotsHeader).isVisible =
                        state.screenshots.isNotEmpty()
                    view.findViewById<TextView>(R.id.tvScreenshotsCount).text =
                        "${state.screenshots.size} photos"
                    renderVault()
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
        view.findViewById<ImageView>(R.id.ivHero).load(d.backgroundImage)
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

    /** Updates the button and the "In wishlist" badge from what is saved on the device. */
    private fun renderVault() {
        val root = view ?: return
        val d = details ?: return
        val item = store.getAll().firstOrNull { it.game.id == d.id }
        val button = root.findViewById<MaterialButton>(R.id.btnAddToWishlist)
        val badge = root.findViewById<TextView>(R.id.tvInWishlist)

        button.text = if (item != null) "Remove from wishlist" else "Add to wishlist"
        button.setIconResource(if (item != null) R.drawable.ic_heart else R.drawable.ic_heart_outline)

        badge.isVisible = item != null
        if (item != null) {
            val label = if (item.status == GameStatus.WISHLIST) "In wishlist" else item.status.label
            badge.text = "$label  ▾"
        }
    }

    private fun toggleVault() {
        val d = details ?: return
        if (store.contains(d.id)) {
            val status = store.getAll().firstOrNull { it.game.id == d.id }?.status
                ?: GameStatus.WISHLIST
            store.remove(d.id)
            showSnack("Removed ${d.name} from your vault", "Undo") {
                store.add(d.toGame(), status)
                renderVault()
            }
        } else {
            store.add(d.toGame())
            showSnack("Added ${d.name} to your wishlist")
        }
        renderVault()
    }

    private fun showStatusDialog() {
        val d = details ?: return
        val current = store.getAll().firstOrNull { it.game.id == d.id }?.status ?: return
        val statuses = GameStatus.values()
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Status")
            .setSingleChoiceItems(
                statuses.map { it.label }.toTypedArray(),
                current.ordinal
            ) { dialog, which ->
                store.setStatus(d.id, statuses[which])
                renderVault()
                dialog.dismiss()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun share(d: GameDetailsDto) {
        val link = "https://rawg.io/games/${d.slug ?: d.id}"
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, d.name)
            putExtra(Intent.EXTRA_TEXT, "Check out ${d.name} on GameVault!\n$link")
        }
        startActivity(Intent.createChooser(send, "Share game"))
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
