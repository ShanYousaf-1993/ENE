package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface MenuDao {

    @Query("SELECT * FROM menu_items ORDER BY sortOrder ASC, name ASC")
    fun observeAllMenu(): Flow<List<MenuItemEntity>>

    @Query("SELECT COUNT(*) FROM menu_items")
    suspend fun getCount(): Int

    @Query("SELECT * FROM menu_items ORDER BY sortOrder ASC, name ASC")
    suspend fun getAllSnapshot(): List<MenuItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: MenuItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<MenuItemEntity>)

    @Query("DELETE FROM menu_items WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM menu_items")
    suspend fun clearAll()

    @Transaction
    suspend fun replaceAllMenu(items: List<MenuItemEntity>) {
        clearAll()
        upsertAll(items)
    }
}
