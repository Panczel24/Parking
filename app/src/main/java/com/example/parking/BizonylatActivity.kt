package com.example.parking

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class BizonylatActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val plate = intent.getStringExtra("plate") ?: ""
        val arrival = intent.getLongExtra("arrival", 0)
        val departure = intent.getLongExtra("departure", 0)
        val dur = intent.getStringExtra("dur") ?: ""
        val fee = intent.getIntExtra("fee", 0)

        setContent {
            MaterialTheme {
                Column(modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(16.dp)) {
                    Text(
                        text = "Fizetési bizonylat",
                        style = MaterialTheme.typography.headlineMedium
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Text("Rendszám: $plate")

                    Text("Érkezés: ${formatTime(arrival)}")

                    Text("Távozás: ${formatTime(departure)}")

                    Text("Parkolási idő: $dur")

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(text = "Fizetendő: $fee Ft", style = MaterialTheme.typography.titleLarge)

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(onClick = { finish() }, modifier = Modifier.fillMaxWidth()) {
                        Text("Vissza a parkolóhoz")
                    }
                }
            }
        }
    }
}
