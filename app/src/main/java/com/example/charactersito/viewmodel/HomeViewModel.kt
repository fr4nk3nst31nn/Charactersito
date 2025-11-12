package com.example.charactersito.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.charactersito.data.AppDatabase
import com.example.charactersito.data.Character
import com.example.charactersito.model.CharacterRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: CharacterRepository

    private val _searchQuery = MutableStateFlow("")

    val searchQuery = _searchQuery.asStateFlow()

    private val _characters = MutableStateFlow<List<Character>>(emptyList())

    val characters = _characters.asStateFlow()

    private val _selectionMode = MutableStateFlow(false)

    val selectionMode = _selectionMode.asStateFlow()

    private val _selectedIds = MutableStateFlow<Set<Int>>(emptySet())

    val selectedIds = _selectedIds.asStateFlow()

    init {
        val characterDao = AppDatabase.getDatabase(application).characterDao()
        repository = CharacterRepository(characterDao)

        viewModelScope.launch {
            repository.allCharacters
                .combine(searchQuery) { chars, query ->
                    if (query.isBlank()) {
                        chars
                    } else {
                        chars.filter {
                            it.name.contains(query, ignoreCase = true)
                        }
                    }
                }
                .collect { _characters.value = it }
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun toggleSelection(characterId: Int) {
        val currentSelected = _selectedIds.value.toMutableSet()
        if (currentSelected.contains(characterId)) {
            currentSelected.remove(characterId)
        } else {
            currentSelected.add(characterId)
        }
        _selectedIds.value = currentSelected
        _selectionMode.value = currentSelected.isNotEmpty()
    }

    fun clearSelection() {
        _selectedIds.value = emptySet()
        _selectionMode.value = false
    }

    fun deleteSelectedCharacters() {
        viewModelScope.launch {
            val charactersToDelete = _characters.value.filter {
                _selectedIds.value.contains(it.id)
            }
            charactersToDelete.forEach {
                repository.deleteCharacter(it)
            }
            clearSelection()
        }
    }
}