package com.example.charactersito.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.charactersito.data.AppDatabase
import com.example.charactersito.data.Character
import com.example.charactersito.model.CharacterRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileUiState(
    val id: Int = 0,
    val nombre: String = "",
    val imagenUri: String? = null,
    val edad: String = "",
    val estatura: String = "",
    val ocupacion: String = "",
    val especie: String = "",
    val lore: String = "",
    val descripcion: String = "",
    val trivia: String = "",
    val isEditing: Boolean = false,
    val isNewProfile: Boolean = false,
    val nombreError: String? = null,
    val imageSizeError: Boolean = false,
    val galleryImageUris: List<String> = emptyList(),
    val isFullScreenGalleryOpen: Boolean = false,
    val fullScreenGalleryInitialIndex: Int = 0
)

class ProfileViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: CharacterRepository

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState = _uiState.asStateFlow()

    init {
        val characterDao = AppDatabase.getDatabase(application).characterDao()
        repository = CharacterRepository(characterDao)
    }

    fun loadProfile(characterId: Int) {
        if (characterId == -1) {
            _uiState.value = ProfileUiState(
                id = 0,
                nombre = "",
                imagenUri = null,
                edad = "",
                estatura = "",
                ocupacion = "",
                especie = "",
                lore = "",
                descripcion = "",
                trivia = "",
                isEditing = true,
                isNewProfile = true,
                nombreError = null,
                imageSizeError = false,
                galleryImageUris = emptyList()
            )
        } else {
            viewModelScope.launch {
                val char = repository.getCharacterById(characterId)
                if (char != null) {
                    _uiState.value = ProfileUiState(
                        id = char.id,
                        nombre = char.name,
                        imagenUri = char.imageUrl,
                        edad = char.edad ?: "",
                        estatura = char.estatura ?: "",
                        ocupacion = char.ocupacion ?: "",
                        especie = char.especie ?: "",
                        lore = char.lore ?: "",
                        descripcion = char.descripcion ?: "",
                        trivia = char.trivia ?: "",
                        isEditing = false,
                        isNewProfile = false,
                        galleryImageUris = char.galleryImageUris
                    )
                }
            }
        }
    }
    fun toggleEditMode(isEditing: Boolean) {
        _uiState.update { it.copy(isEditing = isEditing) }
    }

    fun onNombreChange(nombre: String) {
        _uiState.update {
            it.copy(
                nombre = nombre,
                nombreError = if (nombre.isBlank()) "El nombre es obligatorio" else null
            )
        }
    }

    fun onEdadChange(edad: String) { _uiState.update { it.copy(edad = edad) } }
    fun onEstaturaChange(estatura: String) { _uiState.update { it.copy(estatura = estatura) } }
    fun onOcupacionChange(ocupacion: String) { _uiState.update { it.copy(ocupacion = ocupacion) } }
    fun onEspecieChange(especie: String) { _uiState.update { it.copy(especie = especie) } }
    fun onLoreChange(lore: String) { _uiState.update { it.copy(lore = lore) } }
    fun onDescripcionChange(descripcion: String) { _uiState.update { it.copy(descripcion = descripcion) } }
    fun onTriviaChange(trivia: String) { _uiState.update { it.copy(trivia = trivia) } }

    fun onImageSelected(uri: Uri, imageSize: Long) {
        val maxSize = 5 * 1024 * 1024
        if (imageSize > maxSize) {
            _uiState.update { it.copy(imageSizeError = true) }
        } else {
            _uiState.update { it.copy(imagenUri = uri.toString(), imageSizeError = false) }
        }
    }

    fun onImageRemoved() {
        _uiState.update { it.copy(imagenUri = null) }
    }

    fun onGalleryImagesSelected(uris: List<Uri>) {
        val uriStrings = uris.map { it.toString() }
        _uiState.update {
            it.copy(galleryImageUris = it.galleryImageUris + uriStrings)
        }
    }

    fun onGalleryImageRemove(uriString: String) {
        _uiState.update {
            it.copy(galleryImageUris = it.galleryImageUris - uriString)
        }
    }

    fun openFullScreenGallery(index: Int) {
        _uiState.update {
            it.copy(
                isFullScreenGalleryOpen = true,
                fullScreenGalleryInitialIndex = index
            )
        }
    }

    fun closeFullScreenGallery() {
        _uiState.update { it.copy(isFullScreenGalleryOpen = false) }
    }

    fun saveCharacter(onSaveFinished: () -> Unit) {
        if (_uiState.value.nombre.isBlank()) {
            _uiState.update { it.copy(nombreError = "El nombre es obligatorio") }
            return
        }

        viewModelScope.launch {
            val currentState = _uiState.value
            val character = Character(
                id = if (currentState.isNewProfile) 0 else currentState.id,
                name = currentState.nombre.trim(),
                imageUrl = currentState.imagenUri,
                edad = currentState.edad.trim().takeIf { it.isNotEmpty() },
                estatura = currentState.estatura.trim().takeIf { it.isNotEmpty() },
                ocupacion = currentState.ocupacion.trim().takeIf { it.isNotEmpty() },
                especie = currentState.especie.trim().takeIf { it.isNotEmpty() },
                lore = currentState.lore.trim().takeIf { it.isNotEmpty() },
                descripcion = currentState.descripcion.trim().takeIf { it.isNotEmpty() },
                trivia = currentState.trivia.trim().takeIf { it.isNotEmpty() },
                galleryImageUris = currentState.galleryImageUris
            )
            repository.insertCharacter(character)
            onSaveFinished()
        }
    }

    fun deleteCharacter(onDeleteFinished: () -> Unit) {
        viewModelScope.launch {
            val currentState = _uiState.value
            if (!currentState.isNewProfile) {
                val character = Character(
                    id = currentState.id,
                    name = currentState.nombre,
                    imageUrl = currentState.imagenUri,
                    edad = currentState.edad,
                    estatura = currentState.estatura,
                    ocupacion = currentState.ocupacion,
                    especie = currentState.especie,
                    lore = currentState.lore,
                    descripcion = currentState.descripcion,
                    trivia = currentState.trivia,
                    galleryImageUris = currentState.galleryImageUris
                )
                repository.deleteCharacter(character)
                onDeleteFinished()
            }
        }
    }
}