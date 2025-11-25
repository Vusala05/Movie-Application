package com.example.movieapplication.viewModel

import android.util.Patterns
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.movieapplication.AuthState
import com.example.movieapplication.model.UserSignIn
import com.example.movieapplication.model.UserSignUp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest

class UserViewModel(val auth : FirebaseAuth) : ViewModel() {

    val userSignUp: MutableLiveData<AuthState<UserSignUp>> = MutableLiveData()
    val usersUp: LiveData<AuthState<UserSignUp>> = userSignUp
    val userSignIn: MutableLiveData<AuthState<UserSignIn>> = MutableLiveData()
    val usersIn: LiveData<AuthState<UserSignIn>> = userSignIn
    fun isValidEmail(email: CharSequence?): Boolean {
        return !email.isNullOrEmpty() && Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }


    fun handleSignIn(email: String, password: String){


        if(email.isEmpty() || password.isEmpty()){
            userSignIn.value = AuthState.Error(null, error = "fill the details correctly please!!!")
            return
        }
        if (!isValidEmail(email)) {
            userSignIn.value = AuthState.Error(null, error = "Email is not valid!!!")
            return
        }
        if(email.isNotEmpty() && password.isNotEmpty()){
            userSignIn.value = AuthState.Loading()
            auth.signInWithEmailAndPassword(email,password).addOnCompleteListener { result->
                if(result.isSuccessful){
                    val user = UserSignIn(email)
                    userSignIn.value = AuthState.Success(user)
                }
                else{
                    userSignIn.value = AuthState.Error(null,result.exception?.localizedMessage ?: "Occur unknown occur")
                }


            } .addOnFailureListener {
                userSignIn.value = AuthState.Error(null, it.localizedMessage)
            }
        }
    }
    fun handleSignUp(fullName: String, email: String, password: String, rePassword: String){

        if(fullName.isEmpty() || email.isEmpty() || password.isEmpty() || rePassword.isEmpty()){
            userSignUp.value = AuthState.Error(null, error = "fill the details correctly please!!!")
            return
        }
        if (!isValidEmail(email)) {
            userSignUp.value = AuthState.Error(null, error = "Email is not valid!!!")
            return
        }
        if(password != rePassword){
            userSignUp.value = AuthState.Error(null, error = "password and rePassword do not match!!!")
            return
        }
        if(fullName.isNotEmpty() && email.isNotEmpty() && password.isNotEmpty() && rePassword.isNotEmpty()) {
            userSignUp.value = AuthState.Loading()
            auth.createUserWithEmailAndPassword(email,password).addOnCompleteListener { result->
                if(result.isSuccessful){
                    val currentUser = auth.currentUser
                    val updateProfile = UserProfileChangeRequest.Builder()
                        .setDisplayName(fullName)
                        .build()
                    currentUser?.let {
                        currentUser.updateProfile(updateProfile).addOnCompleteListener { task ->
                            if (task.isSuccessful) {
                                val user = UserSignUp(fullName, email)
                                userSignUp.value = AuthState.Success(user)

                            } else {
                                userSignUp.value = AuthState.Error(null, "Update didn't occur")
                            }
                        }
                    }
                } else{
                    userSignUp.value = AuthState.Error(null,result.exception?.localizedMessage ?: "Occur unknown occur")
                }

            }
        }
    }


}