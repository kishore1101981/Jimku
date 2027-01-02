package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.nutritionDataStore by preferencesDataStore(name = "nutrition_prefs")

data class NutritionSettings(
    val autoLogEnabled: Boolean = true,
    val dailyCalorieGoal: Int = 2200,
    val dailyProteinGoal: Int = 160,
    val dailyCarbsGoal: Int = 240,
    val dailyFatGoal: Int = 70,
    val dailyFiberGoal: Int = 30
)

object NutritionPrefs {
    private val KEY_AUTO_LOG = booleanPreferencesKey("auto_log_scanned_meals")
    private val KEY_CAL_GOAL = intPreferencesKey("daily_calorie_goal")
    private val KEY_PROTEIN_GOAL = intPreferencesKey("daily_protein_goal")
    private val KEY_CARBS_GOAL = intPreferencesKey("daily_carbs_goal")
    private val KEY_FAT_GOAL = intPreferencesKey("daily_fat_goal")
    private val KEY_FIBER_GOAL = intPreferencesKey("daily_fiber_goal")

    fun observe(context: Context): Flow<NutritionSettings> =
        context.applicationContext.nutritionDataStore.data.map { prefs ->
            NutritionSettings(
                autoLogEnabled = prefs[KEY_AUTO_LOG] ?: true,
                dailyCalorieGoal = (prefs[KEY_CAL_GOAL] ?: 2200).coerceIn(800, 10000),
                dailyProteinGoal = (prefs[KEY_PROTEIN_GOAL] ?: 160).coerceIn(20, 500),
                dailyCarbsGoal = (prefs[KEY_CARBS_GOAL] ?: 240).coerceIn(20, 800),
                dailyFatGoal = (prefs[KEY_FAT_GOAL] ?: 70).coerceIn(15, 300),
                dailyFiberGoal = (prefs[KEY_FIBER_GOAL] ?: 30).coerceIn(5, 150)
            )
        }

    suspend fun setAutoLogEnabled(context: Context, enabled: Boolean) {
        context.applicationContext.nutritionDataStore.edit { prefs ->
            prefs[KEY_AUTO_LOG] = enabled
        }
    }

    suspend fun updateGoals(
        context: Context,
        calories: Int,
        protein: Int,
        carbs: Int,
        fat: Int,
        fiber: Int
    ) {
        context.applicationContext.nutritionDataStore.edit { prefs ->
            prefs[KEY_CAL_GOAL] = calories.coerceIn(800, 10000)
            prefs[KEY_PROTEIN_GOAL] = protein.coerceIn(20, 500)
            prefs[KEY_CARBS_GOAL] = carbs.coerceIn(20, 800)
            prefs[KEY_FAT_GOAL] = fat.coerceIn(15, 300)
            prefs[KEY_FIBER_GOAL] = fiber.coerceIn(5, 150)
        }
    }
}
