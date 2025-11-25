package com.example.movieapplication

sealed class AuthState<T>(
    val data : T?=null,
    val error : String ?=null
){
    class Success<T>(data: T) : AuthState<T>(data)
    class Error<T>(data:T?=null,error:String) : AuthState<T>(data,error)
    class Loading<T>() : AuthState<T>()
}