package com.example.patient

import android.content.Context
import android.content.SharedPreferences
import java.io.File
import android.os.Environment
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken


class DataManager(private val context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("patient_app_data", Context.MODE_PRIVATE)
    private val gson = Gson()


    // Keys for SharedPreferences
    private val APPOINTMENTS_KEY = "appointments"
    private val PATIENT_RECORDS_KEY = "patient_records"
    
    // Save appointments
    fun saveAppointments(appointments: List<Appointment>) {
        val json = gson.toJson(appointments)
        prefs.edit().putString(APPOINTMENTS_KEY, json).apply()
        
        // Also save to txt file
        saveAppointmentsToTxtFile(appointments)
    }
    
    // Load appointments
    fun loadAppointments(): List<Appointment> {
        val json = prefs.getString(APPOINTMENTS_KEY, null)
        return if (json != null) {
            try {
                val type = object : TypeToken<List<Appointment>>() {}.type
                gson.fromJson(json, type) ?: emptyList()
            } catch (e: Exception) {
                emptyList()
            }
        } else {
            emptyList()
        }
    }
    
    // Save patient records
    fun savePatientRecords(records: List<PatientRecord>) {
        val json = gson.toJson(records)
        prefs.edit().putString(PATIENT_RECORDS_KEY, json).apply()
        
        // Also save to txt file
        savePatientRecordsToTxtFile(records)
    }
    
    // Load patient records
    fun loadPatientRecords(): List<PatientRecord> {
        val json = prefs.getString(PATIENT_RECORDS_KEY, null)
        return if (json != null) {
            try {
                val type = object : TypeToken<List<PatientRecord>>() {}.type
                gson.fromJson(json, type) ?: emptyList()
            } catch (e: Exception) {
                emptyList()
            }
        } else {
            emptyList()
        }
    }
    
    // Clear all data
    fun clearAllData() {
        prefs.edit().clear().apply()
    }
    
    // Save appointments to txt file
    private fun saveAppointmentsToTxtFile(appointments: List<Appointment>) {
        try {
            val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            val file = File(downloadsDir, "appointments_data.txt")
            
            val content = appointments.joinToString("\n---\n") { appointment ->
                "AppointmentID: ${appointment.appointmentID}\n" +
                "PatientID: ${appointment.patientID}\n" +
                "ServiceID: ${appointment.serviceID}\n" +
                "DentistID: ${appointment.dentistID}\n" +
                "DateTime: ${appointment.dateTime}\n" +
                "Status: ${appointment.status}\n" +
                "DoctorName: ${appointment.doctorName}\n" +
                "Specialty: ${appointment.specialty}\n" +
                "Date: ${appointment.date}\n" +
                "Time: ${appointment.time}\n" +
                "Description: ${appointment.description}\n" +
                "ServiceName: ${appointment.serviceName}\n" +
                "Cost: ${appointment.cost}"
            }
            file.writeText(content)
            android.util.Log.d("DataManager", "Appointments saved to txt file successfully")
        } catch (e: Exception) {
            android.util.Log.e("DataManager", "Error saving appointments to txt file: ${e.message}")
        }
    }
    
    // Save patient records to txt file
    private fun savePatientRecordsToTxtFile(records: List<PatientRecord>) {
        try {
            val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            val file = File(downloadsDir, "patient_records_data.txt")
            
            val content = records.joinToString("\n---\n") { record ->
                "RecordID: ${record.recordID}\n" +
                "AppointmentID: ${record.appointmentID}\n" +
                "PatientID: ${record.patientID}\n" +
                "Diagnosis: ${record.diagnosis}\n" +
                "Treatment: ${record.treatment}\n" +
                "Prescription: ${record.prescription}\n" +
                "FollowUpDate: ${record.followUpDate}\n" +
                "CreatedAt: ${record.createdAt}"
            }
            file.writeText(content)
            android.util.Log.d("DataManager", "Patient records saved to txt file successfully")
        } catch (e: Exception) {
            android.util.Log.e("DataManager", "Error saving patient records to txt file: ${e.message}")
        }
    }
}
