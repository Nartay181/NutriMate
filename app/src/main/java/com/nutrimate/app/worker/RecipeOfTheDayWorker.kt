package com.nutrimate.app.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.nutrimate.app.data.repository.MealRepository
import java.io.IOException
import retrofit2.HttpException
import com.nutrimate.app.data.repository.RecipeOfTheDayRepository

class RecipeOfTheDayWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {
    private val mealRepository = MealRepository()
    private val recipeOfTheDayRepository = RecipeOfTheDayRepository(appContext)

    override suspend fun doWork(): Result {
        return try {
            val meal = mealRepository.getRandomMeal()

            if (meal == null ||
                meal.id.isBlank() ||
                meal.name.isBlank()
            ) {
                Result.failure()
            } else {
                recipeOfTheDayRepository.saveRecipe(
                    id = meal.id.trim(),
                    name = meal.name.trim(),
                    imageUrl = meal.thumbnailUrl.orEmpty().trim()
                )

                Result.success()
            }

        } catch (e: IOException) {
            Result.retry()
        } catch (e: HttpException) {
            if (e.code() == 429 || e.code() >= 500) {
                Result.retry()
            } else {
                Result.failure()
            }
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) {
                throw e
            }
            Result.failure()
        }
    }
}