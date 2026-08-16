package com.example.data.repository

import com.example.data.local.MeltingSlipDao
import com.example.data.local.MeltingSlipEntity
import kotlinx.coroutines.flow.Flow

class MeltingRepository(private val dao: MeltingSlipDao) {
    val allSlips: Flow<List<MeltingSlipEntity>> = dao.getAllSlips()

    suspend fun saveSlip(slip: MeltingSlipEntity): Long {
        return dao.insertSlip(slip)
    }

    suspend fun deleteSlip(id: Long) {
        dao.deleteSlipById(id)
    }

    suspend fun clearAllSlips() {
        dao.deleteAllSlips()
    }
}
