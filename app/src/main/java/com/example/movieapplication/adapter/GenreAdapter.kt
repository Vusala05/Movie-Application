package com.example.movieapplication.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.AsyncListDiffer
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.example.movieapplication.databinding.ItemGenreBinding
import com.example.movieapplication.model.Genre

class GenreAdapter( private val onItemClick: (Genre) -> Unit): RecyclerView.Adapter<GenreAdapter.GenreHolder>() {

    private val differCallBack = object : DiffUtil.ItemCallback<Genre>() {
        override fun areItemsTheSame(oldItem: Genre, newItem: Genre): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Genre, newItem: Genre): Boolean {
            return oldItem == newItem
        }
    }
    val differ = AsyncListDiffer(this, differCallBack)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GenreHolder {
        val binding = ItemGenreBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return GenreHolder(binding)
    }

    override fun onBindViewHolder(holder: GenreHolder, position: Int) {
        val genre = differ.currentList[position]
        holder.binding.apply {
            genreName.text = genre.name
        }

        holder.itemView.setOnClickListener {
            onItemClick(genre)
        }
    }

    override fun getItemCount(): Int {
        return differ.currentList.size
    }

    class GenreHolder(val binding: ItemGenreBinding) : RecyclerView.ViewHolder(binding.root)
}
