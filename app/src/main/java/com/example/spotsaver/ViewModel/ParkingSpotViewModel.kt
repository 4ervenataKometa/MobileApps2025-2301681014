package com.example.spotsaver.ViewModel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.example.spotsaver.Model.AppDatabase
import com.example.spotsaver.Model.ParkingSpot
import com.example.spotsaver.Repository.ParkingSpotRepository
import kotlinx.coroutines.launch

class ParkingSpotViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ParkingSpotRepository
    val allSpots: LiveData<List<ParkingSpot>>

    init {
        // Инициализиране на базата данни и репозиторито
        val parkingSpotDao = AppDatabase.Companion.getDatabase(application).parkingSpotDao()
        repository = ParkingSpotRepository(parkingSpotDao)
        allSpots = repository.allSpots
    }

    // Извикване на Create операция през корутина (на заден план)
    fun insert(spot: ParkingSpot) = viewModelScope.launch {
        repository.insert(spot)
    }

    // Извикване на Delete операция през корутина
    fun delete(spot: ParkingSpot) = viewModelScope.launch {
        repository.delete(spot)
    }

    fun update(spot: ParkingSpot) = viewModelScope.launch {
        repository.update(spot)
    }

}