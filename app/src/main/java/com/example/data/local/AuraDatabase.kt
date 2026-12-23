package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
  entities = [
    AppCategoryEntity::class,
    AppPlacementEntity::class,
    AppUsageEntity::class,
  ],
  version = 1,
  exportSchema = false,
)
abstract class AuraDatabase : RoomDatabase() {
  abstract fun auraDao(): AuraDao

  companion object {
    @Volatile private var instance: AuraDatabase? = null

    fun getInstance(context: Context): AuraDatabase =
      instance ?: synchronized(this) {
        instance ?: Room.databaseBuilder(
          context.applicationContext,
          AuraDatabase::class.java,
          "aura_launcher.db",
        ).build().also { instance = it }
      }

    val defaultCategories: List<AppCategoryEntity> = listOf(
      AppCategoryEntity(
        id = "cat_essentials",
        name = "Essentials",
        iconKey = "STAR",
        colorKey = "CYAN",
        sortOrder = 0,
        isPinnedToHome = true,
        isDefault = true,
      ),
      AppCategoryEntity(
        id = "cat_social",
        name = "Social",
        iconKey = "CHAT",
        colorKey = "VIOLET",
        sortOrder = 1,
        isPinnedToHome = true,
        isDefault = true,
      ),
      AppCategoryEntity(
        id = "cat_media",
        name = "Media",
        iconKey = "MEDIA",
        colorKey = "ROSE",
        sortOrder = 2,
        isPinnedToHome = true,
        isDefault = true,
      ),
      AppCategoryEntity(
        id = "cat_tools",
        name = "Tools",
        iconKey = "TOOLS",
        colorKey = "EMERALD",
        sortOrder = 3,
        isPinnedToHome = true,
        isDefault = true,
      ),
      AppCategoryEntity(
        id = "cat_work",
        name = "Work",
        iconKey = "WORK",
        colorKey = "AMBER",
        sortOrder = 4,
        isPinnedToHome = false,
        isDefault = true,
      ),
      AppCategoryEntity(
        id = "cat_games",
        name = "Games",
        iconKey = "GAMES",
        colorKey = "ORANGE",
        sortOrder = 5,
        isPinnedToHome = false,
        isDefault = true,
      ),
    )
  }
}
