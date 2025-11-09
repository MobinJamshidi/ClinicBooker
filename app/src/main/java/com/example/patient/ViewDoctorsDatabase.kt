package com.example.patient

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.patient.viewmodel.ClinicViewModel
import android.content.Context
import androidx.compose.ui.platform.LocalContext

@Composable
fun ViewDoctorsDatabaseScreen(
    onBackClick: () -> Unit,
    onAppointmentCreated: (Appointment) -> Unit = {},
    onRecordCreated: (PatientRecord) -> Unit = {}
) {
    val context = LocalContext.current
    val dataManager = remember { DataManager(context) }
    
    val viewModel: ClinicViewModel = viewModel()
    val doctors by viewModel.filteredDoctors.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    
    var searchQuery by remember { mutableStateOf("") }
    var selectedSpecialization by remember { mutableStateOf("همه") }
    var showFilterDialog by remember { mutableStateOf(false) }
    var showAppointmentDialog by remember { mutableStateOf(false) }
    var selectedDoctor by remember { mutableStateOf<Doctor?>(null) }
    
    val specializations = listOf(
        "همه",
        "جراحی دهان و دندان",
        "ارتودنسی",
        "پریودنتیست",
        "اندودنتیست",
        "پروتز"
    )
    
    LaunchedEffect(Unit) {
        viewModel.loadAllData()
    }
    
    LaunchedEffect(searchQuery) {
        viewModel.searchDoctors(searchQuery)
    }
    
    LaunchedEffect(selectedSpecialization) {
        viewModel.filterDoctorsBySpecialization(selectedSpecialization)
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        Icons.Default.ArrowBack,
                        contentDescription = "بازگشت",
                        tint = Color(0xFF2E7D32)
                    )
                }
                
                Text(
                    text = "لیست دندانپزشکان",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2E7D32)
                )
                
                IconButton(onClick = { showFilterDialog = true }) {
                    Icon(
                        Icons.Default.Done,
                        contentDescription = "فیلتر",
                        tint = Color(0xFF2E7D32)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("جستجوی دندانپزشک") },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = "جستجو")
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    onClick = { showFilterDialog = true },
                    label = { Text("تخصص: $selectedSpecialization") },
                    selected = selectedSpecialization != "همه",
                    leadingIcon = {
                        Icon(Icons.Default.Done, contentDescription = null)
                    }
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            if (error.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Done,
                            contentDescription = null,
                            tint = Color(0xFFD32F2F)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = error,
                            color = Color(0xFFD32F2F)
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        IconButton(onClick = { viewModel.clearError() }) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "بستن",
                                tint = Color(0xFFD32F2F)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
            
            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = Color(0xFF2E7D32)
                    )
                }
            } else {
                if (doctors.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Default.Done,
                                contentDescription = null,
                                modifier = Modifier.size(64.dp),
                                tint = Color(0xFF9E9E9E)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "هیچ دندانپزشکی یافت نشد",
                                fontSize = 16.sp,
                                color = Color(0xFF9E9E9E)
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(doctors) { doctor ->
                            DoctorCard(
                                doctor = doctor,
                                onAppointmentClick = { doctor ->
                                    selectedDoctor = doctor
                                    showAppointmentDialog = true
                                },
                                onRecordClick = { selectedDoctor ->
                                    val record = PatientRecord(
                                        recordID = "",
                                        patientID = "",
                                        appointmentID = "",
                                        diagnosis = "",
                                        treatment = "",
                                        prescription = "",
                                        followUpDate = "",
                                        createdAt = ""
                                    )
                                    onRecordCreated(record)
                                }
                            )
                        }
                    }
                }
            }
        }
        
        if (showAppointmentDialog && selectedDoctor != null) {
            AppointmentBookingDialog(
                doctor = selectedDoctor!!,
                onDismiss = { 
                    showAppointmentDialog = false
                    selectedDoctor = null
                },
                onConfirm = { appointment ->
                    viewModel.createAppointment(appointment)
                    onAppointmentCreated(appointment)
                    
                    val currentAppointments = dataManager.loadAppointments()
                    dataManager.saveAppointments(currentAppointments + appointment)
                    
                    showAppointmentDialog = false
                    selectedDoctor = null
                }
            )
        }
        
        if (showFilterDialog) {
            AlertDialog(
                onDismissRequest = { showFilterDialog = false },
                title = { Text("انتخاب تخصص") },
                text = {
                    Column {
                        specializations.forEach { specialization ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = selectedSpecialization == specialization,
                                    onClick = {
                                        selectedSpecialization = specialization
                                        showFilterDialog = false
                                    }
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = specialization)
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showFilterDialog = false }) {
                        Text("تأیید")
                    }
                }
            )
        }
    }
}

@Composable
fun AppointmentBookingDialog(
    doctor: Doctor,
    onDismiss: () -> Unit,
    onConfirm: (Appointment) -> Unit
) {
    var patientName by remember { mutableStateOf("") }
    var serviceName by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { 
            Text("رزرو نوبت با ${doctor.fullName}")
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E8))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Text(
                            text = doctor.fullName,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2E7D32)
                        )
                        Text(
                            text = doctor.specialization,
                            fontSize = 14.sp,
                            color = Color(0xFF757575)
                        )
                        Text(
                            text = doctor.workingHours,
                            fontSize = 12.sp,
                            color = Color(0xFF9E9E9E)
                        )
                    }
                }
                
                OutlinedTextField(
                    value = patientName,
                    onValueChange = { patientName = it },
                    label = { Text("نام بیمار") },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("نام و نام خانوادگی بیمار را وارد کنید") }
                )
                
                OutlinedTextField(
                    value = serviceName,
                    onValueChange = { serviceName = it },
                    label = { Text("نوع خدمت") },
                    modifier = Modifier.fillMaxWidth()
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = date,
                        onValueChange = { date = it },
                        label = { Text("تاریخ (مثال: 1403/01/15)") },
                        modifier = Modifier.weight(1f)
                    )
                    
                    OutlinedTextField(
                        value = time,
                        onValueChange = { time = it },
                        label = { Text("ساعت (مثال: 14:30)") },
                        modifier = Modifier.weight(1f)
                    )
                }
                
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("یادداشت (اختیاری)") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val appointment = Appointment(
                        id = 0,
                        doctorName = doctor.fullName,
                        specialty = doctor.specialization,
                        date = date,
                        time = time,
                        status = "Scheduled",
                        description = "بیمار: $patientName\nخدمت: $serviceName\nتوضیحات: $notes",
                        dentistID = doctor.dentistID,
                        serviceName = serviceName,
                        appointmentID = "APT${System.currentTimeMillis()}",
                        patientID = "PAT${System.currentTimeMillis()}",
                        dateTime = "$date $time",
                        cost = "500000"
                    )
                    onConfirm(appointment)
                },
                enabled = patientName.isNotEmpty() && serviceName.isNotEmpty() && date.isNotEmpty() && time.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF2E7D32)
                )
            ) {
                Text("رزرو نوبت")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("لغو")
            }
        }
    )
}

@Composable
fun DoctorCard(
    doctor: Doctor,
    onAppointmentClick: (Doctor) -> Unit,
    onRecordClick: (Doctor) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = doctor.fullName,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2E7D32)
                )
                
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Star,
                        contentDescription = null,
                        tint = Color(0xFFFFC107),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = String.format("%.1f", doctor.rating),
                        fontSize = 14.sp,
                        color = Color(0xFF2E7D32)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Done,
                    contentDescription = null,
                    tint = Color(0xFF757575),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = doctor.specialization,
                    fontSize = 14.sp,
                    color = Color(0xFF757575)
                )
            }
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Done,
                    contentDescription = null,
                    tint = Color(0xFF757575),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "پروانه: ${doctor.licenseNumber}",
                    fontSize = 14.sp,
                    color = Color(0xFF757575)
                )
            }
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Done,
                    contentDescription = null,
                    tint = Color(0xFF757575),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = doctor.workingHours,
                    fontSize = 14.sp,
                    color = Color(0xFF757575)
                )
            }
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Done,
                    contentDescription = null,
                    tint = Color(0xFF757575),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = doctor.experience,
                    fontSize = 14.sp,
                    color = Color(0xFF757575)
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { onAppointmentClick(doctor) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF2E7D32)
                    )
                ) {
                    Icon(
                        Icons.Default.Done,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("نوبت")
                }
                
                OutlinedButton(
                    onClick = { onRecordClick(doctor) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color(0xFF2E7D32)
                    )
                ) {
                    Icon(
                        Icons.Default.Done,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("سابقه")
                }
            }
        }
    }
}
