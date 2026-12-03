package com.nutrimate.app.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.nutrimate.app.data.repository.MealRepository
import com.nutrimate.app.data.repository.RecipeOfDayRepository
import java.io.IOException

class RecipeOfTheDayWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result = try {
        MealRepository().getRandomMeal()?.let { RecipeOfDayRepository(applicationContext).save(it) }
        Result.success()
    } catch (_: IOException) { Result.retry() } catch (_: Exception) { Result.retry() }
}
