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

@Composable
fun ViewDoctorsScreen(
    onBackClick: () -> Unit,
    onAppointmentCreated: (Appointment) -> Unit = {},
    onRecordCreated: (PatientRecord) -> Unit = {}
) {
    val appointments = remember {
        mutableStateListOf<Appointment>()
    }
    
    val doctors = remember {
        listOf(
            Doctor(
                dentistID = "D001",
                fullName = "Dr. John Smith",
                specialization = "Cardiology",
                licenseNumber = "12345",
                workingHours = "8:00 - 16:00",
                experience = "15 years experience",
                rating = 4.8f,
                phone = "09123456789",
                address = "New York, 5th Avenue, No. 123"
            ),
            Doctor(
                dentistID = "D002",
                fullName = "Dr. Sarah Johnson",
                specialization = "General Medicine",
                licenseNumber = "12346",
                workingHours = "9:00 - 17:00",
                experience = "10 years experience",
                rating = 4.6f,
                phone = "09123456790",
                address = "Los Angeles, Sunset Boulevard, No. 456"
            ),
            Doctor(
                dentistID = "D003",
                fullName = "Dr. Michael Brown",
                specialization = "Urology",
                licenseNumber = "12347",
                workingHours = "7:30 - 15:30",
                experience = "12 years experience",
                rating = 4.9f,
                phone = "09123456791",
                address = "Chicago, Michigan Avenue, No. 789"
            ),
            Doctor(
                dentistID = "D004",
                fullName = "Dr. Emily Davis",
                specialization = "Gynecology",
                licenseNumber = "12348",
                workingHours = "8:30 - 16:30",
                experience = "8 years experience",
                rating = 4.7f,
                phone = "09123456792",
                address = "Boston, Beacon Street, No. 321"
            ),
            Doctor(
                dentistID = "D005",
                fullName = "Dr. Robert Wilson",
                specialization = "Orthopedics",
                licenseNumber = "12349",
                workingHours = "9:30 - 17:30",
                experience = "20 years experience",
                rating = 4.9f,
                phone = "09123456793",
                address = "Miami, Ocean Drive, No. 654"
            ),
            Doctor(
                dentistID = "D006",
                fullName = "Dr. Lisa Anderson",
                specialization = "Dentistry",
                licenseNumber = "12350",
                workingHours = "8:00 - 18:00",
                experience = "6 years experience",
                rating = 4.5f,
                phone = "09123456794",
                address = "Seattle, Pike Street, No. 987"
            ),
            Doctor(
                dentistID = "D007",
                fullName = "Dr. David Taylor",
                specialization = "Ophthalmology",
                licenseNumber = "12351",
                workingHours = "7:00 - 15:00",
                experience = "18 years experience",
                rating = 4.8f,
                phone = "09123456795",
                address = "Phoenix, Camelback Road, No. 147"
            ),
            Doctor(
                dentistID = "D008",
                fullName = "Dr. Jennifer Martinez",
                specialization = "Pediatrics",
                licenseNumber = "12352",
                workingHours = "9:00 - 18:00",
                experience = "11 years experience",
                rating = 4.7f,
                phone = "09123456796",
                address = "Denver, Colfax Avenue, No. 258"
            ),
            Doctor(
                dentistID = "D009",
                fullName = "Dr. Christopher Lee",
                specialization = "General Surgery",
                licenseNumber = "12353",
                workingHours = "8:30 - 17:00",
                experience = "14 years experience",
                rating = 4.9f,
                phone = "09123456797",
                address = "San Francisco, Market Street, No. 369"
            ),
            Doctor(
                dentistID = "D010",
                fullName = "Dr. Amanda Garcia",
                specialization = "Psychiatry",
                licenseNumber = "12354",
                workingHours = "10:00 - 19:00",
                experience = "9 years experience",
                rating = 4.6f,
                phone = "09123456798",
                address = "Austin, Congress Avenue, No. 741"
            )
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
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
                        imageVector = Icons.Default.Clear,
                        contentDescription = "Doctors",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                    
                    Spacer(modifier = Modifier.width(12.dp))
                    
                    Text(
                        text = "View Doctors",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(doctors) { doctor ->
                    DoctorCard(
                        doctor = doctor,
                        onAppointmentCreated = { appointment ->
                            appointments.add(appointment)
                            saveAppointmentsToFileInViewDoctors(appointments)
                            onAppointmentCreated(appointment)
                        },
                        onRecordCreated = onRecordCreated
                    )
                }
            }
        }
    }
}

@Composable
fun DoctorCard(
    doctor: Doctor,
    onAppointmentCreated: (Appointment) -> Unit = {},
    onRecordCreated: (PatientRecord) -> Unit = {}
) {
    var showPatientDialog by remember { mutableStateOf(false) }
    var showAppointmentDialog by remember { mutableStateOf(false) }
    var currentPatient by remember { mutableStateOf<Patient?>(null) }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = androidx.compose.ui.graphics.Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFF2196F3),
                                Color(0xFF21CBF3)
                            )
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .background(
                                Color.White.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(30.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Doctor",
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    
                    Spacer(modifier = Modifier.width(16.dp))
                    
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = doctor.fullName,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        
                        Text(
                            text = doctor.specialization,
                            fontSize = 16.sp,
                            color = Color.White.copy(alpha = 0.9f),
                            fontWeight = FontWeight.Medium
                        )
                        
                        Text(
                            text = "ID: ${doctor.dentistID}",
                            fontSize = 14.sp,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                    
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.2f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Star",
                                tint = Color(0xFFFFC107),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = doctor.rating.toString(),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E8))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Done,
                            contentDescription = "Medical License",
                            tint = Color(0xFF4CAF50),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "نظام پزشکی",
                            fontSize = 10.sp,
                            color = Color.Gray,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = doctor.licenseNumber,
                            fontSize = 14.sp,
                            color = Color.Black,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Done,
                            contentDescription = "ساعات کاری",
                            tint = Color(0xFFFF9800),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "ساعات کاری",
                            fontSize = 10.sp,
                            color = Color.Gray,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = doctor.workingHours,
                            fontSize = 12.sp,
                            color = Color.Black,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF3E5F5))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Done,
                            contentDescription = "تجربه",
                            tint = Color(0xFF9C27B0),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "تجربه",
                            fontSize = 10.sp,
                            color = Color.Gray,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = doctor.experience,
                            fontSize = 11.sp,
                            color = Color.Black,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(
                                    Color(0xFF4CAF50).copy(alpha = 0.1f),
                                    shape = RoundedCornerShape(20.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Phone,
                                contentDescription = "تلفن",
                                tint = Color(0xFF4CAF50),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "شماره تماس",
                                fontSize = 12.sp,
                                color = Color.Gray,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = doctor.phone,
                                fontSize = 16.sp,
                                color = Color.Black,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Row(
                        verticalAlignment = Alignment.Top,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(
                                    Color(0xFF2196F3).copy(alpha = 0.1f),
                                    shape = RoundedCornerShape(20.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = "آدرس",
                                tint = Color(0xFF2196F3),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "آدرس مطب",
                                fontSize = 12.sp,
                                color = Color.Gray,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = doctor.address,
                                fontSize = 14.sp,
                                color = Color.Black,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { /* TODO: تماس با پزشک */ },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF4CAF50)
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Phone,
                        contentDescription = "تماس",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("تماس", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
                
                Button(
                    onClick = { showPatientDialog = true },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF2196F3)
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "نوبت",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Reserve Appointment", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
    
    if (showPatientDialog) {
        PatientInfoDialog(
            onDismiss = { showPatientDialog = false },
            onConfirm = { patient ->
                currentPatient = patient
                showPatientDialog = false
                showAppointmentDialog = true
            }
        )
    }
    
    if (showAppointmentDialog && currentPatient != null) {
        AppointmentInfoDialog(
            patient = currentPatient!!,
            doctor = doctor,
            onDismiss = { 
                showAppointmentDialog = false
                currentPatient = null
            },
            onConfirm = { appointment ->
                onAppointmentCreated(appointment)
                
                val record = PatientRecord(
                    recordID = "R${System.currentTimeMillis()}",
                    appointmentID = appointment.appointmentID,
                    patientID = appointment.patientID,
                    diagnosis = "تشخیص اولیه - نیاز به معاینه",
                    treatment = "درمان اولیه - نیاز به بررسی بیشتر",
                    prescription = "نسخه اولیه - نیاز به تجویز دقیق"
                )
                onRecordCreated(record)
                
                showAppointmentDialog = false
                currentPatient = null
            }
        )
    }
}

@Composable
fun PatientInfoDialog(
    onDismiss: () -> Unit,
    onConfirm: (Patient) -> Unit
) {
    var fullName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var birthDate by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var firstVisitDate by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Patient Information",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("Full Name") },
                    modifier = Modifier.fillMaxWidth()
                )
                
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone Number") },
                    modifier = Modifier.fillMaxWidth()
                )
                
                OutlinedTextField(
                    value = birthDate,
                    onValueChange = { birthDate = it },
                    label = { Text("Birth Date (e.g.: 1990/01/15)") },
                    modifier = Modifier.fillMaxWidth()
                )
                
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Address") },
                    modifier = Modifier.fillMaxWidth()
                )
                
                OutlinedTextField(
                    value = firstVisitDate,
                    onValueChange = { firstVisitDate = it },
                    label = { Text("First Visit Date (e.g.: 2024/01/15)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (fullName.isNotEmpty() && phone.isNotEmpty() && 
                        birthDate.isNotEmpty() && address.isNotEmpty() && 
                        firstVisitDate.isNotEmpty()) {
                        val patient = Patient(
                            patientID = "P${System.currentTimeMillis()}",
                            fullName = fullName,
                            phone = phone,
                            birthDate = birthDate,
                            address = address,
                            firstVisitDate = firstVisitDate
                        )
                        onConfirm(patient)
                    }
                }
            ) {
                Text("Continue")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppointmentInfoDialog(
    patient: Patient,
    doctor: Doctor,
    onDismiss: () -> Unit,
    onConfirm: (Appointment) -> Unit
) {
    val services = remember {
        listOf(
            Service("S001", "General Examination", "50000"),
            Service("S002", "X-Ray", "80000"),
            Service("S003", "Root Canal Treatment", "200000"),
            Service("S004", "Tooth Extraction", "150000"),
            Service("S005", "Teeth Cleaning", "100000")
        )
    }
    
    var selectedService by remember { mutableStateOf(services[0]) }
    var dateTime by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("Pending Confirmation") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Appointment Information",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Text(
                            text = "Patient Information:",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text("Name: ${patient.fullName}", fontSize = 12.sp)
                        Text("Phone: ${patient.phone}", fontSize = 12.sp)
                        Text("Birth Date: ${patient.birthDate}", fontSize = 12.sp)
                    }
                }
                
                var expanded by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = selectedService.serviceName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Select Service") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier.menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        services.forEach { service ->
                            DropdownMenuItem(
                                text = { 
                                    Column {
                                        Text(service.serviceName)
                                        Text("Cost: ${service.cost} Toman", fontSize = 12.sp, color = Color.Gray)
                                    }
                                },
                                onClick = {
                                    selectedService = service
                                    expanded = false
                                }
                            )
                        }
                    }
                }
                
                OutlinedTextField(
                    value = dateTime,
                    onValueChange = { dateTime = it },
                    label = { Text("Date and Time (e.g.: 2024/01/20 10:30)") },
                    modifier = Modifier.fillMaxWidth(),
                    isError = dateTime.isNotEmpty() && !dateTime.contains(" "),
                    supportingText = if (dateTime.isNotEmpty() && !dateTime.contains(" ")) {
                        { Text("Please separate date and time with space", color = Color.Red, fontSize = 12.sp) }
                    } else null
                )
                
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF3E5F5))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Text(
                            text = "Appointment Summary:",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text("Appointment ID: AP${System.currentTimeMillis()}", fontSize = 12.sp)
                        Text("Patient ID: ${patient.patientID}", fontSize = 12.sp)
                        Text("Service ID: ${selectedService.serviceID}", fontSize = 12.sp)
                        Text("Doctor ID: ${doctor.dentistID}", fontSize = 12.sp)
                        Text("Date and Time: $dateTime", fontSize = 12.sp)
                        Text("Status: $status", fontSize = 12.sp)
                        Text("Service Name: ${selectedService.serviceName}", fontSize = 12.sp)
                        Text("Cost: ${selectedService.cost} Toman", fontSize = 12.sp)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (dateTime.isNotEmpty() && dateTime.contains(" ")) {
                        val dateTimeParts = dateTime.split(" ")
                        val date = dateTimeParts[0]
                        val time = dateTimeParts[1]
                        
                        val appointment = Appointment(
                            id = System.currentTimeMillis().toInt(),
                            doctorName = doctor.fullName,
                            specialty = doctor.specialization,
                            date = date,
                            time = time,
                            status = status,
                            description = selectedService.serviceName,
                            appointmentID = "AP${System.currentTimeMillis()}",
                            patientID = patient.patientID,
                            serviceID = selectedService.serviceID,
                            dentistID = doctor.dentistID,
                            dateTime = dateTime,
                            serviceName = selectedService.serviceName,
                            cost = selectedService.cost
                        )
                        onConfirm(appointment)
                    }
                },
                enabled = dateTime.isNotEmpty() && dateTime.contains(" ")
            ) {
                Text("Final Confirm")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

data class Doctor(
    val dentistID: String,
    val fullName: String,
    val specialization: String,
    val licenseNumber: String,
    val workingHours: String,
    val experience: String,
    val rating: Float,
    val phone: String,
    val address: String
)

data class Patient(
    val patientID: String,
    val fullName: String,
    val phone: String,
    val birthDate: String,
    val address: String,
    val firstVisitDate: String
)

data class Service(
    val serviceID: String,
    val serviceName: String,
    val cost: String
)

data class PatientRecord(
    val recordID: String,
    val appointmentID: String,
    val patientID: String,
    val diagnosis: String,
    val treatment: String,
    val prescription: String,
    val followUpDate: String = "",
    val createdAt: String = ""
)

fun saveAppointmentsToFileInViewDoctors(appointments: List<Appointment>) {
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
        android.util.Log.d("FileTest", "Appointments saved successfully from ViewDoctors")
    } catch (e: Exception) {
        android.util.Log.e("FileTest", "Error saving appointments from ViewDoctors: ${e.message}")
        println("Error saving appointments from ViewDoctors: ${e.message}")
    }
}

