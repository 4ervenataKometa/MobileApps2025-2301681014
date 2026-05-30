package com.example.spotsaver.Repository

import androidx.lifecycle.LiveData
import com.example.spotsaver.Model.ParkingSpot
import com.example.spotsaver.Model.ParkingSpotDao

class ParkingSpotRepository(private val parkingSpotDao: ParkingSpotDao) {

    // Вземане на всички места (Read функционалност)
    val allSpots: LiveData<List<ParkingSpot>> = parkingSpotDao.getAllSpots()

    // Вмъкване на място (Create функционалност)
    suspend fun insert(spot: ParkingSpot) {
        parkingSpotDao.insertSpot(spot)
    }

    // Изтриване на място (Delete функционалност)
    suspend fun delete(spot: ParkingSpot) {
        parkingSpotDao.deleteSpot(spot)
    }

    suspend fun update(spot: ParkingSpot) {
        parkingSpotDao.updateSpot(spot)
    }

}