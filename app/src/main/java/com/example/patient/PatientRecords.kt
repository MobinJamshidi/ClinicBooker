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

@Composable
fun PatientRecordsScreen(
    onBackClick: () -> Unit,
    appointments: List<Appointment> = emptyList(),
    newRecords: List<PatientRecord> = emptyList()
) {
    var showNewRecordDialog by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    
    val allRecords = remember {
        mutableStateListOf<PatientRecord>()
    }
    
    LaunchedEffect(Unit) {
        loadRecordsFromFile(allRecords)
    }
    
    LaunchedEffect(newRecords) {
        newRecords.forEach { newRecord ->
            if (!allRecords.any { it.recordID == newRecord.recordID }) {
                allRecords.add(newRecord)
            }
        }
    }
    
    val filteredRecords = remember(searchQuery, allRecords) {
        if (searchQuery.isEmpty()) {
            allRecords
        } else {
            allRecords.filter { record ->
                record.patientID.contains(searchQuery, ignoreCase = true) ||
                record.diagnosis.contains(searchQuery, ignoreCase = true) ||
                record.treatment.contains(searchQuery, ignoreCase = true)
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
                            contentDescription = "بازگشت",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    Icon(
                        imageVector = Icons.Default.Done,
                        contentDescription = "پرونده‌ها",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                    
                    Spacer(modifier = Modifier.width(12.dp))
                    
                    Text(
                        text = "پرونده بیماران",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Spacer(modifier = Modifier.weight(1f))
                    
                    FloatingActionButton(
                        onClick = { showNewRecordDialog = true },
                        modifier = Modifier.size(40.dp),
                        containerColor = Color.White,
                        contentColor = Color(0xFF2196F3)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "پرونده جدید",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Search in records...") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = Color.Gray
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "Clear",
                                    tint = Color.Gray
                                )
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    singleLine = true
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatCard(
                    title = "Total Records",
                    value = allRecords.size.toString(),
                    color = Color(0xFF2196F3),
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Active Appointments",
                    value = appointments.size.toString(),
                    color = Color(0xFF4CAF50),
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Today's Records",
                    value = allRecords.count { 
                        it.recordID.startsWith(SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(Date()))
                    }.toString(),
                    color = Color(0xFFE91E63),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (filteredRecords.isEmpty()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Done,
                            contentDescription = "پرونده خالی",
                            tint = Color.Gray,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "هیچ پرونده‌ای یافت نشد",
                            fontSize = 18.sp,
                            color = Color.Gray,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "برای ایجاد پرونده جدید روی دکمه + کلیک کنید",
                            fontSize = 14.sp,
                            color = Color.Gray
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredRecords) { record ->
                        PatientRecordCard(
                            record = record,
                            onEdit = { /* TODO: ویرایش پرونده */ },
                                                    onDelete = {
                            allRecords.remove(record)
                            saveRecordsToFileInPatientRecords(allRecords)
                        }
                        )
                    }
                }
            }
        }
    }

    if (showNewRecordDialog) {
        NewRecordDialog(
            appointments = appointments,
            onDismiss = { showNewRecordDialog = false },
            onConfirm = { newRecord ->
                allRecords.add(newRecord)
                saveRecordsToFileInPatientRecords(allRecords)
                showNewRecordDialog = false
            }
        )
    }
}

@Composable
fun PatientRecordCard(
    record: PatientRecord,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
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
                                Color(0xFF9C27B0),
                                Color(0xFFE91E63)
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
                    Icon(
                        imageVector = Icons.Default.Done,
                        contentDescription = "پرونده",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                    
                    Spacer(modifier = Modifier.width(12.dp))
                    
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "پرونده شماره: ${record.recordID}",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "بیمار: ${record.patientID}",
                            fontSize = 14.sp,
                            color = Color.White.copy(alpha = 0.9f)
                        )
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
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Done,
                            contentDescription = "نوبت",
                            tint = Color(0xFF2196F3),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "شناسه نوبت",
                            fontSize = 10.sp,
                            color = Color.Gray,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = record.appointmentID,
                            fontSize = 12.sp,
                            color = Color.Black,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                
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
                            imageVector = Icons.Default.Person,
                            contentDescription = "بیمار",
                            tint = Color(0xFF4CAF50),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "شناسه بیمار",
                            fontSize = 10.sp,
                            color = Color.Gray,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = record.patientID,
                            fontSize = 12.sp,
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
                                imageVector = Icons.Default.Done,
                                contentDescription = "تشخیص",
                                tint = Color(0xFF4CAF50),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "تشخیص",
                                fontSize = 12.sp,
                                color = Color.Gray,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = record.diagnosis,
                                fontSize = 16.sp,
                                color = Color.Black,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(
                                    Color(0xFFFF9800).copy(alpha = 0.1f),
                                    shape = RoundedCornerShape(20.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Done,
                                contentDescription = "درمان",
                                tint = Color(0xFFFF9800),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "درمان",
                                fontSize = 12.sp,
                                color = Color.Gray,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = record.treatment,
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
                                    Color(0xFF9C27B0).copy(alpha = 0.1f),
                                    shape = RoundedCornerShape(20.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Done,
                                contentDescription = "نسخه",
                                tint = Color(0xFF9C27B0),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "نسخه",
                                fontSize = 12.sp,
                                color = Color.Gray,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = record.prescription,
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
                    onClick = onEdit,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF2196F3)
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "ویرایش",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("ویرایش", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
                
                Button(
                    onClick = onDelete,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFF44336)
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "حذف",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("حذف", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewRecordDialog(
    appointments: List<Appointment>,
    onDismiss: () -> Unit,
    onConfirm: (PatientRecord) -> Unit
) {
    var selectedAppointment by remember { mutableStateOf<Appointment?>(null) }
    var diagnosis by remember { mutableStateOf("") }
    var treatment by remember { mutableStateOf("") }
    var prescription by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "پرونده جدید",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // انتخاب نوبت
                var expanded by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = selectedAppointment?.appointmentID ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("انتخاب نوبت") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier.menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        appointments.forEach { appointment ->
                            DropdownMenuItem(
                                text = { 
                                    Column {
                                        Text("نوبت: ${appointment.appointmentID}")
                                        Text("بیمار: ${appointment.patientID}", fontSize = 12.sp, color = Color.Gray)
                                        Text("تاریخ: ${appointment.date} ${appointment.time}", fontSize = 12.sp, color = Color.Gray)
                                    }
                                },
                                onClick = {
                                    selectedAppointment = appointment
                                    expanded = false
                                }
                            )
                        }
                    }
                }
                
                // تشخیص
                OutlinedTextField(
                    value = diagnosis,
                    onValueChange = { diagnosis = it },
                    label = { Text("تشخیص") },
                    modifier = Modifier.fillMaxWidth()
                )
                
                // درمان
                OutlinedTextField(
                    value = treatment,
                    onValueChange = { treatment = it },
                    label = { Text("درمان") },
                    modifier = Modifier.fillMaxWidth()
                )
                
                // نسخه
                OutlinedTextField(
                    value = prescription,
                    onValueChange = { prescription = it },
                    label = { Text("نسخه") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (selectedAppointment != null && diagnosis.isNotEmpty() && 
                        treatment.isNotEmpty() && prescription.isNotEmpty()) {
                        val newRecord = PatientRecord(
                            recordID = "R${System.currentTimeMillis()}",
                            appointmentID = selectedAppointment!!.appointmentID,
                            patientID = selectedAppointment!!.patientID,
                            diagnosis = diagnosis,
                            treatment = treatment,
                            prescription = prescription
                        )
                        onConfirm(newRecord)
                    }
                },
                enabled = selectedAppointment != null && diagnosis.isNotEmpty() && 
                         treatment.isNotEmpty() && prescription.isNotEmpty()
            ) {
                Text("تأیید")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("لغو")
            }
        }
    )
}

// توابع ذخیره و بارگذاری
fun saveRecordsToFileInPatientRecords(records: List<PatientRecord>) {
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
            "Prescription: ${record.prescription}"
        }
        file.writeText(content)
        android.util.Log.d("FileTest", "Records saved successfully")
    } catch (e: Exception) {
        android.util.Log.e("FileTest", "Error saving records: ${e.message}")
        println("Error saving records: ${e.message}")
    }
}

fun loadRecordsFromFile(records: MutableList<PatientRecord>) {
    try {
        val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        val file = File(downloadsDir, "patient_records.txt")
        
        android.util.Log.d("FileTest", "Loading records from: ${file.absolutePath}")
        
        if (file.exists()) {
            val content = file.readText()
            val recordStrings = content.split("---")
            
            recordStrings.forEach { recordString ->
                if (recordString.trim().isNotEmpty()) {
                    val lines = recordString.trim().split("\n")
                    if (lines.size >= 6) {
                        val record = PatientRecord(
                            recordID = lines[0].substringAfter("RecordID: ").trim(),
                            appointmentID = lines[1].substringAfter("AppointmentID: ").trim(),
                            patientID = lines[2].substringAfter("PatientID: ").trim(),
                            diagnosis = lines[3].substringAfter("Diagnosis: ").trim(),
                            treatment = lines[4].substringAfter("Treatment: ").trim(),
                            prescription = lines[5].substringAfter("Prescription: ").trim()
                        )
                        records.add(record)
                    }
                }
            }
        }
    } catch (e: Exception) {
        println("Error loading records: ${e.message}")
    }
}