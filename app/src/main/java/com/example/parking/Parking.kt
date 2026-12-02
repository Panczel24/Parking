package com.example.parking

data class Parking(
    val id: Int,
    val plate: String,
    val arrivalTime: Long,
    val departureTime: Long?,
    val fee: Int?
)
