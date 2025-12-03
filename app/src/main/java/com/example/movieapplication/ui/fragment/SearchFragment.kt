package com.example.movieapplication.ui.fragment

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AbsListView
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.movieapplication.AuthState
import com.example.movieapplication.R
import com.example.movieapplication.adapter.MovieAdapter
import com.example.movieapplication.adapter.MovieDetailsAdapter
import com.example.movieapplication.databinding.FragmentSearchBinding
import com.example.movieapplication.util.Constants
import com.example.movieapplication.viewModel.MovieViewModel
import com.example.movieapplication.viewModel.MovieViewModelFactory
import kotlinx.coroutines.Job
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.toString

class SearchFragment : Fragment(R.layout.fragment_search) {
    private lateinit var binding : FragmentSearchBinding
    private lateinit var movieDetailsAdapter: MovieDetailsAdapter
    private lateinit var errorText : TextView
    private lateinit var retryButton : Button
    private lateinit var searchError : ConstraintLayout
    private val movieViewModel: MovieViewModel by activityViewModels {
        MovieViewModelFactory(requireActivity().application)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding = FragmentSearchBinding.bind(view)
        searchError = view.findViewById(R.id.errorMessage)
        retryButton = searchError.findViewById(R.id.retry)
        errorText = searchError.findViewById(R.id.noInternet)
        setUpSearchRecycler()
        var job: Job? = null
        binding.search.addTextChangedListener(){ editable ->
            job?.cancel()
            job = MainScope().launch {
                delay(Constants.Companion.SEARCH_TIME_DELAY)
                editable?.let{
                    if(editable.toString().isNotEmpty()){
                        movieViewModel.getSearchedMovies(editable.toString())
                    }
                }
            }

        }
        movieViewModel.searchedMovies.observe(viewLifecycleOwner, Observer { state ->
            when (state) {
                is AuthState.Success -> {
                    hideProgressbar()
                    hideErrorMessage()
                    state.data?.let { movie ->
                        movieDetailsAdapter.differ.submitList(movie.results.toList())
                        val totalPages = movie.total_pages
                        isLastPage = movieViewModel.searchPage >= totalPages
                        if (isLastPage) {
                            binding.searchRecycler.setPadding(0, 0, 0, 0)
                        }
                    }

                }

                is AuthState.Error -> {
                    hideProgressbar()
                    state.error?.let { message ->
                        Toast.makeText(activity, "Sorry error : $message", Toast.LENGTH_LONG).show()
                        showErrorMessage(message)
                    }

                }

                is AuthState.Loading<*> -> {
                    showProgressBar()

                }
            }
        })
        retryButton.setOnClickListener {
            if(binding.search.text.toString().isNotEmpty()){
                movieViewModel.getSearchedMovies(binding.search.text.toString())
            } else{
                hideErrorMessage()
            }
        }

    }

    var isError = false
    var isLoading = false
    var isLastPage = false
    var isScrolling = false

    private fun showProgressBar(){
        binding.progressInSearch.visibility = View.VISIBLE
        isLoading = true
    }
    private fun hideProgressbar(){
        binding.progressInSearch.visibility = View.INVISIBLE
        isLoading = false
    }
    private fun hideErrorMessage(){
        searchError.visibility = View.INVISIBLE
        isError = false
    }
    private fun showErrorMessage(message:String){
        searchError.visibility = View.VISIBLE
        errorText.text = message
        isError = true
    }

    val onScrollListener = object : RecyclerView.OnScrollListener(){

        override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
            super.onScrolled(recyclerView, dx, dy)
            val layout = recyclerView.layoutManager as LinearLayoutManager
            val firstItemPosition = layout.findFirstVisibleItemPosition()
            val visibleItemCount = layout.childCount
            val totalItemCount = layout.itemCount
            val isNoError = !isError
            val isNotLastPageAndNotLoading = !isLastPage && !isLoading
            val isNotBeginningItem = firstItemPosition > 0
            val isLastItem = firstItemPosition + visibleItemCount >= totalItemCount
            val isTotalMoreThanPageSize = totalItemCount>= Constants.Companion.PAGE_SIZE
            val shouldPagination = isNoError && isNotLastPageAndNotLoading && isNotBeginningItem && isLastItem && isTotalMoreThanPageSize
            if(shouldPagination){
                movieViewModel.getSearchedMovies(binding.search.text.toString())
                isScrolling = false
            }
        }

        override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
            super.onScrollStateChanged(recyclerView, newState)
            if(newState == AbsListView.OnScrollListener.SCROLL_STATE_TOUCH_SCROLL){
                isScrolling=true
            }
        }
    }
    private fun setUpSearchRecycler(){

        val layoutManager = LinearLayoutManager(requireActivity())

        binding.searchRecycler.layoutManager = layoutManager
        movieDetailsAdapter = MovieDetailsAdapter { movie->
            val action = SearchFragmentDirections.actionSearchFragmentToDetailFragment(movie,movie.id)
            findNavController().navigate(action)
        }
        binding.searchRecycler.adapter = movieDetailsAdapter
        binding.searchRecycler.addOnScrollListener(onScrollListener)
    }
    }

