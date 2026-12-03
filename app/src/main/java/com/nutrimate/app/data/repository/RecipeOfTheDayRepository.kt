package com.nutrimate.app.data.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.recipeOfTheDayDataStore by preferencesDataStore(
    name = "recipe_of_the_day"
)

data class RecipeOfTheDay(
    val id: String,
    val name: String,
    val imageUrl: String
)

class RecipeOfTheDayRepository(
    private val context: Context
) {
    private object Keys {
        val MEAL_ID = stringPreferencesKey("meal_id")
        val MEAL_NAME = stringPreferencesKey("meal_name")
        val MEAL_IMAGE = stringPreferencesKey("meal_image")
    }

    val recipeOfTheDay: Flow<RecipeOfTheDay?> =
        context.recipeOfTheDayDataStore.data.map { preferences ->
            val id = preferences[Keys.MEAL_ID]
            val name = preferences[Keys.MEAL_NAME]
            val image = preferences[Keys.MEAL_IMAGE].orEmpty()

            if (id.isNullOrBlank() || name.isNullOrBlank()) {
                null
            } else {
                RecipeOfTheDay(
                    id = id,
                    name = name,
                    imageUrl = image
                )
            }
        }

    suspend fun saveRecipe(
        id: String,
        name: String,
        imageUrl: String
    ) {
        context.recipeOfTheDayDataStore.edit { preferences ->
            preferences[Keys.MEAL_ID] = id
            preferences[Keys.MEAL_NAME] = name
            preferences[Keys.MEAL_IMAGE] = imageUrl
        }
    }
}