package com.example.patient.repository

import android.content.Context
import com.example.patient.database.*
import com.example.patient.Doctor
import com.example.patient.Appointment
import com.example.patient.Patient
import com.example.patient.Service
import com.example.patient.PatientRecord

class ClinicRepository(context: Context) {
    
    private val databaseHelper = DatabaseHelper(context)
    private val db = databaseHelper.writableDatabase
    
    private val dentistDAO = DentistDAO(db)
    private val appointmentDAO = AppointmentDAO(db)
    fun getAllDentists(): List<Doctor> = dentistDAO.getAllDentists()
    
    fun getDentistById(dentistId: Int): Doctor? = dentistDAO.getDentistById(dentistId)
    
    fun getDentistsBySpecialization(specialization: String): List<Doctor> = 
        dentistDAO.getDentistsBySpecialization(specialization)
    
    fun searchDentists(query: String): List<Doctor> = dentistDAO.searchDentists(query)
    
    fun insertDentist(doctor: Doctor): Long = dentistDAO.insertDentist(doctor)
    
    fun updateDentist(doctor: Doctor): Int = dentistDAO.updateDentist(doctor)
    
    fun deleteDentist(dentistId: Int): Int = dentistDAO.deleteDentist(dentistId)
    
    fun getDentistStatistics(): Map<String, Any> = dentistDAO.getDentistStatistics()
    
    // Appointment operations
    fun getAllAppointments(): List<Appointment> = appointmentDAO.getAllAppointments()
    
    fun getAppointmentsByPatient(patientId: Int): List<Appointment> = 
        appointmentDAO.getAppointmentsByPatient(patientId)
    
    fun getAppointmentsByDentist(dentistId: Int): List<Appointment> = 
        appointmentDAO.getAppointmentsByDentist(dentistId)
    
    fun getTodaysAppointments(): List<Appointment> = appointmentDAO.getTodaysAppointments()
    
    fun getAppointmentsByStatus(status: String): List<Appointment> = 
        appointmentDAO.getAppointmentsByStatus(status)
    
    fun insertAppointment(appointment: Appointment): Long = appointmentDAO.insertAppointment(appointment)
    
    fun updateAppointmentStatus(appointmentId: Int, status: String): Int = 
        appointmentDAO.updateAppointmentStatus(appointmentId, status)
    
    fun deleteAppointment(appointmentId: Int): Int = appointmentDAO.deleteAppointment(appointmentId)
    
    fun getAppointmentStatistics(): Map<String, Any> = appointmentDAO.getAppointmentStatistics()
    
    fun getAllPatients(): List<Patient> {
        return emptyList()
    }
    
    fun getAllServices(): List<Service> {
        return emptyList()
    }
    
    fun getAllPatientRecords(): List<PatientRecord> {
        return emptyList()
    }
    
    fun close() {
        db.close()
        databaseHelper.close()
    }
}
