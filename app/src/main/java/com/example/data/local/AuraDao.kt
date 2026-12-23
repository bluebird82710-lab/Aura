package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AuraDao {
  @Query("SELECT * FROM app_categories ORDER BY sortOrder ASC, name ASC")
  fun observeCategories(): Flow<List<AppCategoryEntity>>

  @Query("SELECT COUNT(*) FROM app_categories")
  suspend fun countCategories(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertCategory(category: AppCategoryEntity)

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertCategoriesIgnore(categories: List<AppCategoryEntity>)

  @Update
  suspend fun updateCategory(category: AppCategoryEntity)

  @Query("DELETE FROM app_categories WHERE id = :id")
  suspend fun deleteCategoryById(id: String)

  @Query("UPDATE app_placements SET categoryId = NULL WHERE categoryId = :categoryId")
  suspend fun clearCategoryFromPlacements(categoryId: String)

  @Query("UPDATE app_placements SET categoryId = :categoryId WHERE packageName IN (:packageNames)")
  suspend fun assignCategoryToPackages(categoryId: String, packageNames: List<String>)

  @Query("SELECT * FROM app_placements")
  fun observePlacements(): Flow<List<AppPlacementEntity>>

  @Query("SELECT * FROM app_placements WHERE packageName = :packageName LIMIT 1")
  suspend fun getPlacement(packageName: String): AppPlacementEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertPlacement(placement: AppPlacementEntity)

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertPlacementsIgnore(placements: List<AppPlacementEntity>)

  @Query("SELECT * FROM app_usage ORDER BY lastLaunchedAt DESC")
  fun observeUsage(): Flow<List<AppUsageEntity>>

  @Query("SELECT * FROM app_usage WHERE packageName = :packageName LIMIT 1")
  suspend fun getUsage(packageName: String): AppUsageEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertUsage(usage: AppUsageEntity)

  @Query("DELETE FROM app_usage WHERE packageName = :packageName")
  suspend fun deleteUsage(packageName: String)

  @Query("DELETE FROM app_usage")
  suspend fun clearAllUsage()
}
