package com.example.patient.database

import android.content.ContentValues
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import com.example.patient.Appointment

class AppointmentDAO(private val db: SQLiteDatabase) {
    
    fun insertAppointment(appointment: Appointment): Long {
        val values = ContentValues().apply {
            put(DatabaseHelper.COL_PATIENT_ID, appointment.patientID.toIntOrNull() ?: 0)
            put(DatabaseHelper.COL_SERVICE_ID, appointment.serviceID.toIntOrNull() ?: 0)
            put(DatabaseHelper.COL_DENTIST_ID, appointment.dentistID.toIntOrNull() ?: 0)
            put(DatabaseHelper.COL_DATE_TIME, appointment.dateTime)
            put(DatabaseHelper.COL_STATUS, appointment.status)
            put(DatabaseHelper.COL_NOTES, appointment.description)
        }
        return db.insert(DatabaseHelper.TABLE_APPOINTMENT, null, values)
    }
    
    fun getAllAppointments(): List<Appointment> {
        val appointments = mutableListOf<Appointment>()
        val query = """
            SELECT 
                a.${DatabaseHelper.COL_APPOINTMENT_ID},
                a.${DatabaseHelper.COL_PATIENT_ID},
                a.${DatabaseHelper.COL_SERVICE_ID},
                a.${DatabaseHelper.COL_DENTIST_ID},
                a.${DatabaseHelper.COL_DATE_TIME},
                a.${DatabaseHelper.COL_STATUS},
                a.${DatabaseHelper.COL_NOTES},
                p.${DatabaseHelper.COL_FULL_NAME} as patient_name,
                d.${DatabaseHelper.COL_FULL_NAME} as dentist_name,
                d.${DatabaseHelper.COL_SPECIALIZATION},
                s.${DatabaseHelper.COL_SERVICE_NAME},
                s.${DatabaseHelper.COL_COST}
            FROM ${DatabaseHelper.TABLE_APPOINTMENT} a
            LEFT JOIN ${DatabaseHelper.TABLE_PATIENT} p ON a.${DatabaseHelper.COL_PATIENT_ID} = p.${DatabaseHelper.COL_PATIENT_ID}
            LEFT JOIN ${DatabaseHelper.TABLE_DENTIST} d ON a.${DatabaseHelper.COL_DENTIST_ID} = d.${DatabaseHelper.COL_DENTIST_ID}
            LEFT JOIN ${DatabaseHelper.TABLE_SERVICE} s ON a.${DatabaseHelper.COL_SERVICE_ID} = s.${DatabaseHelper.COL_SERVICE_ID}
            ORDER BY a.${DatabaseHelper.COL_DATE_TIME} DESC
        """.trimIndent()
        
        val cursor: Cursor = db.rawQuery(query, null)
        
        cursor.use {
            while (it.moveToNext()) {
                appointments.add(cursorToAppointment(it))
            }
        }
        return appointments
    }
    
    fun getAppointmentsByPatient(patientId: Int): List<Appointment> {
        val appointments = mutableListOf<Appointment>()
        val query = """
            SELECT 
                a.${DatabaseHelper.COL_APPOINTMENT_ID},
                a.${DatabaseHelper.COL_PATIENT_ID},
                a.${DatabaseHelper.COL_SERVICE_ID},
                a.${DatabaseHelper.COL_DENTIST_ID},
                a.${DatabaseHelper.COL_DATE_TIME},
                a.${DatabaseHelper.COL_STATUS},
                a.${DatabaseHelper.COL_NOTES},
                p.${DatabaseHelper.COL_FULL_NAME} as patient_name,
                d.${DatabaseHelper.COL_FULL_NAME} as dentist_name,
                d.${DatabaseHelper.COL_SPECIALIZATION},
                s.${DatabaseHelper.COL_SERVICE_NAME},
                s.${DatabaseHelper.COL_COST}
            FROM ${DatabaseHelper.TABLE_APPOINTMENT} a
            LEFT JOIN ${DatabaseHelper.TABLE_PATIENT} p ON a.${DatabaseHelper.COL_PATIENT_ID} = p.${DatabaseHelper.COL_PATIENT_ID}
            LEFT JOIN ${DatabaseHelper.TABLE_DENTIST} d ON a.${DatabaseHelper.COL_DENTIST_ID} = d.${DatabaseHelper.COL_DENTIST_ID}
            LEFT JOIN ${DatabaseHelper.TABLE_SERVICE} s ON a.${DatabaseHelper.COL_SERVICE_ID} = s.${DatabaseHelper.COL_SERVICE_ID}
            WHERE a.${DatabaseHelper.COL_PATIENT_ID} = ?
            ORDER BY a.${DatabaseHelper.COL_DATE_TIME} DESC
        """.trimIndent()
        
        val cursor: Cursor = db.rawQuery(query, arrayOf(patientId.toString()))
        
        cursor.use {
            while (it.moveToNext()) {
                appointments.add(cursorToAppointment(it))
            }
        }
        return appointments
    }
    
    fun getAppointmentsByDentist(dentistId: Int): List<Appointment> {
        val appointments = mutableListOf<Appointment>()
        val query = """
            SELECT 
                a.${DatabaseHelper.COL_APPOINTMENT_ID},
                a.${DatabaseHelper.COL_PATIENT_ID},
                a.${DatabaseHelper.COL_SERVICE_ID},
                a.${DatabaseHelper.COL_DENTIST_ID},
                a.${DatabaseHelper.COL_DATE_TIME},
                a.${DatabaseHelper.COL_STATUS},
                a.${DatabaseHelper.COL_NOTES},
                p.${DatabaseHelper.COL_FULL_NAME} as patient_name,
                d.${DatabaseHelper.COL_FULL_NAME} as dentist_name,
                d.${DatabaseHelper.COL_SPECIALIZATION},
                s.${DatabaseHelper.COL_SERVICE_NAME},
                s.${DatabaseHelper.COL_COST}
            FROM ${DatabaseHelper.TABLE_APPOINTMENT} a
            LEFT JOIN ${DatabaseHelper.TABLE_PATIENT} p ON a.${DatabaseHelper.COL_PATIENT_ID} = p.${DatabaseHelper.COL_PATIENT_ID}
            LEFT JOIN ${DatabaseHelper.TABLE_DENTIST} d ON a.${DatabaseHelper.COL_DENTIST_ID} = d.${DatabaseHelper.COL_DENTIST_ID}
            LEFT JOIN ${DatabaseHelper.TABLE_SERVICE} s ON a.${DatabaseHelper.COL_SERVICE_ID} = s.${DatabaseHelper.COL_SERVICE_ID}
            WHERE a.${DatabaseHelper.COL_DENTIST_ID} = ?
            ORDER BY a.${DatabaseHelper.COL_DATE_TIME} DESC
        """.trimIndent()
        
        val cursor: Cursor = db.rawQuery(query, arrayOf(dentistId.toString()))
        
        cursor.use {
            while (it.moveToNext()) {
                appointments.add(cursorToAppointment(it))
            }
        }
        return appointments
    }
    
    fun getTodaysAppointments(): List<Appointment> {
        val appointments = mutableListOf<Appointment>()
        val query = """
            SELECT 
                a.${DatabaseHelper.COL_APPOINTMENT_ID},
                a.${DatabaseHelper.COL_PATIENT_ID},
                a.${DatabaseHelper.COL_SERVICE_ID},
                a.${DatabaseHelper.COL_DENTIST_ID},
                a.${DatabaseHelper.COL_DATE_TIME},
                a.${DatabaseHelper.COL_STATUS},
                a.${DatabaseHelper.COL_NOTES},
                p.${DatabaseHelper.COL_FULL_NAME} as patient_name,
                d.${DatabaseHelper.COL_FULL_NAME} as dentist_name,
                d.${DatabaseHelper.COL_SPECIALIZATION},
                s.${DatabaseHelper.COL_SERVICE_NAME},
                s.${DatabaseHelper.COL_COST}
            FROM ${DatabaseHelper.TABLE_APPOINTMENT} a
            LEFT JOIN ${DatabaseHelper.TABLE_PATIENT} p ON a.${DatabaseHelper.COL_PATIENT_ID} = p.${DatabaseHelper.COL_PATIENT_ID}
            LEFT JOIN ${DatabaseHelper.TABLE_DENTIST} d ON a.${DatabaseHelper.COL_DENTIST_ID} = d.${DatabaseHelper.COL_DENTIST_ID}
            LEFT JOIN ${DatabaseHelper.TABLE_SERVICE} s ON a.${DatabaseHelper.COL_SERVICE_ID} = s.${DatabaseHelper.COL_SERVICE_ID}
            WHERE DATE(a.${DatabaseHelper.COL_DATE_TIME}) = DATE('now')
            ORDER BY a.${DatabaseHelper.COL_DATE_TIME} ASC
        """.trimIndent()
        
        val cursor: Cursor = db.rawQuery(query, null)
        
        cursor.use {
            while (it.moveToNext()) {
                appointments.add(cursorToAppointment(it))
            }
        }
        return appointments
    }
    
    fun getAppointmentsByStatus(status: String): List<Appointment> {
        val appointments = mutableListOf<Appointment>()
        val query = """
            SELECT 
                a.${DatabaseHelper.COL_APPOINTMENT_ID},
                a.${DatabaseHelper.COL_PATIENT_ID},
                a.${DatabaseHelper.COL_SERVICE_ID},
                a.${DatabaseHelper.COL_DENTIST_ID},
                a.${DatabaseHelper.COL_DATE_TIME},
                a.${DatabaseHelper.COL_STATUS},
                a.${DatabaseHelper.COL_NOTES},
                p.${DatabaseHelper.COL_FULL_NAME} as patient_name,
                d.${DatabaseHelper.COL_FULL_NAME} as dentist_name,
                d.${DatabaseHelper.COL_SPECIALIZATION},
                s.${DatabaseHelper.COL_SERVICE_NAME},
                s.${DatabaseHelper.COL_COST}
            FROM ${DatabaseHelper.TABLE_APPOINTMENT} a
            LEFT JOIN ${DatabaseHelper.TABLE_PATIENT} p ON a.${DatabaseHelper.COL_PATIENT_ID} = p.${DatabaseHelper.COL_PATIENT_ID}
            LEFT JOIN ${DatabaseHelper.TABLE_DENTIST} d ON a.${DatabaseHelper.COL_DENTIST_ID} = d.${DatabaseHelper.COL_DENTIST_ID}
            LEFT JOIN ${DatabaseHelper.TABLE_SERVICE} s ON a.${DatabaseHelper.COL_SERVICE_ID} = s.${DatabaseHelper.COL_SERVICE_ID}
            WHERE a.${DatabaseHelper.COL_STATUS} = ?
            ORDER BY a.${DatabaseHelper.COL_DATE_TIME} DESC
        """.trimIndent()
        
        val cursor: Cursor = db.rawQuery(query, arrayOf(status))
        
        cursor.use {
            while (it.moveToNext()) {
                appointments.add(cursorToAppointment(it))
            }
        }
        return appointments
    }
    
    fun updateAppointmentStatus(appointmentId: Int, status: String): Int {
        val values = ContentValues().apply {
            put(DatabaseHelper.COL_STATUS, status)
        }
        
        return db.update(
            DatabaseHelper.TABLE_APPOINTMENT,
            values,
            "${DatabaseHelper.COL_APPOINTMENT_ID} = ?",
            arrayOf(appointmentId.toString())
        )
    }
    
    fun deleteAppointment(appointmentId: Int): Int {
        return db.delete(
            DatabaseHelper.TABLE_APPOINTMENT,
            "${DatabaseHelper.COL_APPOINTMENT_ID} = ?",
            arrayOf(appointmentId.toString())
        )
    }
    
    fun getAppointmentStatistics(): Map<String, Any> {
        val cursor: Cursor = db.rawQuery(
            """
            SELECT 
                COUNT(*) as total_appointments,
                COUNT(CASE WHEN ${DatabaseHelper.COL_STATUS} = 'Completed' THEN 1 END) as completed_appointments,
                COUNT(CASE WHEN ${DatabaseHelper.COL_STATUS} = 'Cancelled' THEN 1 END) as cancelled_appointments,
                COUNT(CASE WHEN DATE(${DatabaseHelper.COL_DATE_TIME}) = DATE('now') THEN 1 END) as today_appointments
            FROM ${DatabaseHelper.TABLE_APPOINTMENT}
            """.trimIndent(),
            null
        )
        
        return cursor.use {
            if (it.moveToFirst()) {
                mapOf(
                    "total_appointments" to it.getInt(0),
                    "completed_appointments" to it.getInt(1),
                    "cancelled_appointments" to it.getInt(2),
                    "today_appointments" to it.getInt(3)
                )
            } else {
                mapOf(
                    "total_appointments" to 0,
                    "completed_appointments" to 0,
                    "cancelled_appointments" to 0,
                    "today_appointments" to 0
                )
            }
        }
    }
    
    private fun cursorToAppointment(cursor: Cursor): Appointment {
        return Appointment(
            id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_APPOINTMENT_ID)),
            doctorName = cursor.getString(cursor.getColumnIndexOrThrow("dentist_name")),
            specialty = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_SPECIALIZATION)),
            date = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_DATE_TIME)).split(" ")[0],
            time = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_DATE_TIME)).split(" ")[1],
            status = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_STATUS)),
            description = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_NOTES)),
            appointmentID = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_APPOINTMENT_ID)),
            patientID = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PATIENT_ID)),
            serviceID = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_SERVICE_ID)),
            dentistID = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_DENTIST_ID)),
            dateTime = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_DATE_TIME)),
            serviceName = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_SERVICE_NAME)),
            cost = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_COST))
        )
    }
}
