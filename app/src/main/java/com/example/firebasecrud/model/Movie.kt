package com.example.firebasecrud.model

import com.google.firebase.firestore.Exclude
import java.io.Serializable

data class Movie(
    @get:Exclude var id: String = "", // Gunakan @get:Exclude agar tidak dipetakan langsung oleh Firestore
    var title: String = "",
    var genre: String = "",
    var year: Int = 0,
    var description: String = ""
) : Serializable