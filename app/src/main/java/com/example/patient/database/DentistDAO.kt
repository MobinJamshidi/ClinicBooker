package com.example.patient.database

import android.content.ContentValues
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import com.example.patient.Doctor

class DentistDAO(private val db: SQLiteDatabase) {
    
    fun insertDentist(doctor: Doctor): Long {
        val values = ContentValues().apply {
            put(DatabaseHelper.COL_FULL_NAME, doctor.fullName)
            put(DatabaseHelper.COL_SPECIALIZATION, doctor.specialization)
            put(DatabaseHelper.COL_LICENSE_NUMBER, doctor.licenseNumber)
            put(DatabaseHelper.COL_WORKING_HOURS, doctor.workingHours)
            put(DatabaseHelper.COL_EXPERIENCE, doctor.experience)
            put(DatabaseHelper.COL_RATING, doctor.rating)
        }
        return db.insert(DatabaseHelper.TABLE_DENTIST, null, values)
    }
    
    fun getAllDentists(): List<Doctor> {
        val dentists = mutableListOf<Doctor>()
        val cursor: Cursor = db.query(
            DatabaseHelper.TABLE_DENTIST,
            null,
            null,
            null,
            null,
            null,
            "${DatabaseHelper.COL_FULL_NAME} ASC"
        )
        
        cursor.use {
            while (it.moveToNext()) {
                dentists.add(cursorToDoctor(it))
            }
        }
        return dentists
    }
    
    fun getDentistById(dentistId: Int): Doctor? {
        val cursor: Cursor = db.query(
            DatabaseHelper.TABLE_DENTIST,
            null,
            "${DatabaseHelper.COL_DENTIST_ID} = ?",
            arrayOf(dentistId.toString()),
            null,
            null,
            null
        )
        
        return cursor.use {
            if (it.moveToFirst()) {
                cursorToDoctor(it)
            } else {
                null
            }
        }
    }
    
    fun getDentistsBySpecialization(specialization: String): List<Doctor> {
        val dentists = mutableListOf<Doctor>()
        val cursor: Cursor = db.query(
            DatabaseHelper.TABLE_DENTIST,
            null,
            "${DatabaseHelper.COL_SPECIALIZATION} = ?",
            arrayOf(specialization),
            null,
            null,
            "${DatabaseHelper.COL_FULL_NAME} ASC"
        )
        
        cursor.use {
            while (it.moveToNext()) {
                dentists.add(cursorToDoctor(it))
            }
        }
        return dentists
    }
    
    fun searchDentists(query: String): List<Doctor> {
        val dentists = mutableListOf<Doctor>()
        val cursor: Cursor = db.query(
            DatabaseHelper.TABLE_DENTIST,
            null,
            "${DatabaseHelper.COL_FULL_NAME} LIKE ? OR ${DatabaseHelper.COL_SPECIALIZATION} LIKE ?",
            arrayOf("%$query%", "%$query%"),
            null,
            null,
            "${DatabaseHelper.COL_FULL_NAME} ASC"
        )
        
        cursor.use {
            while (it.moveToNext()) {
                dentists.add(cursorToDoctor(it))
            }
        }
        return dentists
    }
    
    fun updateDentist(doctor: Doctor): Int {
        val values = ContentValues().apply {
            put(DatabaseHelper.COL_FULL_NAME, doctor.fullName)
            put(DatabaseHelper.COL_SPECIALIZATION, doctor.specialization)
            put(DatabaseHelper.COL_LICENSE_NUMBER, doctor.licenseNumber)
            put(DatabaseHelper.COL_WORKING_HOURS, doctor.workingHours)
            put(DatabaseHelper.COL_EXPERIENCE, doctor.experience)
            put(DatabaseHelper.COL_RATING, doctor.rating)
        }
        
        return db.update(
            DatabaseHelper.TABLE_DENTIST,
            values,
            "${DatabaseHelper.COL_DENTIST_ID} = ?",
            arrayOf(doctor.dentistID)
        )
    }
    
    fun deleteDentist(dentistId: Int): Int {
        return db.delete(
            DatabaseHelper.TABLE_DENTIST,
            "${DatabaseHelper.COL_DENTIST_ID} = ?",
            arrayOf(dentistId.toString())
        )
    }
    
    fun getDentistStatistics(): Map<String, Any> {
        val cursor: Cursor = db.rawQuery(
            "SELECT COUNT(*) as total_dentists, AVG(${DatabaseHelper.COL_RATING}) as avg_rating FROM ${DatabaseHelper.TABLE_DENTIST}",
            null
        )
        
        return cursor.use {
            if (it.moveToFirst()) {
                mapOf(
                    "total_dentists" to it.getInt(0),
                    "avg_rating" to it.getDouble(1)
                )
            } else {
                mapOf(
                    "total_dentists" to 0,
                    "avg_rating" to 0.0
                )
            }
        }
    }
    
    private fun cursorToDoctor(cursor: Cursor): Doctor {
        return Doctor(
            dentistID = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_DENTIST_ID)),
            fullName = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_FULL_NAME)),
            specialization = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_SPECIALIZATION)),
            licenseNumber = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_LICENSE_NUMBER)),
            workingHours = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_WORKING_HOURS)),
            experience = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_EXPERIENCE)),
            rating = cursor.getFloat(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_RATING)),
            phone = "",
            address = ""
        )
    }
}
