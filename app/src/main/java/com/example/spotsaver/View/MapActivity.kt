package com.example.spotsaver.View

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.lifecycle.ViewModelProvider
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.material.button.MaterialButton
import com.example.spotsaver.R

class MapActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var mMap: GoogleMap
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var viewModel: com.example.spotsaver.ViewModel.ParkingSpotViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_map)

        // Инициализиране на ViewModel и GPS клиента
        viewModel = ViewModelProvider(this)[com.example.spotsaver.ViewModel.ParkingSpotViewModel::class.java]
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        // Зареждане на картата
        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.mapFragment) as SupportMapFragment
        mapFragment.getMapAsync(this)

        // Настройка на бутона за запазване на локация
        val btnSave = findViewById<MaterialButton>(R.id.btnSaveCurrentLocation)
        btnSave.setOnClickListener {
            saveCurrentLocation()
        }
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap
        checkLocationPermission()

        // Вземаме координатите, ако идваме от клик в списъка
        val savedLat = intent.getDoubleExtra("LATITUDE", 0.0)
        val savedLng = intent.getDoubleExtra("LONGITUDE", 0.0)
        val savedTitle = intent.getStringExtra("TITLE")

        // Ако има запазени координати, показваме маркера директно
        if (savedLat != 0.0 && savedLng != 0.0) {
            val savedLatLng = LatLng(savedLat, savedLng)
            mMap.clear()
            mMap.addMarker(MarkerOptions().position(savedLatLng).title(savedTitle ?: "Запазено място"))
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(savedLatLng, 16f))

            // Скриваме бутона за записване, тъй като само разглеждаме
            findViewById<com.google.android.material.button.MaterialButton>(R.id.btnSaveCurrentLocation).visibility = android.view.View.GONE
        }
    }

    private fun checkLocationPermission() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), 1000)
            return
        }
        mMap.isMyLocationEnabled = true
    }

    private fun saveCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "Моля, разрешете достъп до GPS", Toast.LENGTH_SHORT).show()
            return
        }

        // Вземане на точните GPS координати в момента
        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            if (location != null) {
                val currentLatLng = LatLng(location.latitude, location.longitude)

                // Слагане на маркер на картата
                mMap.clear()
                mMap.addMarker(MarkerOptions().position(currentLatLng).title("Запазено паркомясто"))
                mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 15f))

                // Записване в Room базата данни (Изискване за CRUD)
                val newSpot = com.example.spotsaver.Model.ParkingSpot(
                    title = "Паркиран тук",
                    latitude = location.latitude,
                    longitude = location.longitude
                )
                viewModel.insert(newSpot)
                Toast.makeText(this, "Паркомястото е запазено успешно!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Неуспешно намиране на GPS сигнал. Пробвайте пак.", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
