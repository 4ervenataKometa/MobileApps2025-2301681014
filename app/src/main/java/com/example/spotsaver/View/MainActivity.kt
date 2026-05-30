package com.example.spotsaver.View

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.spotsaver.Model.ParkingSpot
import com.example.spotsaver.R
import com.example.spotsaver.ViewModel.ParkingSpotViewModel
import kotlin.random.Random
import android.content.Intent
import com.example.spotsaver.View.ParkingSpotAdapter


class MainActivity : AppCompatActivity() {

    private lateinit var viewModel: ParkingSpotViewModel
    private lateinit var adapter: ParkingSpotAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 1. Настройка на RecyclerView списъка
        val recyclerView = findViewById<RecyclerView>(R.id.recyclerViewSpots)
        recyclerView.layoutManager = LinearLayoutManager(this)

        // Дефинираме адаптера с две действия: изтриване и клик за преглед
        adapter = ParkingSpotAdapter(
            onDeleteClick = { spot ->
                // Създаваме диалогов прозорец при дълго задържане
                val builder = androidx.appcompat.app.AlertDialog.Builder(this)
                builder.setTitle("Управление на паркомясто")

                // Създаваме текстово поле в прозореца за редакция на името
                val input = android.widget.EditText(this)
                input.setText(spot.title)
                builder.setView(input)

                // Бутон за Редакция (Update)
                builder.setPositiveButton("Редактирай името") { _, _ ->
                    val newTitle = input.text.toString()
                    if (newTitle.isNotEmpty()) {
                        val updatedSpot = spot.copy(title = newTitle)
                        viewModel.update(updatedSpot) // Извикваме Update операцията
                        Toast.makeText(this, "Името е обновено!", Toast.LENGTH_SHORT).show()
                    }
                }

                // Бутон за Изтриване (Delete)
                builder.setNegativeButton("Изтрий мястото") { _, _ ->
                    viewModel.delete(spot) // Извикваме Delete операцията
                    Toast.makeText(this, "Мястото е изтрито", Toast.LENGTH_SHORT).show()
                }

                builder.setNeutralButton("Отказ", null)
                builder.show()
            },
            onSpotClick = { spot ->
                val intent = Intent(this, MapActivity::class.java).apply {
                    putExtra("LATITUDE", spot.latitude)
                    putExtra("LONGITUDE", spot.longitude)
                    putExtra("TITLE", spot.title)
                }
                startActivity(intent)
            }
        )

        recyclerView.adapter = adapter
        // 2. Свързване с ViewModel и автоматично показване на списъка (Read операцията)
        viewModel = ViewModelProvider(this)[ParkingSpotViewModel::class.java]

        viewModel.allSpots.observe(this) { spots ->
            adapter.setSpots(spots)
        }

        // 3. Настройка на бутона – сега отваря екрана с картата
        val btnAddNewSpot = findViewById<Button>(R.id.btnAddNewSpot)
        btnAddNewSpot.setOnClickListener {
            val intent = Intent(this, MapActivity::class.java)
            startActivity(intent)
        }
    }
}

