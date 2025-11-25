package com.example.movieapplication.viewModel

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.movieapplication.repository.MovieRepository
import com.google.firebase.auth.FirebaseAuth

@Suppress("UNCHECKED_CAST")
class MovieViewModelFactory (
    val app : Application): ViewModelProvider.Factory{

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return MovieViewModel(app) as T
    }
}