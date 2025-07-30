package com.example.firebasecrud

import android.os.Bundle
import android.text.TextUtils
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.example.firebasecrud.R
import com.example.firebasecrud.model.Movie

class AddEditMovieActivity : AppCompatActivity() {

    private lateinit var editTextTitle: TextInputEditText
    private lateinit var editTextGenre: TextInputEditText
    private lateinit var editTextYear: TextInputEditText
    private lateinit var editTextDescription: TextInputEditText
    private lateinit var buttonSaveMovie: Button

    private lateinit var db: FirebaseFirestore
    private var currentMovie: Movie? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_edit_movie)

        db = Firebase.firestore

        editTextTitle = findViewById(R.id.editTextMovieTitle)
        editTextGenre = findViewById(R.id.editTextMovieGenre)
        editTextYear = findViewById(R.id.editTextMovieYear)
        editTextDescription = findViewById(R.id.editTextMovieDescription)
        buttonSaveMovie = findViewById(R.id.buttonSaveMovie)

        currentMovie = intent.getSerializableExtra("movie") as? Movie
        currentMovie?.let { movie ->
            editTextTitle.setText(movie.title)
            editTextGenre.setText(movie.genre)
            editTextYear.setText(movie.year.toString())
            editTextDescription.setText(movie.description)
            buttonSaveMovie.text = "Update Film"
        } ?: run {
            buttonSaveMovie.text = "Tambah Film"
        }

        buttonSaveMovie.setOnClickListener { saveMovie() }
    }

    private fun saveMovie() {
        val title = editTextTitle.text.toString().trim()
        val genre = editTextGenre.text.toString().trim()
        val yearString = editTextYear.text.toString().trim()
        val description = editTextDescription.text.toString().trim()

        if (TextUtils.isEmpty(title) || TextUtils.isEmpty(genre) || TextUtils.isEmpty(yearString) || TextUtils.isEmpty(description)) {
            Toast.makeText(this, "Mohon isi semua kolom.", Toast.LENGTH_SHORT).show()
            return
        }

        val year = yearString.toIntOrNull()
        if (year == null) {
            Toast.makeText(this, "Mohon masukkan tahun yang valid.", Toast.LENGTH_SHORT).show()
            return
        }

        val movieMap = hashMapOf(
            "title" to title,
            "genre" to genre,
            "year" to year,
            "description" to description
        )

        if (currentMovie == null) {
            db.collection("movies")
                .add(movieMap)
                .addOnSuccessListener {
                    Toast.makeText(this, "Film berhasil ditambahkan!", Toast.LENGTH_SHORT).show()
                    finish()
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this, "Error menambahkan film: ${e.message}", Toast.LENGTH_SHORT).show()
                }
        } else {
            currentMovie?.id?.let { movieId ->
                db.collection("movies").document(movieId)
                    .set(movieMap)
                    .addOnSuccessListener {
                        Toast.makeText(this, "Film berhasil diperbarui!", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(this, "Error memperbarui film: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
            }
        }
    }
}