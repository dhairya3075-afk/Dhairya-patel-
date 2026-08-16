package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MeltingSlipDao {
    @Query("SELECT * FROM melting_slips ORDER BY timestamp DESC")
    fun getAllSlips(): Flow<List<MeltingSlipEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSlip(slip: MeltingSlipEntity): Long

    @Query("DELETE FROM melting_slips WHERE id = :id")
    suspend fun deleteSlipById(id: Long)

    @Query("DELETE FROM melting_slips")
    suspend fun deleteAllSlips()
}
