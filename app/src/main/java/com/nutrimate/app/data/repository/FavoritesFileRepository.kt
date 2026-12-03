package com.nutrimate.app.data.repository

import android.content.Context
import android.net.Uri
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.nutrimate.app.data.local.FavoriteRecipeDao
import com.nutrimate.app.data.local.FavoriteRecipeEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException


class FavoritesFileRepository(
    private val context: Context,
    private val favoriteRecipeDao: FavoriteRecipeDao
) {

    //Export
    private val gson = Gson()

    suspend fun exportToFile(uri: Uri): Int = withContext(Dispatchers.IO) {
        val favorites = favoriteRecipeDao.getAllFavoritesOnce()
        val json = gson.toJson(favorites)

        val outputStream = context.contentResolver.openOutputStream(uri)
            ?: throw IOException("Cannot open the file")
        outputStream.use { output ->
            output.write(json.toByteArray())
        }
        favorites.size
    }
//Import
    suspend fun importFromFile(uri: Uri): Int = withContext(Dispatchers.IO) {
        val inputStream = context.contentResolver.openInputStream(uri)
            ?: throw IOException("Cannot open the file")
        val json = inputStream.use { input ->
            input.bufferedReader().readText()
        }
        val listType = object : TypeToken<List<FavoriteRecipeEntity>>() {}.type
        val favorites: List<FavoriteRecipeEntity> = gson.fromJson(json, listType) ?: emptyList()

        val validFavorites = favorites.filter { favorite ->
            !favorite.mealId.isNullOrBlank() && !favorite.name.isNullOrBlank()
        }

        favoriteRecipeDao.insertFavorites(validFavorites)
        validFavorites.size
    }
}