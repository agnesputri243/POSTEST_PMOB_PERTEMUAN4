package com.agnes.postest4pmob.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface WargaDao {
    @Insert
    suspend fun insert(warga: Warga)

    @Query("SELECT * FROM warga ORDER BY id ASC")
    suspend fun getAll(): List<Warga>

    @Query("DELETE FROM warga")
    suspend fun deleteAll()
}