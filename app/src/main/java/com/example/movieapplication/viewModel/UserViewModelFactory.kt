package com.example.movieapplication.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.google.firebase.auth.FirebaseAuth

@Suppress("UNCHECKED_CAST")
class UserViewModelFactory (
    val auth : FirebaseAuth
) : ViewModelProvider.Factory{

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return UserViewModel(auth) as T
    }
}