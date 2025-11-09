package com.example.patient

import android.content.Context
import android.os.Environment
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit
) {
    var username by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
    ) {
        Card(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(32.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Welcome!",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    modifier = Modifier.padding(bottom = 32.dp)
                )
                
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Username") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Username Icon",
                            tint = Color.Gray
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF2196F3),
                        unfocusedBorderColor = Color(0xFFE0E0E0),
                        focusedLabelColor = Color(0xFF2196F3),
                        unfocusedLabelColor = Color.Gray
                    )
                )
                
                OutlinedTextField(
                    value = phoneNumber,
                    onValueChange = { phoneNumber = it },
                    label = { Text("Phone Number") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Phone,
                            contentDescription = "Phone Icon",
                            tint = Color.Gray
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 32.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF2196F3),
                        unfocusedBorderColor = Color(0xFFE0E0E0),
                        focusedLabelColor = Color(0xFF2196F3),
                        unfocusedLabelColor = Color.Gray
                    )
                )
                
                Button(
                    onClick = { 
                        testFileSave(context)
                        saveToFile(context, username, phoneNumber)
                        onLoginSuccess()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF2196F3)
                    )
                ) {
                    Text(
                        text = "login",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

private fun testFileSave(context: Context) {
    try {
        val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        val file = File(downloadsDir, "test_file.txt")
        
        android.util.Log.d("FileTest", "Downloads path: ${downloadsDir.absolutePath}")
        android.util.Log.d("FileTest", "Test file path: ${file.absolutePath}")
        
        val testContent = "File save test - ${Date()}\n"
        val writer = FileWriter(file, true)
        writer.write(testContent)
        writer.flush()
        writer.close()
        
        android.util.Log.d("FileTest", "Test file written")
        android.util.Log.d("FileTest", "File size: ${file.length()} bytes")
        
    } catch (e: Exception) {
        android.util.Log.e("FileTest", "Error in file test: ${e.message}")
        e.printStackTrace()
        
        try {
            val internalFile = File(context.filesDir, "test_file.txt")
            val writer = FileWriter(internalFile, true)
            val testContent = "Internal storage test - ${Date()}\n"
            writer.write(testContent)
            writer.flush()
            writer.close()
            
            android.util.Log.d("FileTest", "Test file written in internal storage: ${internalFile.absolutePath}")
            
        } catch (e2: Exception) {
            android.util.Log.e("FileTest", "Error in internal test: ${e2.message}")
        }
    }
}

private fun readFileContent(context: Context): String {
    return try {
        val sqlProjectDir = File(context.filesDir, "sqlproject")
        val file = File(sqlProjectDir, "patientlog.txt")
        
        if (file.exists()) {
            file.readText()
        } else {
            "File not created yet"
        }
    } catch (e: Exception) {
        "Error reading file: ${e.message}"
    }
}

private fun saveToFile(context: Context, username: String, phoneNumber: String) {
    try {
        val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        val file = File(downloadsDir, "patientlog.txt")
        
        android.util.Log.d("FileSave", "مسیر Downloads: ${downloadsDir.absolutePath}")
        android.util.Log.d("FileSave", "مسیر فایل: ${file.absolutePath}")
        
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val currentTime = dateFormat.format(Date())
        
        val newEntry = """
            
=== New Login Entry ===
Date and Time: $currentTime
Username: $username
Phone Number: $phoneNumber
====================
        """.trimIndent()
        
        val writer = FileWriter(file, true) // true برای append
        writer.write(newEntry + "\n")
        writer.flush()
        writer.close()
        
        android.util.Log.d("FileSave", "Information saved successfully in Downloads")
        android.util.Log.d("FileSave", "File path: ${file.absolutePath}")
        android.util.Log.d("FileSave", "File size: ${file.length()} bytes")
        
    } catch (e: Exception) {
        android.util.Log.e("FileSave", "Error saving file: ${e.message}")
        android.util.Log.e("FileSave", "Error details: ${e.stackTraceToString()}")
        e.printStackTrace()
        
        try {
            val internalFile = File(context.filesDir, "patientlog.txt")
            val writer = FileWriter(internalFile, true)
            val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            val currentTime = dateFormat.format(Date())
            
                         val newEntry = """
                
=== New Login Entry (Internal Storage) ===
Date and Time: $currentTime
Username: $username
Phone Number: $phoneNumber
=====================================
            """.trimIndent()
            
            writer.write(newEntry + "\n")
            writer.flush()
            writer.close()
            
            android.util.Log.d("FileSave", "Information saved in internal storage: ${internalFile.absolutePath}")
            
        } catch (e2: Exception) {
            android.util.Log.e("FileSave", "Error in internal save: ${e2.message}")
        }
    }
}
