package com.example.charactersito.model

import com.example.charactersito.data.Character
import com.example.charactersito.data.CharacterDao
import kotlinx.coroutines.flow.Flow

class CharacterRepository(private val characterDao: CharacterDao) {

    val allCharacters: Flow<List<Character>> = characterDao.getAllCharacters()

    suspend fun insertCharacter(character: Character) {
        characterDao.insertCharacter(character)
    }

    suspend fun getCharacterById(id: Int): Character? {
        return characterDao.getCharacterById(id)
    }

    suspend fun deleteCharacter(character: Character) {
        characterDao.deleteCharacter(character)
    }
}