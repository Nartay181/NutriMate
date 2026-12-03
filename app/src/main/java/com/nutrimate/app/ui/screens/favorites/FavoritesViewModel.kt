package com.nutrimate.app.ui.screens.favorites

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.JsonSyntaxException
import com.nutrimate.app.data.local.AppDatabase
import com.nutrimate.app.data.local.FavoriteRecipeEntity
import com.nutrimate.app.data.repository.FavoritesFileRepository
import com.nutrimate.app.data.repository.FavoritesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.IOException

class FavoritesViewModel(application: Application) : AndroidViewModel(application) {

    private val favoriteRecipeDao = AppDatabase.getDatabase(application).favoriteRecipeDao()
    private val repository = FavoritesRepository(favoriteRecipeDao)
    private val fileRepository = FavoritesFileRepository(application, favoriteRecipeDao)

    // READ
    val favorites: StateFlow<List<FavoriteRecipeEntity>> = repository.favorites.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )
    // UPDATE
    fun updateFavorite(favorite: FavoriteRecipeEntity, note: String, rating: Int) {
        viewModelScope.launch { repository.updateFavorite(favorite, note, rating) }
    }
    // DELETE
    fun removeFavorite(mealId: String) {
        viewModelScope.launch { repository.removeFavorite(mealId) }
    }
    private val _fileMessage = MutableStateFlow<String?>(null)
    val fileMessage: StateFlow<String?> = _fileMessage.asStateFlow()

    fun exportFavorites(uri: Uri) {
        viewModelScope.launch {
            _fileMessage.value = try {
                val count = fileRepository.exportToFile(uri)
                "Exported $count recipes"
            } catch (e: IOException) {
                "Export failed: cannot write the file"
            }
        }
    }

    fun importFavorites(uri: Uri) {
        viewModelScope.launch {
            _fileMessage.value = try {
                val count = fileRepository.importFromFile(uri)
                "Imported $count recipes"
            } catch (e: IOException) {
                "Import failed:cannot read the file"
            } catch (e: JsonSyntaxException) {
                "Import failed:this is not a NutriMate favorites file"
            }
        }
    }
    fun clearFileMessage() {
        _fileMessage.value = null
    }
}