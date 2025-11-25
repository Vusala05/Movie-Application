package com.example.movieapplication.model

data class Video(
    val id: String,
    val key: String,      // YouTube key
    val name: String,     // trailer adı
    val site: String,     // YouTube
    val type: String      // Trailer, Teaser
)