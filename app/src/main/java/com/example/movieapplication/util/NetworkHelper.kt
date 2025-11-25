package com.example.movieapplication.util

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.lifecycle.MutableLiveData
import com.example.movieapplication.AuthState
import retrofit2.Response
import java.io.IOException

object NetworkHelper {
    fun hasInternet(context: Context): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork ?: return false
        val activeNetwork = connectivityManager.getNetworkCapabilities(network) ?: return false

        return when {
            activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> true
            activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> true
            activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> true
            else -> false
        }
    }
    suspend fun <T> safeApiCall(
        context: Context,
        liveData: MutableLiveData<AuthState<T>>,
        apiCall: suspend () -> Response<T>,
        handleSuccess: (Response<T>) -> AuthState<T>
    ) {
        liveData.postValue(AuthState.Loading())

        try {
            if (hasInternet(context)) {
                val response = apiCall()
                liveData.postValue(handleSuccess(response))
            } else {
                liveData.postValue(AuthState.Error(null,"No Internet"))
            }
        } catch (t: Throwable) {
            val message = when (t) {
                is IOException -> "Connection Error"
                else -> "No Signal"
            }
            liveData.postValue(AuthState.Error(null,message))
        }
    }
}