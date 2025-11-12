package com.example.charactersito.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "characters")
data class Character(

    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val imageUrl: String?,
    val edad: String?,
    val estatura: String?,
    val ocupacion: String?,
    val especie: String?,
    val lore: String?,
    val descripcion: String?,
    val trivia: String?,
    val galleryImageUris: List<String> = emptyList()
)