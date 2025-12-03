package com.example.movieapplication.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.AsyncListDiffer
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.example.movieapplication.R
import com.example.movieapplication.databinding.ItemGenreBinding
import com.example.movieapplication.model.Genre

class GenreAdapter(private val onItemClick: (Genre) -> Unit) : RecyclerView.Adapter<GenreAdapter.GenreHolder>() {

    private val differCallBack = object : DiffUtil.ItemCallback<Genre>() {
        override fun areItemsTheSame(oldItem: Genre, newItem: Genre): Boolean {
            return oldItem.id == newItem.id
        }
        override fun areContentsTheSame(oldItem: Genre, newItem: Genre): Boolean {
            return oldItem == newItem
        }
    }
    val differ = AsyncListDiffer(this, differCallBack)
    private var selectedPosition = 0

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GenreHolder {
        val binding = ItemGenreBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return GenreHolder(binding)
    }

    override fun onBindViewHolder(holder: GenreHolder, position: Int) {
        val pos = holder.bindingAdapterPosition
        if (pos == RecyclerView.NO_POSITION) return

        val genre = differ.currentList[pos]

        holder.binding.genreName.text = genre.name

        if (pos == selectedPosition) {
            holder.itemView.background = ContextCompat.getDrawable(holder.itemView.context, R.drawable.chosen_genre)

            holder.binding.genreName.setTextColor(ContextCompat.getColor(holder.itemView.context, android.R.color.black))
        }
        else {
            holder.itemView.background = ContextCompat.getDrawable(holder.itemView.context, R.drawable.genre_item)

            holder.binding.genreName.setTextColor(ContextCompat.getColor(holder.itemView.context, android.R.color.white))
        }

        holder.itemView.setOnClickListener {
            val previous = selectedPosition
            selectedPosition = pos

            notifyItemChanged(previous)
            notifyItemChanged(selectedPosition)

            onItemClick(genre)
        }
    }


    override fun getItemCount() = differ.currentList.size

    class GenreHolder(val binding: ItemGenreBinding) : RecyclerView.ViewHolder(binding.root)
}


