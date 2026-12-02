package com.example.parking

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent { MaterialTheme { ParkingScreen() } }
    }
}

fun formatTime(time: Long): String {
    return SimpleDateFormat("yyyy.MM.dd HH:mm", Locale.getDefault()).format(Date(time))
}

fun formatDuration(start: Long, end: Long): String {
    val minutes = (end - start) / 60000
    val hours = minutes / 60
    val remainingMinutes = minutes % 60

    return "$hours óra $remainingMinutes perc"
}

@Composable
fun ParkingScreen() {

    val context = LocalContext.current

    val db = remember { ParkingDatabaseHelper(context.applicationContext) }

    val preferences = remember {
        context.getSharedPreferences("parking_settings", Context.MODE_PRIVATE)
    }

    var parkings by remember { mutableStateOf(db.getActiveParkings()) }

    var plate by remember { mutableStateOf("") }

    var hourlyFee by remember { mutableStateOf(preferences.getInt("hourly_fee", 600)) }

    var feeInput by remember { mutableStateOf(hourlyFee.toString()) }

    var error by remember { mutableStateOf("") }


    var showSettings by remember { mutableStateOf(false) }

    fun refresh() {
        parkings = db.getActiveParkings()

    }

    Column(modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(16.dp)) {
        Text(text = "Parkolóház", style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(12.dp))

        Text(text = "Parkoló autók: ${parkings.size}", style = MaterialTheme.typography.titleLarge)

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = plate,
            onValueChange = { plate = it.uppercase() },
            label = { Text("Rendszám") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                val newPlate = plate.trim()

                if (newPlate.isBlank()) {
                    error = "Add meg a rendszámot!"
                } else if (db.isParking(newPlate)) {
                    error = "Ez az autó már parkol!"
                } else {
                    db.addParking(newPlate)
                    plate = ""
                    error = ""
                    refresh()
                }
            }
        ) {
            Text("Paqrkolás")
        }

        if (error.isNotEmpty()) {
            Text(text = error, color = MaterialTheme.colorScheme.error)
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                modifier = Modifier.weight(1f),
                onClick = {
                    showSettings = false
                    refresh()
                }
            ) {
                Text("Parkoló autók")
            }


        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                showSettings = !showSettings

            }
        ) {
            Text("Óradíj beállítása")
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (showSettings) {

            Text("Jelenlegi óradíj: $hourlyFee Ft")

            OutlinedTextField(
                value = feeInput,
                onValueChange = { feeInput = it },
                label = { Text("Új óradíj (Ft)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                enabled = (feeInput.toIntOrNull() ?: 0) > 0,
                onClick = {
                    val newFee = feeInput.toIntOrNull()

                    if (newFee != null && newFee > 0) {
                        hourlyFee = newFee

                        preferences.edit().putInt("hourly_fee", newFee).apply()
                    }
                }
            ) {
                Text("Mentés")
            }
        }
         else {

            Text(text = "Aktuálisan parkoló autók", style = MaterialTheme.typography.titleLarge)

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(parkings, key = { it.id }) { parking ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(text = parking.plate, style = MaterialTheme.typography.titleMedium)

                            Text("Érkezés: ${formatTime(parking.arrivalTime)}")

                            Spacer(modifier = Modifier.height(8.dp))

                            Button(
                                onClick = {
                                    val departureTime = System.currentTimeMillis()

                                    val duration = departureTime - parking.arrivalTime

                                    val hours =
                                        ((duration + 3599999L) / 3600000L).toInt().coerceAtLeast(1)

                                    val fee = hours * hourlyFee

                                    db.leaveParking(parking.id, fee, departureTime)

                                    val intent = Intent(context, BizonylatActivity::class.java)

                                    intent.putExtra("plate", parking.plate)
                                    intent.putExtra("arrival", parking.arrivalTime)
                                    intent.putExtra("departure", departureTime)

                                    intent.putExtra(
                                        "duration",
                                        formatDuration(parking.arrivalTime, departureTime)
                                    )

                                    intent.putExtra("fee", fee)

                                    refresh()

                                    context.startActivity(intent)
                                }
                            ) {
                                Text("Távozás")
                            }
                        }
                    }
                }
            }
        }
    }
}
