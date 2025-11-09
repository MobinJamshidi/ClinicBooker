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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File
import android.os.Environment
import java.text.SimpleDateFormat
import java.util.*
import android.content.Context
import androidx.compose.ui.platform.LocalContext

@Composable
fun AppointmentsScreen(
    onBackClick: () -> Unit,
    newAppointments: List<Appointment> = emptyList(),
    onRecordCreated: (PatientRecord) -> Unit = {}
) {
    val context = LocalContext.current
    val dataManager = remember { DataManager(context) }
    
    var showNewAppointmentDialog by remember { mutableStateOf(false) }
    
    val appointments = remember {
        mutableStateListOf<Appointment>()
    }
    
    val patientRecords = remember {
        mutableStateListOf<PatientRecord>()
    }
    
    LaunchedEffect(Unit) {
        val savedAppointments = dataManager.loadAppointments()
        val savedRecords = dataManager.loadPatientRecords()
        appointments.clear()
        appointments.addAll(savedAppointments)
        patientRecords.clear()
        patientRecords.addAll(savedRecords)
    }
    
    LaunchedEffect(newAppointments) {
        newAppointments.forEach { newAppointment ->
            if (!appointments.any { it.appointmentID == newAppointment.appointmentID }) {
                appointments.add(newAppointment)
                saveAppointmentsToFileInAppointments(appointments)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Header
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF2196F3))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    Icon(
                        imageVector = Icons.Default.Done,
                        contentDescription = "Appointments",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                    
                    Spacer(modifier = Modifier.width(12.dp))
                    
                    Text(
                        text = "Appointments",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Spacer(modifier = Modifier.weight(1f))
                    
                    FloatingActionButton(
                        onClick = { showNewAppointmentDialog = true },
                        modifier = Modifier.size(40.dp),
                        containerColor = Color.White,
                        contentColor = Color(0xFF2196F3)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "New appointment",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatCard(
                    title = "Total Appointments",
                    value = appointments.size.toString(),
                    color = Color(0xFF2196F3),
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Confirmed",
                    value = appointments.count { it.status == "Confirmed" }.toString(),
                    color = Color(0xFF4CAF50),
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Pending",
                    value = appointments.count { it.status == "Pending Confirmation" }.toString(),
                    color = Color(0xFFFF9800),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(appointments) { appointment ->
                    AppointmentCard(
                        appointment = appointment,
                        onCancel = {
                            appointments.remove(appointment)
                            dataManager.saveAppointments(appointments)
                        }
                    )
                }
            }
        }
    }

    if (showNewAppointmentDialog) {
        NewAppointmentDialog(
            onDismiss = { showNewAppointmentDialog = false },
            onConfirm = { newAppointment: Appointment ->
                appointments.add(newAppointment)
                
                val newRecord = PatientRecord(
                    recordID = "REC${System.currentTimeMillis()}",
                    appointmentID = newAppointment.appointmentID,
                    patientID = newAppointment.patientID,
                    diagnosis = "در انتظار معاینه - ${newAppointment.description}",
                    treatment = "در انتظار تشخیص",
                    prescription = "",
                    followUpDate = "",
                    createdAt = newAppointment.date
                )
                
                patientRecords.add(newRecord)
                onRecordCreated(newRecord)
                
                dataManager.saveAppointments(appointments)
                dataManager.savePatientRecords(patientRecords)
                
                showNewAppointmentDialog = false
            }
        )
    }
}


@Composable
fun AppointmentCard(
    appointment: Appointment,
    onCancel: () -> Unit
) {
    val statusColor = when (appointment.status) {
        "Confirmed" -> Color(0xFF4CAF50)
        "Pending Confirmation" -> Color(0xFFFF9800)
        "Cancelled" -> Color(0xFFF44336)
        else -> Color.Gray
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Appointment",
                    tint = Color(0xFF2196F3),
                    modifier = Modifier.size(32.dp)
                )
                
                Spacer(modifier = Modifier.width(12.dp))
                
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = appointment.doctorName,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    
                    Text(
                        text = appointment.specialty,
                        fontSize = 12.sp,
                        color = Color(0xFF2196F3)
                    )
                }
                
                // Status
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = statusColor.copy(alpha = 0.1f))
                ) {
                    Text(
                        text = appointment.status,
                        fontSize = 10.sp,
                        color = statusColor,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Date",
                    tint = Color.Gray,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = appointment.date,
                    fontSize = 14.sp,
                    color = Color.Black,
                    fontWeight = FontWeight.Medium
                )
                
                Spacer(modifier = Modifier.width(16.dp))
                
                Icon(
                    imageVector = Icons.Default.ExitToApp,
                    contentDescription = "Time",
                    tint = Color.Gray,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = appointment.time,
                    fontSize = 14.sp,
                    color = Color.Black,
                    fontWeight = FontWeight.Medium
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = appointment.description,
                fontSize = 12.sp,
                color = Color.Gray
            )
            
            if (appointment.appointmentID.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF3E5F5))
                ) {
                    Column(
                        modifier = Modifier.padding(8.dp)
                    ) {
                        Text(
                            text = "Additional Information:",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF9C27B0)
                        )
                        Text(
                            text = "Appointment ID: ${appointment.appointmentID}",
                            fontSize = 10.sp,
                            color = Color.Gray
                        )
                        Text(
                            text = "Patient ID: ${appointment.patientID}",
                            fontSize = 10.sp,
                            color = Color.Gray
                        )
                        Text(
                            text = "Service ID: ${appointment.serviceID}",
                            fontSize = 10.sp,
                            color = Color.Gray
                        )
                        Text(
                            text = "Doctor ID: ${appointment.dentistID}",
                            fontSize = 10.sp,
                            color = Color.Gray
                        )
                        if (appointment.cost.isNotEmpty()) {
                            Text(
                                text = "Cost: ${appointment.cost} Toman",
                                fontSize = 10.sp,
                                color = Color(0xFF4CAF50),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            if (appointment.status != "Cancelled") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { /* TODO: Edit appointment */ },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF2196F3)
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Edit", fontSize = 12.sp)
                    }
                    
                    Button(
                        onClick = onCancel,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFF44336)
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.MailOutline,
                            contentDescription = "Cancel",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Cancel", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun NewAppointmentDialog(
    onDismiss: () -> Unit,
    onConfirm: (Appointment) -> Unit
) {
    var patientName by remember { mutableStateOf("") }
    var doctorName by remember { mutableStateOf("") }
    var specialty by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var showDoctorList by remember { mutableStateOf(false) }
    var selectedDoctor by remember { mutableStateOf<Doctor?>(null) }
    
    val doctors = remember {
        listOf(
            Doctor(
                dentistID = "D001",
                fullName = "دکتر احمد محمدی",
                specialization = "جراحی دهان و فک",
                licenseNumber = "12345",
                workingHours = "8:00 - 16:00",
                experience = "15 سال",
                rating = 4.8f,
                phone = "09123456789",
                address = "تهران، خیابان ولیعصر، پلاک 123"
            ),
            Doctor(
                dentistID = "D002",
                fullName = "دکتر فاطمه رضایی",
                specialization = "ارتودنسی",
                licenseNumber = "12346",
                workingHours = "9:00 - 17:00",
                experience = "12 سال",
                rating = 4.9f,
                phone = "09123456790",
                address = "تهران، خیابان کریمخان، پلاک 456"
            ),
            Doctor(
                dentistID = "D003",
                fullName = "دکتر علی کریمی",
                specialization = "پروتز دندان",
                licenseNumber = "12347",
                workingHours = "8:30 - 16:30",
                experience = "10 سال",
                rating = 4.7f,
                phone = "09123456791",
                address = "تهران، خیابان انقلاب، پلاک 789"
            ),
            Doctor(
                dentistID = "D004",
                fullName = "دکتر زهرا نوری",
                specialization = "پریودنتیکس",
                licenseNumber = "12348",
                workingHours = "10:00 - 18:00",
                experience = "8 سال",
                rating = 4.6f,
                phone = "09123456792",
                address = "تهران، خیابان آزادی، پلاک 321"
            )
        )
    }
    
    LaunchedEffect(selectedDoctor) {
        selectedDoctor?.let { doctor ->
            doctorName = doctor.fullName
            specialty = doctor.specialization
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "New Appointment",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { showDoctorList = true },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF2196F3)
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Select Doctor",
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (selectedDoctor != null) "دکتر انتخاب شده: ${selectedDoctor!!.fullName}" else "انتخاب دکتر",
                        fontSize = 14.sp
                    )
                }
                
                OutlinedTextField(
                    value = patientName,
                    onValueChange = { patientName = it },
                    label = { Text("نام بیمار") },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("نام و نام خانوادگی بیمار را وارد کنید") }
                )
                
                if (selectedDoctor != null) {
                    OutlinedTextField(
                        value = doctorName,
                        onValueChange = { doctorName = it },
                        label = { Text("نام دکتر") },
                        modifier = Modifier.fillMaxWidth(),
                        readOnly = true
                    )
                    
                    OutlinedTextField(
                        value = specialty,
                        onValueChange = { specialty = it },
                        label = { Text("تخصص") },
                        modifier = Modifier.fillMaxWidth(),
                        readOnly = true
                    )
                }
                
                OutlinedTextField(
                    value = date,
                    onValueChange = { date = it },
                    label = { Text("تاریخ (مثال: 1403/01/15)") },
                    modifier = Modifier.fillMaxWidth()
                )
                
                OutlinedTextField(
                    value = time,
                    onValueChange = { time = it },
                    label = { Text("ساعت (مثال: 10:30)") },
                    modifier = Modifier.fillMaxWidth()
                )
                
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("توضیحات") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (selectedDoctor != null && patientName.isNotEmpty() && date.isNotEmpty() && time.isNotEmpty()) {
                        // Generate unique appointment ID
                        val appointmentId = "APT${System.currentTimeMillis()}"
                        val patientId = "PAT${System.currentTimeMillis()}"
                        val recordId = "REC${System.currentTimeMillis()}"
                        
                        val newAppointment = Appointment(
                            id = System.currentTimeMillis().toInt(),
                            doctorName = selectedDoctor!!.fullName,
                            specialty = selectedDoctor!!.specialization,
                            date = date,
                            time = time,
                            status = "Pending Confirmation",
                            description = "بیمار: $patientName\nتوضیحات: $description",
                            appointmentID = appointmentId,
                            patientID = patientId,
                            dentistID = selectedDoctor!!.dentistID,
                            dateTime = "$date $time",
                            serviceName = "معاینه عمومی",
                            cost = "500000"
                        )
                        
                        val newRecord = PatientRecord(
                            recordID = recordId,
                            appointmentID = appointmentId,
                            patientID = patientId,
                            diagnosis = "در انتظار معاینه - بیمار: $patientName",
                            treatment = "در انتظار تشخیص",
                            prescription = "",
                            followUpDate = "",
                            createdAt = date
                        )
                        
                        onConfirm(newAppointment)
                        

                    }
                }
            ) {
                Text("ایجاد نوبت")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
    
    if (showDoctorList) {
        DoctorListDialog(
            doctors = doctors,
            onDismiss = { showDoctorList = false },
            onDoctorSelected = { doctor ->
                selectedDoctor = doctor
                showDoctorList = false
            }
        )
    }
}

@Composable
fun DoctorListDialog(
    doctors: List<Doctor>,
    onDismiss: () -> Unit,
    onDoctorSelected: (Doctor) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "انتخاب دکتر",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(doctors) { doctor ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { onDoctorSelected(doctor) },
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Text(
                                text = doctor.fullName,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )
                            Text(
                                text = doctor.specialization,
                                fontSize = 14.sp,
                                color = Color(0xFF2196F3)
                            )
                            Text(
                                text = "تجربه: ${doctor.experience}",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                            Text(
                                text = "امتیاز: ${doctor.rating}",
                                fontSize = 12.sp,
                                color = Color(0xFF4CAF50)
                            )
                            Text(
                                text = "ساعات کاری: ${doctor.workingHours}",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("بستن")
            }
        }
    )
}

data class Appointment(
    val id: Int,
    val doctorName: String,
    val specialty: String,
    val date: String,
    val time: String,
    val status: String,
    val description: String,
    val appointmentID: String = "",
    val patientID: String = "",
    val serviceID: String = "",
    val dentistID: String = "",
    val dateTime: String = "",
    val serviceName: String = "",
    val cost: String = ""
)



fun saveAppointmentsToFileInAppointments(appointments: List<Appointment>) {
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
