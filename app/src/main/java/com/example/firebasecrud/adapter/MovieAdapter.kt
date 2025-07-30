package com.example.firebasecrud.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView
import com.example.firebasecrud.R
import com.example.firebasecrud.model.Movie

class MovieAdapter : RecyclerView.Adapter<MovieAdapter.MovieViewHolder>() {

    private var movieList: List<Movie> = ArrayList()
    private var listener: OnItemClickListener? = null

    interface OnItemClickListener {
        fun onItemClick(movie: Movie)
        fun onDeleteClick(movie: Movie) // Menambahkan listener khusus untuk hapus
    }

    fun setOnItemClickListener(listener: OnItemClickListener) {
        this.listener = listener
    }

    fun setMovies(movies: List<Movie>) {
        this.movieList = movies
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MovieViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_movie, parent, false)
        return MovieViewHolder(view)
    }

    override fun onBindViewHolder(holder: MovieViewHolder, position: Int) {
        val currentMovie = movieList[position]
        holder.textViewTitle.text = currentMovie.title
        holder.textViewGenre.text = "Genre: ${currentMovie.genre}" // Format lebih baik
        holder.textViewYear.text = "Year: ${currentMovie.year}" // Format lebih baik
        holder.textViewDescription.text = currentMovie.description

        holder.itemView.setOnClickListener {
            listener?.onItemClick(currentMovie)
        }

        // Handle click pada ikon hapus
        holder.imageViewDelete.setOnClickListener {
            listener?.onDeleteClick(currentMovie)
        }
    }

    override fun getItemCount(): Int {
        return movieList.size
    }

    fun getMovieAt(position: Int): Movie {
        return movieList[position]
    }

    class MovieViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val textViewTitle: TextView = itemView.findViewById(R.id.textViewMovieTitle)
        val textViewGenre: TextView = itemView.findViewById(R.id.textViewMovieGenre)
        val textViewYear: TextView = itemView.findViewById(R.id.textViewMovieYear)
        val textViewDescription: TextView = itemView.findViewById(R.id.textViewMovieDescription)
        val imageViewDelete: ImageView = itemView.findViewById(R.id.imageViewDelete) // Ikon hapus
        val cardView: MaterialCardView = itemView as MaterialCardView
    }
}