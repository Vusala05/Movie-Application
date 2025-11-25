package com.example.movieapplication.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.movieapplication.databinding.VideoItemBinding
import com.example.movieapplication.model.Video

class VideoAdapter(
    private val videos: List<Video>,
    private val onClick: (Video) -> Unit
) : RecyclerView.Adapter<VideoAdapter.VideoViewHolder>() {

    inner class VideoViewHolder(val binding: VideoItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VideoViewHolder {
        return VideoViewHolder(
            VideoItemBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun getItemCount() = videos.size

    override fun onBindViewHolder(holder: VideoViewHolder, position: Int) {
        val video = videos[position]
        holder.binding.apply {

            videoName.text = video.name
            videoType.text = video.type

            // YouTube thumbnail
            val thumbnailUrl = "https://img.youtube.com/vi/${video.key}/0.jpg"
            Glide.with(root.context)
                .load(thumbnailUrl)
                .into(videoThumbnail)

            root.setOnClickListener {
                onClick(video)
            }
        }
    }
}
