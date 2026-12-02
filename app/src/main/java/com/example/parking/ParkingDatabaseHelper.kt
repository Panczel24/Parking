package com.example.parking

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class ParkingDatabaseHelper(context: Context) : SQLiteOpenHelper(context, "parking.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE parking (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                plate TEXT NOT NULL,
                arrival_time INTEGER NOT NULL,
                departure_time INTEGER,
                fee INTEGER
            )
            """
                .trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS parking")
        onCreate(db)
    }

    fun addParking(plate: String) {
        val values =
            ContentValues().apply {
                put("plate", plate)
                put("arrival_time", System.currentTimeMillis())
            }

        writableDatabase.insert("parking", null, values)
    }

    fun isParking(plate: String): Boolean {
        val cursor =
            readableDatabase.rawQuery(
                "SELECT id FROM parking WHERE plate = ? AND departure_time IS NULL",
                arrayOf(plate)
            )

        val exists = cursor.count > 0
        cursor.close()

        return exists
    }

    fun getActiveParkings(): List<Parking> {
        val parkings = mutableListOf<Parking>()

        val cursor =
            readableDatabase.rawQuery("SELECT * FROM parking WHERE departure_time IS NULL", null)

        while (cursor.moveToNext()) {
            parkings.add(
                Parking(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                    plate = cursor.getString(cursor.getColumnIndexOrThrow("plate")),
                    arrivalTime = cursor.getLong(cursor.getColumnIndexOrThrow("arrival_time")),
                    departureTime = null,
                    fee = null
                )
            )
        }

        cursor.close()
        return parkings
    }


    fun leaveParking(id: Int, fee: Int, departureTime: Long) {
        val values = ContentValues()
        values.put("departure_time", departureTime)
        values.put("fee", fee)

        writableDatabase.update(
            "parking",
            values,
            "id = ? AND departure_time IS NULL",
            arrayOf(id.toString())
        )
    }

    fun deleteHistory(id: Int) {
        writableDatabase.delete(
            "parking",
            "id = ? AND departure_time IS NOT NULL",
            arrayOf(id.toString())
        )
    }




    //history
}
