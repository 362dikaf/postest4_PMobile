package com.dika_362.postest4.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Delete
import androidx.room.Update

@Dao
interface WargaDao {
    @Insert
    suspend fun insertWarga(warga: Warga)

    @Query("SELECT * FROM warga ORDER BY id ASC")
    suspend fun getAllWarga(): List<Warga>

    @Query("DELETE FROM warga")
    suspend fun deleteAll()

    @Update
    suspend fun updateWarga(warga: Warga)

    @Delete
    suspend fun deleteWarga(warga: Warga)
}