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
import androidx.recyclerview.widget.RecyclerView

class DiscoverFragment : Fragment(R.layout.fragment_discover) {

    private val viewModel: DiscoverViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val openDetails = { game: Game ->
            findNavController().navigate(
                R.id.action_discover_to_details,
                bundleOf(GameDetailsFragment.ARG_GAME_ID to game.id)
            )
        }

        val coverAdapter = GameCoverAdapter(openDetails)
        val gameAdapter = GameAdapter(openDetails)
        view.findViewById<RecyclerView>(R.id.rvTopRated).adapter = coverAdapter
        view.findViewById<RecyclerView>(R.id.rvGames).adapter = gameAdapter

        val progress = view.findViewById<ProgressBar>(R.id.progress)
        val error = view.findViewById<TextView>(R.id.tvError)
        error.setOnClickListener { viewModel.load() }

        viewModel.state.observe(viewLifecycleOwner) { state ->
            progress.isVisible = state is DiscoverState.Loading
            error.isVisible = state is DiscoverState.Error

            when (state) {
                is DiscoverState.Success -> {
                    coverAdapter.submit(state.topRated)
                    gameAdapter.submit(state.worthYourTime)
                }
                is DiscoverState.Error -> error.text = state.message
                is DiscoverState.Loading -> Unit
            }
        }
    }
}
