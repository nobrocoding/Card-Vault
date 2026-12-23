package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PassDao {
    @Query("SELECT * FROM passes ORDER BY isPinned DESC, createdAt DESC")
    fun getAllPasses(): Flow<List<PassEntity>>

    @Query("SELECT * FROM passes ORDER BY isPinned DESC, createdAt DESC")
    suspend fun getPassesList(): List<PassEntity>

    @Query("SELECT * FROM passes WHERE id = :id LIMIT 1")
    suspend fun getPassById(id: Long): PassEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPass(pass: PassEntity): Long

    @Update
    suspend fun updatePass(pass: PassEntity)

    @Query("UPDATE passes SET isPinned = :isPinned WHERE id = :id")
    suspend fun updatePinned(id: Long, isPinned: Boolean)

    @Delete
    suspend fun deletePass(pass: PassEntity)

    @Query("DELETE FROM passes WHERE id = :id")
    suspend fun deletePassById(id: Long)

    @Query("DELETE FROM passes")
    suspend fun deleteAllPasses()

    @Query("SELECT COUNT(*) FROM passes")
    suspend fun getCount(): Int
}
