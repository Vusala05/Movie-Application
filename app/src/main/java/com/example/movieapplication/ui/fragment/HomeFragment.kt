package com.example.movieapplication.ui.fragment

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AbsListView
import android.widget.Button
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.movieapplication.AuthState
import com.example.movieapplication.R
import com.example.movieapplication.adapter.GenreAdapter
import com.example.movieapplication.adapter.MovieAdapter
import com.example.movieapplication.databinding.FragmentHomeBinding
import com.example.movieapplication.model.MovieResponse
import com.example.movieapplication.ui.activity.MainActivity
import com.example.movieapplication.util.Constants
import com.example.movieapplication.viewModel.MovieViewModel
import com.example.movieapplication.viewModel.MovieViewModelFactory
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

class HomeFragment : Fragment(R.layout.fragment_home) {

    private lateinit var binding: FragmentHomeBinding
    private lateinit var popularMovieAdapter: MovieAdapter
    private lateinit var topRatedMovieAdapter: MovieAdapter
    private lateinit var upcomingMovieAdapter: MovieAdapter
    private lateinit var movieByCategoryAdapter: MovieAdapter
    private lateinit var genreAdapter: GenreAdapter
    private lateinit var retryButton: Button
    private lateinit var errorText: TextView
    private lateinit var movieError: ConstraintLayout
    private lateinit var auth: FirebaseAuth
    private val viewModel: MovieViewModel by activityViewModels {
        MovieViewModelFactory(requireActivity().application)
    }

    private var selectedGenreId: Int? = null
    private var isError = false
    private var isLoading = false
    private var isLastPage = false
    private var isScrolling = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        auth = Firebase.auth
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding = FragmentHomeBinding.bind(view)
        movieError = view.findViewById(R.id.errorAlert)
        retryButton = movieError.findViewById(R.id.retry)
        errorText = movieError.findViewById(R.id.noInternet)
        setUpAdapters()
        observeAll()
        binding.logOut.setOnClickListener {
            auth.signOut()
            val intent = Intent(requireActivity(), MainActivity::class.java)
            requireActivity().finish()
            startActivity(intent)
        }
    }

    private fun setUpAdapters() {
        //popular movies
        popularMovieAdapter = MovieAdapter { movie->
         val action = HomeFragmentDirections.actionHomeFragmentToDetailFragment(movie,movie.id)
            findNavController().navigate(action)
        }
        binding.popularMoviesRecyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            adapter = popularMovieAdapter
            addOnScrollListener(horizontalScrollListener { viewModel.getPopularMovies() })
        }

        // top rated movies
        topRatedMovieAdapter = MovieAdapter { movie->
            val action = HomeFragmentDirections.actionHomeFragmentToDetailFragment(movie, movie.id)
            findNavController().navigate(action)
        }
        binding.latestMoviesRecycler.apply {
            layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            adapter = topRatedMovieAdapter
            addOnScrollListener(horizontalScrollListener { viewModel.getTopRatedMovies() })
        }

        // Upcoming movies
        upcomingMovieAdapter = MovieAdapter { movie ->
            val action = HomeFragmentDirections.actionHomeFragmentToDetailFragment(movie,movie.id)
            findNavController().navigate(action)
        }
        binding.upcomingMoviesRecycler.apply {
            layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            adapter = upcomingMovieAdapter
            addOnScrollListener(horizontalScrollListener { viewModel.getUpcomingMovies() })
        }

        // Genres
        genreAdapter = GenreAdapter { genre ->
            selectedGenreId = genre.id
            viewModel.genrePage = 1
            viewModel.genreMovieResponse = null
            isLastPage = false
            viewModel.getMoviesByGenre(genre.id)
        }
        binding.categoryRecycler.apply {
            layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            adapter = genreAdapter
        }

        // Movies by selected genre
        movieByCategoryAdapter = MovieAdapter { movie->
            val action = HomeFragmentDirections.actionHomeFragmentToDetailFragment(movie,movie.id)
            findNavController().navigate(action)
        }
        binding.moviesByCategoryRecyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            adapter = movieByCategoryAdapter
            addOnScrollListener(horizontalScrollListener {
                selectedGenreId?.let{
                    viewModel.getMoviesByGenre(it) }
            })

        }
    }

    private fun observeAll() {
        // Popular
        viewModel.popularMovies.observe(viewLifecycleOwner) { state ->
            handleMovieState(state, popularMovieAdapter)
        }

        // Top Rated
        viewModel.topRatedMovies.observe(viewLifecycleOwner) { state ->
            handleMovieState(state, topRatedMovieAdapter)
        }

        // Upcoming
        viewModel.upcomingMovies.observe(viewLifecycleOwner) { state ->
            handleMovieState(state, upcomingMovieAdapter)
        }

        // Genres
        viewModel.genres.observe(viewLifecycleOwner) { state ->
            when (state) {
                is AuthState.Loading -> showProgressBar()
                is AuthState.Success -> {
                    hideProgressBar()
                    state.data?.let {
                        genreAdapter.differ.submitList(it.genres)
                        binding.categoryRecycler.post {
                            val first = it.genres.first()
                            selectedGenreId = first.id
                            viewModel.getMoviesByGenre(first.id)
                        }
                    }

                }
                is AuthState.Error -> {
                    hideProgressBar()
                    showErrorMessage(state.error ?: "Unknown error")
                }
            }
        }

        // Movies by selected genre
        viewModel.moviesByGenre.observe(viewLifecycleOwner) { state ->
            when (state) {
                is AuthState.Loading -> { }

                is AuthState.Success -> {
                    state.data?.let {
                        movieByCategoryAdapter.differ.submitList(it.results) }
                }
                is AuthState.Error -> {
                    hideProgressBar()
                    showErrorMessage(state.error ?: "Unknown error")
                }
            }
        }
    }

    private fun handleMovieState(state: AuthState<MovieResponse>, adapter: MovieAdapter) {
        when (state) {
            is AuthState.Loading -> {
                showProgressBar()
                hideErrorMessage()
            }
            is AuthState.Success -> {
                hideProgressBar()
                hideErrorMessage()
                state.data?.let {
                    adapter.differ.submitList(it.results)
                }
            }
            is AuthState.Error -> {
                hideProgressBar()
                showErrorMessage(state.error ?: "Unknown error")
            }
        }
    }


    private fun horizontalScrollListener(loadMore: () -> Unit) = object : RecyclerView.OnScrollListener() {
        override fun onScrolled(rv: RecyclerView, dx: Int, dy: Int) {
            super.onScrolled(rv, dx, dy)
            if (shouldPaginate(rv)) {
                loadMore()
                isScrolling = false
            }
        }
        override fun onScrollStateChanged(rv: RecyclerView, newState: Int) {
            super.onScrollStateChanged(rv, newState)
            if (newState == AbsListView.OnScrollListener.SCROLL_STATE_TOUCH_SCROLL) isScrolling = true
        }
    }


    private fun shouldPaginate(recyclerView: RecyclerView): Boolean {
        val layoutManager = recyclerView.layoutManager as LinearLayoutManager
        val firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition()
        val visibleItemCount = layoutManager.childCount
        val totalItemCount = layoutManager.itemCount

        return !isError && !isLoading && !isLastPage && firstVisibleItemPosition + visibleItemCount >= totalItemCount &&
                firstVisibleItemPosition >= 0 &&
                totalItemCount >= Constants.PAGE_SIZE &&
                isScrolling
    }

    private fun showProgressBar() {
        binding.progressBarInHome.visibility = View.VISIBLE
        binding.mainContent.visibility = View.GONE
        isLoading = true
    }

    private fun hideProgressBar() {
        binding.progressBarInHome.visibility = View.GONE
        binding.mainContent.visibility = View.VISIBLE
        isLoading = true
    }

    private fun showErrorMessage(message: String) {
        movieError.visibility = View.VISIBLE
        errorText.text = message
        isError = true
    }

    private fun hideErrorMessage() {
        movieError.visibility = View.INVISIBLE
        isError = false
    }
}
