package com.nutrimate.app.navigation

object AppRoutes {
    const val HOME = "home"
    const val RECIPES = "recipes"
    const val RECIPES_WITH_CATEGORY = "recipes?category={category}"
    const val FAVORITES = "favorites"
    const val PROFILE = "profile"
    const val SETTINGS = "settings"
    const val MEAL_DETAILS = "details/{mealId}"

    fun recipes(category: String): String = "recipes?category=${android.net.Uri.encode(category)}"

    fun mealDetails(mealId: String): String =
        "meal_details/$mealId"
}
