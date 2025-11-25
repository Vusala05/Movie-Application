package com.example.movieapplication.repository

import com.example.movieapplication.database.MovieDatabase
import com.example.movieapplication.model.Movie
import com.example.movieapplication.retrofit.RetrofitInstance

class MovieRepository(val db:MovieDatabase){
    suspend fun insert(movie: Movie) = db.getMovieDao().insertData(movie)
    suspend fun delete(movie: Movie) = db.getMovieDao().deleteData(movie)
    fun selectData()= db.getMovieDao().selectData()

    suspend fun getGenres() = RetrofitInstance.api.getGenres()

    suspend fun getPopularMovies(page:Int) = RetrofitInstance.api.getPopularMovies(page = page)

    suspend fun getUpcomingMovies(page:Int) = RetrofitInstance.api.getUpcomingMovies(page = page)

    suspend fun getTopRatedMovies(page:Int) = RetrofitInstance.api.getTopRatedMovies(page = page)

    suspend fun searchEveryNews(q:String,page:Int)= RetrofitInstance.api.searchMovies(query = q, page = page)

    suspend fun getMoviesByGenre(genreId: Int,page: Int) = RetrofitInstance.api.getMoviesByGenre(genreId = genreId, page = page)

    suspend fun getMovieDetails(movieId: Int) = RetrofitInstance.api.getMovieDetails(movieId)
}
