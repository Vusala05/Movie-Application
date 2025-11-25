package com.example.movieapplication.ui.fragment

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.navigation.fragment.navArgs
import com.bumptech.glide.Glide
import com.example.movieapplication.AuthState
import com.example.movieapplication.R
import com.example.movieapplication.adapter.VideoAdapter
import com.example.movieapplication.databinding.FragmentDetailBinding
import com.example.movieapplication.viewModel.MovieViewModel
import com.example.movieapplication.viewModel.MovieViewModelFactory
import com.google.android.material.snackbar.Snackbar

class DetailFragment : Fragment(R.layout.fragment_detail) {

    private lateinit var binding: FragmentDetailBinding
    private val movieViewModel: MovieViewModel by activityViewModels {
        MovieViewModelFactory(requireActivity().application)
    }
    private var movieId: Int = 0
    private val args: DetailFragmentArgs by navArgs()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding = FragmentDetailBinding.bind(view)
        movieId = args.id
        val movie = args.movie

        movieViewModel.getMovieDetails(movieId)
        observeMovieDetails()

        binding.save.setOnClickListener {
            movieViewModel.addToSaved(movie)
            Snackbar.make(view,"Added to favorites", Snackbar.LENGTH_LONG).show()
        }

    }

    private fun observeMovieDetails() {
        movieViewModel.movieDetails.observe(viewLifecycleOwner) { state ->
            when (state) {
                is AuthState.Loading -> {
                    // show progress bar if istəyirsən
                }
                is AuthState.Success -> {
                    val movie = state.data!!

                    // Basic info
                    binding.titleTextView.text = movie.title
                    binding.overviewTextView.text = movie.overview
                    binding.ratingTextView.text = "⭐ ${movie.vote_average}"
                    binding.releaseDateTextView.text = "Release: ${movie.release_date}"

                    // Load images
                    Glide.with(requireContext())
                        .load("https://image.tmdb.org/t/p/w500${movie.poster_path}")
                        .into(binding.posterImageView)

                    Glide.with(requireContext())
                        .load("https://image.tmdb.org/t/p/w780${movie.backdrop_path}")
                        .into(binding.backdropImageView)

                    // Setup videos RecyclerView
                    movie.videos.results.let { videos ->
                        if (videos.isNotEmpty()) {
                            binding.videosRecyclerView.apply {
                                layoutManager = LinearLayoutManager(requireContext())
                                adapter = VideoAdapter(videos) { video ->
                                    // Video kliklənəndə YouTube aç
                                    val url = "https://www.youtube.com/watch?v=${video.key}"
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                    startActivity(intent)
                                }
                            }
                        }
                    }
                    binding.playButton.setOnClickListener {
                        val firstVideo = movie.videos.results.firstOrNull()  // ilk trailer
                        if (firstVideo != null) {
                            val url = "https://www.youtube.com/watch?v=${firstVideo.key}"
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                            startActivity(intent)
                        } else {
                            // Toast göstərə bilərsən ki, trailer yoxdur
                        }
                    }

                }
                is AuthState.Error -> {
                    // show error if istəyirsən
                }
            }
        }
    }
}
