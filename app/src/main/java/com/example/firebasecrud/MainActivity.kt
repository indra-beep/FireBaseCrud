package com.example.firebasecrud

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.example.firebasecrud.R
import com.example.firebasecrud.adapter.MovieAdapter
import com.example.firebasecrud.model.Movie
//Pengerjaan terakhir : 22/10/2025 17:00
//NIM                 : 10122343
//NAMA                : Indra Permana
//KELAS               : PA-4
class MainActivity : AppCompatActivity() {

    private lateinit var recyclerViewMovies: RecyclerView
    private lateinit var movieAdapter: MovieAdapter
    private var movieList: MutableList<Movie> = ArrayList()
    private lateinit var db: FirebaseFirestore
    private var firestoreListener: ListenerRegistration? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        setSupportActionBar(findViewById(R.id.toolbar))

        recyclerViewMovies = findViewById(R.id.recyclerViewMovies)
        val fabAddMovie: FloatingActionButton = findViewById(R.id.fabAddMovie)

        db = Firebase.firestore
        movieAdapter = MovieAdapter()
        recyclerViewMovies.layoutManager = LinearLayoutManager(this)
        recyclerViewMovies.adapter = movieAdapter

        fabAddMovie.setOnClickListener {
            val intent = Intent(this, AddEditMovieActivity::class.java)
            startActivity(intent)
        }

        movieAdapter.setOnItemClickListener(object : MovieAdapter.OnItemClickListener {
            override fun onItemClick(movie: Movie) {
                // Untuk mengedit, klik pada item (bukan ikon hapus)
                val intent = Intent(this@MainActivity, AddEditMovieActivity::class.java)
                intent.putExtra("movie", movie)
                startActivity(intent)
            }

            override fun onDeleteClick(movie: Movie) {
                // Memunculkan dialog konfirmasi saat ikon hapus diklik
                showDeleteDialog(movie)
            }
        })

        loadMovies()
    }

    private fun loadMovies() {
        firestoreListener = db.collection("movies")
            .orderBy("title")
            .addSnapshotListener { value, error ->
                if (error != null) {
                    Toast.makeText(this, "Error memuat film: ${error.message}", Toast.LENGTH_SHORT).show()
                    return@addSnapshotListener
                }

                movieList.clear()
                if (value != null) {
                    for (doc in value.documents) {
                        val movie = doc.toObject(Movie::class.java)
                        if (movie != null) {
                            movie.id = doc.id
                            movieList.add(movie)
                        }
                    }
                }
                movieAdapter.setMovies(movieList)
            }
    }

    private fun showDeleteDialog(movie: Movie) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Film")
            .setMessage("Apakah Anda yakin ingin menghapus '${movie.title}'?")
            .setPositiveButton("Hapus") { _, _ -> deleteMovie(movie) }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun deleteMovie(movie: Movie) {
        db.collection("movies").document(movie.id)
            .delete()
            .addOnSuccessListener {
                Toast.makeText(this, "Film berhasil dihapus!", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error menghapus film: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    override fun onDestroy() {
        super.onDestroy()
        firestoreListener?.remove()
    }
}