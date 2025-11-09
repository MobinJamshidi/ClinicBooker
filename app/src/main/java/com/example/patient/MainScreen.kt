package com.example.patient

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File
import android.os.Environment
import android.content.Context
import androidx.compose.ui.platform.LocalContext

@Composable
fun MainScreen() {
    val context = LocalContext.current
    val dataManager = remember { DataManager(context) }
    
    var currentScreen by remember { mutableStateOf("main") }
    var appointments by remember { mutableStateOf<List<Appointment>>(emptyList()) }
    var records by remember { mutableStateOf<List<PatientRecord>>(emptyList()) }
    
    LaunchedEffect(Unit) {
        appointments = dataManager.loadAppointments()
        records = dataManager.loadPatientRecords()
    }
    
    when (currentScreen) {
        "main" -> MainMenuScreen(
            onViewDoctorsClick = { 
                currentScreen = "doctors" 
            },
            onAppointmentsClick = { 
                currentScreen = "appointments" 
            },
            onPatientRecordsClick = { 
                currentScreen = "records" 
            }
        )
        "doctors" -> {
            ViewDoctorsDatabaseScreen(
                onBackClick = { currentScreen = "main" },
                onAppointmentCreated = { appointment ->
                    appointments = appointments + appointment
                    dataManager.saveAppointments(appointments)
                    saveAppointmentsToFileInMainScreen(appointments)
                },
                onRecordCreated = { record ->
                    records = records + record
                    dataManager.savePatientRecords(records)
                    saveRecordsToFileInMainScreen(records)
                }
            )
        }
        "appointments" -> {
            AppointmentsScreen(
                onBackClick = { currentScreen = "main" },
                newAppointments = appointments,
                onRecordCreated = { record ->
                    records = records + record
                    dataManager.savePatientRecords(records)
                    saveRecordsToFileInMainScreen(records)
                }
            )
        }
        "records" -> {
            PatientRecordsScreen(
                onBackClick = { currentScreen = "main" },
                appointments = appointments,
                newRecords = records
            )
        }
    }
}

@Composable
fun MainMenuScreen(
    onViewDoctorsClick: () -> Unit,
    onAppointmentsClick: () -> Unit,
    onPatientRecordsClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF2196F3))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "User Icon",
                        tint = Color.White,
                        modifier = Modifier.size(48.dp)
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = "Welcome!",
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Text(
                        text = "Patient Management System",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 16.sp
                    )
                }
            }
            
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    MenuCard(
                        title = "View Doctors",
                        subtitle = "List of available doctors",
                        icon = Icons.Default.Menu,
                        onClick = onViewDoctorsClick
                    )
                }
                
                item {
                    MenuCard(
                        title = "Appointments",
                        subtitle = "Book and manage appointments",
                        icon = Icons.Default.Refresh,
                        onClick = onAppointmentsClick
                    )
                }
                
                item {
                    MenuCard(
                        title = "Patient Records",
                        subtitle = "Manage patient information",
                        icon = Icons.Default.KeyboardArrowDown,
                        onClick = onPatientRecordsClick
                    )
                }
                
                item {
                    MenuCard(
                        title = "Reports",
                        subtitle = "View statistical reports",
                        icon = Icons.Default.AccountCircle,
                        onClick = { /* TODO */ }
                    )
                }
                
                item {
                    MenuCard(
                        title = "Settings",
                        subtitle = "App settings",
                        icon = Icons.Default.Settings,
                        onClick = { /* TODO */ }
                    )
                }
            }
        }
    }
}

@Composable
fun MenuCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = Color(0xFF2196F3),
                modifier = Modifier.size(32.dp)
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Black
                )
                
                Text(
                    text = subtitle,
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }
            
            Icon(
                imageVector = Icons.Default.ArrowForward,
                contentDescription = "Arrow",
                tint = Color.Gray,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

fun saveAppointmentsToFileInMainScreen(appointments: List<Appointment>) {
    try {
        val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        val file = File(downloadsDir, "appointments.txt")
        
        android.util.Log.d("FileTest", "Downloads path: ${downloadsDir.absolutePath}")
        android.util.Log.d("FileTest", "Appointments file path: ${file.absolutePath}")
        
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
        android.util.Log.d("FileTest", "Appointments saved successfully")
    } catch (e: Exception) {
        android.util.Log.e("FileTest", "Error saving appointments: ${e.message}")
        println("Error saving appointments: ${e.message}")
    }
}

fun saveRecordsToFileInMainScreen(records: List<PatientRecord>) {
    try {
        val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        val file = File(downloadsDir, "patient_records.txt")
        
        android.util.Log.d("FileTest", "Downloads path: ${downloadsDir.absolutePath}")
        android.util.Log.d("FileTest", "Records file path: ${file.absolutePath}")
        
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
        android.util.Log.d("FileTest", "Records saved successfully")
    } catch (e: Exception) {
        android.util.Log.e("FileTest", "Error saving records: ${e.message}")
        println("Error saving records: ${e.message}")
    }
}
