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
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun AppointmentsDatabaseScreen(
    onBackClick: () -> Unit,
    newAppointments: List<Appointment> = emptyList()
) {
    val viewModel: ClinicViewModel = viewModel()
    val appointments by viewModel.appointments.collectAsState()
    val todaysAppointments by viewModel.todaysAppointments.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState(initial = "")
    
    var showNewAppointmentDialog by remember { mutableStateOf(false) }
    var selectedFilter by remember { mutableStateOf("همه") }
    var showFilterDialog by remember { mutableStateOf(false) }
    
    val filterOptions = listOf("همه", "امروز", "برنامه‌ریزی شده", "تکمیل شده", "لغو شده")
    
    LaunchedEffect(Unit) {
        viewModel.loadAllData()
    }
    
    LaunchedEffect(newAppointments) {
        newAppointments.forEach { newAppointment ->
            viewModel.createAppointment(newAppointment)
        }
    }
    
    LaunchedEffect(selectedFilter) {
        when (selectedFilter) {
            "امروز" -> {
            }
            "برنامه‌ریزی شده" -> viewModel.getAppointmentsByStatus("Scheduled")
            "تکمیل شده" -> viewModel.getAppointmentsByStatus("Completed")
            "لغو شده" -> viewModel.getAppointmentsByStatus("Cancelled")
            else -> viewModel.loadAllData()
        }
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
                    text = "نوبت‌ها",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2E7D32)
                )
                
                IconButton(onClick = { showNewAppointmentDialog = true }) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = "نوبت جدید",
                        tint = Color(0xFF2E7D32)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    onClick = { showFilterDialog = true },
                    label = { Text("فیلتر: $selectedFilter") },
                    selected = selectedFilter != "همه",
                    leadingIcon = {
                        Icon(Icons.Default.Done, contentDescription = null)
                    }
                )
                
                Spacer(modifier = Modifier.weight(1f))
                
                IconButton(onClick = { viewModel.refreshData() }) {
                    Icon(
                        Icons.Default.Refresh,
                        contentDescription = "تازه‌سازی",
                        tint = Color(0xFF2E7D32)
                    )
                }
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
                val displayAppointments = if (selectedFilter == "امروز") {
                    todaysAppointments
                } else {
                    appointments
                }
                
                if (displayAppointments.isEmpty()) {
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
                                text = "هیچ نوبتی یافت نشد",
                                fontSize = 16.sp,
                                color = Color(0xFF9E9E9E)
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(displayAppointments) { appointment ->
                            AppointmentCard(
                                appointment = appointment,
                                onStatusChange = { appointmentId, newStatus ->
                                    viewModel.updateAppointmentStatus(appointmentId, newStatus)
                                }
                            )
                        }
                    }
                }
            }
        }
        
        if (showFilterDialog) {
            AlertDialog(
                onDismissRequest = { showFilterDialog = false },
                title = { Text("فیلتر نوبت‌ها") },
                text = {
                    Column {
                        filterOptions.forEach { filter ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = selectedFilter == filter,
                                    onClick = {
                                        selectedFilter = filter
                                        showFilterDialog = false
                                    }
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = filter)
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
        
        if (showNewAppointmentDialog) {
            DatabaseNewAppointmentDialog(
                onDismiss = { showNewAppointmentDialog = false },
                onConfirm = { appointment: Appointment ->
                    viewModel.createAppointment(appointment)
                    showNewAppointmentDialog = false
                }
            )
        }
    }
}

@Composable
fun DatabaseNewAppointmentDialog(
    onDismiss: () -> Unit,
    onConfirm: (Appointment) -> Unit
) {
    var patientName by remember { mutableStateOf("") }
    var doctorName by remember { mutableStateOf("") }
    var serviceName by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("نوبت جدید") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = patientName,
                    onValueChange = { patientName = it },
                    label = { Text("نام بیمار") },
                    modifier = Modifier.fillMaxWidth()
                )
                
                OutlinedTextField(
                    value = doctorName,
                    onValueChange = { doctorName = it },
                    label = { Text("نام دندانپزشک") },
                    modifier = Modifier.fillMaxWidth()
                )
                
                OutlinedTextField(
                    value = serviceName,
                    onValueChange = { serviceName = it },
                    label = { Text("نام خدمت") },
                    modifier = Modifier.fillMaxWidth()
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = date,
                        onValueChange = { date = it },
                        label = { Text("تاریخ") },
                        modifier = Modifier.weight(1f)
                    )
                    
                    OutlinedTextField(
                        value = time,
                        onValueChange = { time = it },
                        label = { Text("ساعت") },
                        modifier = Modifier.weight(1f)
                    )
                }
                
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("یادداشت") },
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
                        doctorName = doctorName,
                        specialty = "",
                        date = date,
                        time = time,
                        status = "Scheduled",
                        description = notes,
                        serviceName = serviceName
                    )
                    onConfirm(appointment)
                },
                enabled = patientName.isNotEmpty() && doctorName.isNotEmpty() && date.isNotEmpty() && time.isNotEmpty()
            ) {
                Text("ایجاد")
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
fun AppointmentCard(
    appointment: Appointment,
    onStatusChange: (Int, String) -> Unit
) {
    val statusColor = when (appointment.status) {
        "Scheduled" -> Color(0xFF2196F3)
        "Completed" -> Color(0xFF4CAF50)
        "Cancelled" -> Color(0xFFF44336)
        "NoShow" -> Color(0xFFFF9800)
        else -> Color(0xFF9E9E9E)
    }
    
    val statusText = when (appointment.status) {
        "Scheduled" -> "برنامه‌ریزی شده"
        "Completed" -> "تکمیل شده"
        "Cancelled" -> "لغو شده"
        "NoShow" -> "عدم حضور"
        else -> appointment.status
    }
    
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
                    text = appointment.doctorName,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2E7D32)
                )
                
                Card(
                    colors = CardDefaults.cardColors(containerColor = statusColor.copy(alpha = 0.1f)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = statusText,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        fontSize = 12.sp,
                        color = statusColor,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = appointment.serviceName.ifEmpty { "خدمت نامشخص" },
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF757575)
                    )
                    Text(
                        text = appointment.specialty,
                        fontSize = 12.sp,
                        color = Color(0xFF9E9E9E)
                    )
                }
                
                if (appointment.cost.isNotEmpty()) {
                    Text(
                        text = "${appointment.cost} تومان",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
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
                    text = "${appointment.date} - ${appointment.time}",
                    fontSize = 14.sp,
                    color = Color(0xFF757575)
                )
            }
            
            if (appointment.description.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = appointment.description,
                    fontSize = 12.sp,
                    color = Color(0xFF9E9E9E),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            if (appointment.status == "Scheduled") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { 
                            onStatusChange(appointment.id, "Completed")
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF4CAF50)
                        )
                    ) {
                        Icon(
                            Icons.Default.Check,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("تکمیل")
                    }
                    
                    OutlinedButton(
                        onClick = { 
                            onStatusChange(appointment.id, "Cancelled")
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color(0xFFF44336)
                        )
                    ) {
                        Icon(
                            Icons.Default.Done,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("لغو")
                    }
                }
            }
        }
    }
}

