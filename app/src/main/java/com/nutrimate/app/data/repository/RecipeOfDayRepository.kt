package com.nutrimate.app.data.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.nutrimate.app.data.remote.dto.MealDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.recipeOfDayDataStore by preferencesDataStore(name = "recipe_of_day")

data class RecipeOfDay(val mealId: String, val name: String, val imageUrl: String, val category: String)

class RecipeOfDayRepository(private val context: Context) {
    private val idKey = stringPreferencesKey("meal_id")
    private val nameKey = stringPreferencesKey("name")
    private val imageKey = stringPreferencesKey("image_url")
    private val categoryKey = stringPreferencesKey("category")
    val recipeOfDay: Flow<RecipeOfDay?> = context.recipeOfDayDataStore.data.map { p ->
        val id = p[idKey] ?: return@map null
        RecipeOfDay(id, p[nameKey].orEmpty(), p[imageKey].orEmpty(), p[categoryKey].orEmpty())
    }
    suspend fun save(meal: MealDto) { context.recipeOfDayDataStore.edit { p ->
        p[idKey] = meal.id; p[nameKey] = meal.name; p[imageKey] = meal.thumbnailUrl.orEmpty(); p[categoryKey] = meal.category.orEmpty()
    } }
}
