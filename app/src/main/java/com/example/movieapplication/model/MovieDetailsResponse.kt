package com.example.movieapplication.model

data class MovieDetailsResponse(
val id: Int,
val title: String,
val overview: String,
val poster_path: String?,
val backdrop_path: String?,
val vote_average: Double,
val release_date: String,
val videos: VideoResponse
)