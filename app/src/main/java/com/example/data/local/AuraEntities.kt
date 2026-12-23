package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_categories")
data class AppCategoryEntity(
  @PrimaryKey val id: String,
  val name: String,
  val iconKey: String,
  val colorKey: String,
  val sortOrder: Int,
  val isPinnedToHome: Boolean,
  val isDefault: Boolean = false,
)

@Entity(tableName = "app_placements")
data class AppPlacementEntity(
  @PrimaryKey val packageName: String,
  val categoryId: String?,
  val isFavorite: Boolean = false,
  val isPinnedDock: Boolean = false,
  val isHidden: Boolean = false,
)

@Entity(tableName = "app_usage")
data class AppUsageEntity(
  @PrimaryKey val packageName: String,
  val launchCount: Int = 0,
  val lastLaunchedAt: Long = 0L,
)
