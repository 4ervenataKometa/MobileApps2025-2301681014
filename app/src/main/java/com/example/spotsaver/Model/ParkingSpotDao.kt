package com.example.spotsaver.Model

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface ParkingSpotDao {

    // Четене (Read) - Взема всички паркоместа от базата
    @Query("SELECT * FROM parking_spots")
    fun getAllSpots(): LiveData<List<ParkingSpot>>

    // Създаване (Create) - Добавя ново паркомясто
    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insertSpot(spot: ParkingSpot)

    // Изтриване (Delete) - Изтрива конкретно паркомясто
    @Delete
    suspend fun deleteSpot(spot: ParkingSpot)

    @Update
    suspend fun updateSpot(spot: ParkingSpot)

}