package com.nutrimate.app.data.repository

import android.content.Context
import android.net.Uri
import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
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
    private val gson = Gson()

    suspend fun exportToFile(uri: Uri): Int = withContext(Dispatchers.IO) {
        val favorites = favoriteRecipeDao.getAllFavoritesOnce()
        val output = context.contentResolver.openOutputStream(uri)
            ?: throw IOException("Cannot open the file")

        output.use { it.write(gson.toJson(favorites).toByteArray()) }
        favorites.size
    }

    suspend fun importFromFile(uri: Uri): Int = withContext(Dispatchers.IO) {
        val input = context.contentResolver.openInputStream(uri)
            ?: throw IOException("Cannot open the file")
        val json = input.use { it.bufferedReader().readText() }
        val type = object : TypeToken<List<FavoriteRecipeEntity>>() {}.type
        val favorites: List<FavoriteRecipeEntity> = gson.fromJson(json, type) ?: emptyList()
        val validFavorites = favorites.filter { it.mealId.isNotBlank() && it.name.isNotBlank() }

        favoriteRecipeDao.insertFavorites(validFavorites)
        validFavorites.size
    }
}
