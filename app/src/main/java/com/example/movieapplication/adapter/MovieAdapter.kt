package com.example.movieapplication.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.AsyncListDiffer
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.example.movieapplication.R
import com.bumptech.glide.Glide
import com.example.movieapplication.databinding.ItemMovieBinding
import com.example.movieapplication.model.Movie

class MovieAdapter( private val onItemClick: (Movie) -> Unit): RecyclerView.Adapter<MovieAdapter.MovieHolder>() {

    private val differCallBack = object : DiffUtil.ItemCallback<Movie>() {
        override fun areItemsTheSame(oldItem: Movie, newItem: Movie): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Movie, newItem: Movie): Boolean {
            return oldItem == newItem
        }
    }
    val differ = AsyncListDiffer(this, differCallBack)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MovieHolder {
        val binding = ItemMovieBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MovieHolder(binding)
    }

    override fun onBindViewHolder(holder: MovieHolder, position: Int) {
        val movie = differ.currentList[position]
        holder.binding.apply {
            movieTitle.text = movie.title
            Glide.with(holder.itemView.context)
                .load("https://image.tmdb.org/t/p/w500${movie.poster_path}")
                .placeholder(R.drawable.dark_blue)
                .error(R.drawable.dark_blue)
                .into(moviePoster)
        }

        holder.itemView.setOnClickListener {
            onItemClick(movie)
        }
    }

    override fun getItemCount(): Int {
        return differ.currentList.size
    }

    class MovieHolder(val binding: ItemMovieBinding) : RecyclerView.ViewHolder(binding.root)
}
