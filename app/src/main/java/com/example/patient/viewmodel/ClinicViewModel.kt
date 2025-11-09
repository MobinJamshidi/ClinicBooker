package com.example.patient.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import com.example.patient.repository.ClinicRepository
import com.example.patient.Doctor
import com.example.patient.Appointment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ClinicViewModel(application: Application) : AndroidViewModel(application) {
    
    private val repository = ClinicRepository(application)
    
    // StateFlow for doctors
    private val _doctors = MutableStateFlow<List<Doctor>>(emptyList())
    val doctors: StateFlow<List<Doctor>> = _doctors.asStateFlow()
    
    private val _filteredDoctors = MutableStateFlow<List<Doctor>>(emptyList())
    val filteredDoctors: StateFlow<List<Doctor>> = _filteredDoctors.asStateFlow()
    
    // StateFlow for appointments
    private val _appointments = MutableStateFlow<List<Appointment>>(emptyList())
    val appointments: StateFlow<List<Appointment>> = _appointments.asStateFlow()
    
    private val _todaysAppointments = MutableStateFlow<List<Appointment>>(emptyList())
    val todaysAppointments: StateFlow<List<Appointment>> = _todaysAppointments.asStateFlow()
    
    // StateFlow for statistics
    private val _dentistStats = MutableStateFlow<Map<String, Any>>(emptyMap())
    val dentistStats: StateFlow<Map<String, Any>> = _dentistStats.asStateFlow()
    
    private val _appointmentStats = MutableStateFlow<Map<String, Any>>(emptyMap())
    val appointmentStats: StateFlow<Map<String, Any>> = _appointmentStats.asStateFlow()
    
    // Loading states
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    // Error handling
    private val _error = MutableStateFlow("")
    val error: StateFlow<String> = _error.asStateFlow()
    
    init {
        loadAllData()
    }
    
    fun loadAllData() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                withContext(Dispatchers.IO) {
                    loadDoctors()
                    loadAppointments()
                    loadTodaysAppointments()
                    loadStatistics()
                }
            } catch (e: Exception) {
                _error.value = e.message ?: "خطا در بارگذاری داده‌ها"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    private fun loadDoctors() {
        try {
            val doctorsList = repository.getAllDentists()
            _doctors.value = doctorsList
            _filteredDoctors.value = doctorsList
        } catch (e: Exception) {
            _error.value = "خطا در بارگذاری لیست دندانپزشکان: ${e.message}"
        }
    }
    
    private fun loadAppointments() {
        try {
            val appointmentsList = repository.getAllAppointments()
            _appointments.value = appointmentsList
        } catch (e: Exception) {
            _error.value = "خطا در بارگذاری لیست نوبت‌ها: ${e.message}"
        }
    }
    
    private fun loadTodaysAppointments() {
        try {
            val todaysList = repository.getTodaysAppointments()
            _todaysAppointments.value = todaysList
        } catch (e: Exception) {
            _error.value = "خطا در بارگذاری نوبت‌های امروز: ${e.message}"
        }
    }
    
    private fun loadStatistics() {
        try {
            val dentistStatsData = repository.getDentistStatistics()
            val appointmentStatsData = repository.getAppointmentStatistics()
            
            _dentistStats.value = dentistStatsData
            _appointmentStats.value = appointmentStatsData
        } catch (e: Exception) {
            _error.value = "خطا در بارگذاری آمار: ${e.message}"
        }
    }
    
    fun searchDoctors(query: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                withContext(Dispatchers.IO) {
                    val searchResults = if (query.isBlank()) {
                        repository.getAllDentists()
                    } else {
                        repository.searchDentists(query)
                    }
                    _filteredDoctors.value = searchResults
                }
            } catch (e: Exception) {
                _error.value = "خطا در جستجوی دندانپزشکان: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun filterDoctorsBySpecialization(specialization: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                withContext(Dispatchers.IO) {
                    val filteredResults = if (specialization == "همه") {
                        repository.getAllDentists()
                    } else {
                        repository.getDentistsBySpecialization(specialization)
                    }
                    _filteredDoctors.value = filteredResults
                }
            } catch (e: Exception) {
                _error.value = "خطا در فیلتر کردن دندانپزشکان: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun getAppointmentsByDentist(dentistId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                withContext(Dispatchers.IO) {
                    val dentistAppointments = repository.getAppointmentsByDentist(dentistId)
                    _appointments.value = dentistAppointments
                }
            } catch (e: Exception) {
                _error.value = "خطا در بارگذاری نوبت‌های دندانپزشک: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun getAppointmentsByStatus(status: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                withContext(Dispatchers.IO) {
                    val statusAppointments = repository.getAppointmentsByStatus(status)
                    _appointments.value = statusAppointments
                }
            } catch (e: Exception) {
                _error.value = "خطا در بارگذاری نوبت‌ها بر اساس وضعیت: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun createAppointment(appointment: Appointment) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                withContext(Dispatchers.IO) {
                    val appointmentId = repository.insertAppointment(appointment)
                    if (appointmentId > 0) {
                        // Reload appointments after successful creation
                        loadAppointments()
                        loadTodaysAppointments()
                    } else {
                        _error.value = "خطا در ایجاد نوبت"
                    }
                }
            } catch (e: Exception) {
                _error.value = "خطا در ایجاد نوبت: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun updateAppointmentStatus(appointmentId: Int, status: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                withContext(Dispatchers.IO) {
                    val updatedRows = repository.updateAppointmentStatus(appointmentId, status)
                    if (updatedRows > 0) {
                        // Reload appointments after successful update
                        loadAppointments()
                        loadTodaysAppointments()
                    } else {
                        _error.value = "خطا در به‌روزرسانی وضعیت نوبت"
                    }
                }
            } catch (e: Exception) {
                _error.value = "خطا در به‌روزرسانی وضعیت نوبت: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun refreshData() {
        loadAllData()
    }
    
    fun clearError() {
        _error.value = ""
    }
    
    override fun onCleared() {
        super.onCleared()
        repository.close()
    }
}
