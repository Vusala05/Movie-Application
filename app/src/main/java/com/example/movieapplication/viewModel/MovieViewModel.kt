package com.example.movieapplication.viewModel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.movieapplication.AuthState
import com.example.movieapplication.database.MovieDatabase
import com.example.movieapplication.model.GenreResponse
import com.example.movieapplication.model.Movie
import com.example.movieapplication.model.MovieDetailsResponse
import com.example.movieapplication.model.MovieResponse
import com.example.movieapplication.repository.MovieRepository
import com.example.movieapplication.util.NetworkHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import retrofit2.Response


class MovieViewModel(app: Application) : AndroidViewModel(app) {
    private var movieRepository : MovieRepository
    //Popular Movies
    val popularMovies : MutableLiveData<AuthState<MovieResponse>> = MutableLiveData()
    var popularMoviesPage = 1
    var popularMovieResponse : MovieResponse? = null

    // Top Rated
    val topRatedMovies = MutableLiveData<AuthState<MovieResponse>>()
    var topRatedPage = 1
     var topRatedMovieResponse: MovieResponse? = null

    // Upcoming
    val upcomingMovies = MutableLiveData<AuthState<MovieResponse>>()
    var upcomingPage = 1
    var upcomingMovieResponse: MovieResponse? = null

    // Movie Details
    val movieDetails = MutableLiveData<AuthState<MovieDetailsResponse>>()

    // Genres
    val genres = MutableLiveData<AuthState<GenreResponse>>()

    // Search Movies
    val searchedMovies = MutableLiveData<AuthState<MovieResponse>>()
    var searchPage = 1
    var searchMovieResponse: MovieResponse? = null
    var newSearchQuery: String?=null
    var oldSearchQuery : String ?=null


    // Movies by Genre
    val moviesByGenre = MutableLiveData<AuthState<MovieResponse>>()
    var genrePage = 1
    var genreMovieResponse: MovieResponse? = null
    fun addToSaved(movie: Movie) = viewModelScope.launch {
        movieRepository.insert(movie)
    }

    fun getSavedMovies() = movieRepository.selectData()

    fun deleteMovie(movie: Movie) = viewModelScope.launch {
        movieRepository.delete(movie)
    }


    init {
        val db = MovieDatabase.getDatabase(app)
        movieRepository = MovieRepository(db!!)
        getPopularMovies()
        getTopRatedMovies()
        getUpcomingMovies()
        getGenreOfMovies()
    }
    fun getPopularMovies() {
        viewModelScope.launch(Dispatchers.IO) {
            NetworkHelper.safeApiCall(
                context = getApplication(),
                liveData = popularMovies,
                apiCall = { movieRepository.getPopularMovies(popularMoviesPage) },
                handleSuccess = { response ->
                    handlePopularMoviesResponse(response)
                }
            )
        }
    }
    fun getTopRatedMovies() {
        viewModelScope.launch(Dispatchers.IO) {
            NetworkHelper.safeApiCall(
                context = getApplication(),
                liveData = topRatedMovies,
                apiCall = { movieRepository.getTopRatedMovies(topRatedPage) },
                handleSuccess = { response ->
                    handleTopRatedMoviesResponse(response)
                }
            )
        }
    }
    fun getUpcomingMovies() {
        viewModelScope.launch(Dispatchers.IO) {
            NetworkHelper.safeApiCall(
                context = getApplication(),
                liveData = upcomingMovies,
                apiCall = { movieRepository.getUpcomingMovies(upcomingPage) },
                handleSuccess = { response ->
                    handleUpcomingMoviesResponse(response)
                }
            )
        }
    }
    fun getGenreOfMovies() {
        viewModelScope.launch(Dispatchers.IO) {
            NetworkHelper.safeApiCall(
                context = getApplication(),
                liveData = genres,
                apiCall = { movieRepository.getGenres() },
                handleSuccess = { response ->
                    handleGenreResponse(response)
                }
            )
        }
    }
    fun getSearchedMovies(searchQuery: String) {
        newSearchQuery = searchQuery
        viewModelScope.launch(Dispatchers.IO) {
            NetworkHelper.safeApiCall(
                context = getApplication(),
                liveData = searchedMovies,
                apiCall = { movieRepository.searchEveryNews(searchQuery,searchPage) },
                handleSuccess = { response ->
                    handleSearchNewsResponse(response)
                }
            )
        }
    }
    fun getMovieDetails(movieId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            NetworkHelper.safeApiCall(
                context = getApplication(),
                liveData = movieDetails,
                apiCall = { movieRepository.getMovieDetails(movieId) },
                handleSuccess = { response ->
                    handleMovieDetailsResponse(response)
                }
            )
        }
    }
    fun getMoviesByGenre(genreId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            NetworkHelper.safeApiCall(
                context = getApplication(),
                liveData = moviesByGenre,
                apiCall = { movieRepository.getMoviesByGenre(genreId, genrePage) },
                handleSuccess = { response ->
                    handleMoviesByGenreResponse(response)
                }
            )
        }
    }

    private fun handlePopularMoviesResponse(response: Response<MovieResponse>) : AuthState<MovieResponse>{
        if(response.isSuccessful){
            response.body()?.let { responseResult->
                popularMoviesPage++
                if (popularMovieResponse==null){
                    popularMovieResponse = responseResult
                } else{
                    val oldMovies = popularMovieResponse?.results
                    val newMovie = responseResult.results
                    oldMovies?.addAll(newMovie)
                }
                return AuthState.Success(popularMovieResponse ?: responseResult)
            }
        }
         val errorMessage = response.errorBody()?.string() ?: response.message() ?: "Unknown Error occurred"
        return AuthState.Error(null,errorMessage)
    }
    private fun handleTopRatedMoviesResponse(response: Response<MovieResponse>) : AuthState<MovieResponse>{
        if(response.isSuccessful){
            response.body()?.let { responseResult->
                topRatedPage++
                if (topRatedMovieResponse==null){
                    topRatedMovieResponse = responseResult
                } else{
                    val oldMovies = topRatedMovieResponse?.results
                    val newMovie = responseResult.results
                    oldMovies?.addAll(newMovie)
                }
                return AuthState.Success(topRatedMovieResponse ?: responseResult)
            }
        }
        val errorMessage = response.errorBody()?.string() ?: response.message() ?: "Unknown Error occurred"
        return AuthState.Error(null,errorMessage)
    }
    private fun handleUpcomingMoviesResponse(response: Response<MovieResponse>) : AuthState<MovieResponse>{
        if(response.isSuccessful){
            response.body()?.let { responseResult->
                upcomingPage++
                if (upcomingMovieResponse==null){
                    upcomingMovieResponse = responseResult
                } else{
                    val oldMovies = upcomingMovieResponse?.results
                    val newMovie = responseResult.results
                    oldMovies?.addAll(newMovie)
                }
                return AuthState.Success(upcomingMovieResponse ?: responseResult)
            }
        }
        val errorMessage = response.errorBody()?.string() ?: response.message() ?: "Unknown Error occurred"
        return AuthState.Error(null,errorMessage)
    }
    private fun handleGenreResponse(response: Response<GenreResponse>) : AuthState<GenreResponse>{
        if(response.isSuccessful){
            response.body()?.let { responseResult->
                return AuthState.Success(responseResult)
            }
        }
        val errorMessage = response.errorBody()?.string() ?: response.message() ?: "Unknown Error occurred"
        return AuthState.Error(null,errorMessage)
    }

    private fun handleSearchNewsResponse(response: Response<MovieResponse>) : AuthState<MovieResponse> {
        if(response.isSuccessful){
            response.body()?.let { responseResult->
                if(searchMovieResponse==null || oldSearchQuery!=newSearchQuery){
                    searchPage = 1
                    oldSearchQuery = newSearchQuery
                    searchMovieResponse = responseResult
                } else{
                    searchPage++
                    val oldArticles = searchMovieResponse?.results
                    val newArticles = responseResult.results
                    oldArticles?.addAll(newArticles)
                }
                return AuthState.Success(searchMovieResponse ?: responseResult )
            }
        }
        val errorMessage = response.errorBody()?.string() ?: response.message() ?: "Unknown Error occurred"
        return AuthState.Error(null,errorMessage)
    }
    private fun handleMovieDetailsResponse(response: Response<MovieDetailsResponse>): AuthState<MovieDetailsResponse> {
        if (response.isSuccessful) {
            response.body()?.let { detail ->
                return AuthState.Success(detail)
            }
        }
        val errorMessage = response.errorBody()?.string() ?: response.message() ?: "Unknown Error"
        return AuthState.Error(null, errorMessage)
    }
    private fun handleMoviesByGenreResponse(response: Response<MovieResponse>): AuthState<MovieResponse> {
        if (response.isSuccessful) {
            response.body()?.let { responseResult ->
                genrePage++
                if (genreMovieResponse == null) {
                    genreMovieResponse = responseResult
                } else {
                    val oldMovies = genreMovieResponse?.results
                    val newMovies = responseResult.results
                    oldMovies?.addAll(newMovies)
                }
                return AuthState.Success(genreMovieResponse ?: responseResult)
            }
        }

        val errorMessage = response.errorBody()?.string() ?: response.message() ?: "Unknown Error"
        return AuthState.Error(null, errorMessage)
    }

}
