package com.example.movieapplication.ui.fragment

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.movieapplication.R
import com.example.movieapplication.adapter.MovieAdapter
import com.example.movieapplication.adapter.MovieDetailsAdapter
import com.example.movieapplication.databinding.FragmentSavedBinding
import com.example.movieapplication.viewModel.MovieViewModel
import com.example.movieapplication.viewModel.MovieViewModelFactory
import com.google.android.material.snackbar.Snackbar
import kotlin.collections.get
import kotlin.getValue

class SavedFragment : Fragment(R.layout.fragment_saved) {
    private lateinit var binding : FragmentSavedBinding
    private lateinit var movieDetailsAdapter: MovieDetailsAdapter
    private val movieViewModel: MovieViewModel by activityViewModels {
        MovieViewModelFactory(requireActivity().application)
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding = FragmentSavedBinding.bind(view)
         setUpFavoriteRecycler()
        val itemTouchHelperCallBack = object : ItemTouchHelper.SimpleCallback(
            ItemTouchHelper.UP or ItemTouchHelper.DOWN,
            ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT){
            override fun onMove(recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder, target: RecyclerView.ViewHolder): Boolean {
                return true
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                val movie = movieDetailsAdapter.differ.currentList[position]
                movieViewModel.deleteMovie(movie)
                Snackbar.make(view,"${movie.title} is deleted!", Snackbar.LENGTH_LONG)
                    .setAction("UNDO"){
                        movieViewModel.addToSaved(movie)
                    }.show()
            }
        }
        ItemTouchHelper(itemTouchHelperCallBack).apply {
            attachToRecyclerView(binding.savedMoviesRecycler)
        }

        movieViewModel.getSavedMovies().observe(viewLifecycleOwner, Observer { movies ->
            movieDetailsAdapter.differ.submitList(movies)
        })
    }
    private fun setUpFavoriteRecycler(){
        binding.savedMoviesRecycler.layoutManager = LinearLayoutManager(requireContext())
        movieDetailsAdapter = MovieDetailsAdapter { movie ->
         val action = SavedFragmentDirections.actionSavedFragmentToDetailFragment(movie,movie.id)
            findNavController().navigate(action)
        }

        binding.savedMoviesRecycler.adapter = movieDetailsAdapter

    }
    }

