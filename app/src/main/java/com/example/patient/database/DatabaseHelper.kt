package com.example.patient.database

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Log

class DatabaseHelper(context: Context) : SQLiteOpenHelper(
    context, 
    DATABASE_NAME, 
    null, 
    DATABASE_VERSION
) {
    
    companion object {
        private const val DATABASE_NAME = "dental_clinic.db"
        private const val DATABASE_VERSION = 1
        
        // Table names
        const val TABLE_PATIENT = "Patient"
        const val TABLE_DENTIST = "Dentist"
        const val TABLE_SERVICE = "Service"
        const val TABLE_APPOINTMENT = "Appointment"
        const val TABLE_PAYMENT = "Payment"
        const val TABLE_MEDICAL_RECORD = "MedicalRecord"
        
        // Patient table
        const val COL_PATIENT_ID = "PatientID"
        const val COL_FULL_NAME = "FullName"
        const val COL_PHONE = "Phone"
        const val COL_BIRTH_DATE = "BirthDate"
        const val COL_ADDRESS = "Address"
        const val COL_FIRST_VISIT_DATE = "FirstVisitDate"
        const val COL_CREATED_AT = "CreatedAt"
        const val COL_UPDATED_AT = "UpdatedAt"
        
        // Dentist table
        const val COL_DENTIST_ID = "DentistID"
        const val COL_SPECIALIZATION = "Specialization"
        const val COL_LICENSE_NUMBER = "LicenseNumber"
        const val COL_WORKING_HOURS = "WorkingHours"
        const val COL_EXPERIENCE = "Experience"
        const val COL_RATING = "Rating"
        
        // Service table
        const val COL_SERVICE_ID = "ServiceID"
        const val COL_SERVICE_NAME = "ServiceName"
        const val COL_COST = "Cost"
        const val COL_DURATION = "Duration"
        const val COL_DESCRIPTION = "Description"
        
        // Appointment table
        const val COL_APPOINTMENT_ID = "AppointmentID"
        const val COL_DATE_TIME = "DateTime"
        const val COL_STATUS = "Status"
        const val COL_NOTES = "Notes"
        
        // Payment table
        const val COL_PAYMENT_ID = "PaymentID"
        const val COL_AMOUNT = "Amount"
        const val COL_METHOD = "Method"
        const val COL_PAYMENT_DATE = "PaymentDate"
        const val COL_TRANSACTION_REFERENCE = "TransactionReference"
        
        // MedicalRecord table
        const val COL_RECORD_ID = "RecordID"
        const val COL_DIAGNOSIS = "Diagnosis"
        const val COL_TREATMENT = "Treatment"
        const val COL_PRESCRIPTION = "Prescription"
        const val COL_FOLLOW_UP_DATE = "FollowUpDate"
    }
    
    override fun onCreate(db: SQLiteDatabase) {
        Log.d("DatabaseHelper", "Creating database tables...")
        
        // Create Patient table
        val createPatientTable = """
            CREATE TABLE $TABLE_PATIENT (
                $COL_PATIENT_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_FULL_NAME TEXT NOT NULL,
                $COL_PHONE TEXT NOT NULL UNIQUE,
                $COL_BIRTH_DATE TEXT NOT NULL,
                $COL_ADDRESS TEXT,
                $COL_FIRST_VISIT_DATE TEXT NOT NULL,
                $COL_CREATED_AT TEXT DEFAULT CURRENT_TIMESTAMP,
                $COL_UPDATED_AT TEXT DEFAULT CURRENT_TIMESTAMP
            )
        """.trimIndent()
        
        // Create Dentist table
        val createDentistTable = """
            CREATE TABLE $TABLE_DENTIST (
                $COL_DENTIST_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_FULL_NAME TEXT NOT NULL,
                $COL_SPECIALIZATION TEXT NOT NULL,
                $COL_LICENSE_NUMBER TEXT NOT NULL UNIQUE,
                $COL_WORKING_HOURS TEXT,
                $COL_EXPERIENCE TEXT,
                $COL_RATING REAL DEFAULT 0.0,
                $COL_CREATED_AT TEXT DEFAULT CURRENT_TIMESTAMP,
                $COL_UPDATED_AT TEXT DEFAULT CURRENT_TIMESTAMP
            )
        """.trimIndent()
        
        // Create Service table
        val createServiceTable = """
            CREATE TABLE $TABLE_SERVICE (
                $COL_SERVICE_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_SERVICE_NAME TEXT NOT NULL,
                $COL_COST REAL NOT NULL,
                $COL_DURATION INTEGER NOT NULL,
                $COL_DESCRIPTION TEXT,
                $COL_CREATED_AT TEXT DEFAULT CURRENT_TIMESTAMP,
                $COL_UPDATED_AT TEXT DEFAULT CURRENT_TIMESTAMP
            )
        """.trimIndent()
        
        // Create Appointment table
        val createAppointmentTable = """
            CREATE TABLE $TABLE_APPOINTMENT (
                $COL_APPOINTMENT_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_PATIENT_ID INTEGER NOT NULL,
                $COL_SERVICE_ID INTEGER NOT NULL,
                $COL_DENTIST_ID INTEGER NOT NULL,
                $COL_DATE_TIME TEXT NOT NULL,
                $COL_STATUS TEXT DEFAULT 'Scheduled',
                $COL_NOTES TEXT,
                $COL_CREATED_AT TEXT DEFAULT CURRENT_TIMESTAMP,
                $COL_UPDATED_AT TEXT DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY ($COL_PATIENT_ID) REFERENCES $TABLE_PATIENT($COL_PATIENT_ID) ON DELETE CASCADE,
                FOREIGN KEY ($COL_SERVICE_ID) REFERENCES $TABLE_SERVICE($COL_SERVICE_ID) ON DELETE CASCADE,
                FOREIGN KEY ($COL_DENTIST_ID) REFERENCES $TABLE_DENTIST($COL_DENTIST_ID) ON DELETE CASCADE
            )
        """.trimIndent()
        
        // Create Payment table
        val createPaymentTable = """
            CREATE TABLE $TABLE_PAYMENT (
                $COL_PAYMENT_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_APPOINTMENT_ID INTEGER NOT NULL,
                $COL_AMOUNT REAL NOT NULL,
                $COL_METHOD TEXT NOT NULL,
                $COL_PAYMENT_DATE TEXT DEFAULT CURRENT_TIMESTAMP,
                $COL_TRANSACTION_REFERENCE TEXT,
                $COL_NOTES TEXT,
                $COL_CREATED_AT TEXT DEFAULT CURRENT_TIMESTAMP,
                $COL_UPDATED_AT TEXT DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY ($COL_APPOINTMENT_ID) REFERENCES $TABLE_APPOINTMENT($COL_APPOINTMENT_ID) ON DELETE CASCADE
            )
        """.trimIndent()
        
        // Create MedicalRecord table
        val createMedicalRecordTable = """
            CREATE TABLE $TABLE_MEDICAL_RECORD (
                $COL_RECORD_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_APPOINTMENT_ID INTEGER NOT NULL,
                $COL_PATIENT_ID INTEGER NOT NULL,
                $COL_DIAGNOSIS TEXT,
                $COL_TREATMENT TEXT,
                $COL_PRESCRIPTION TEXT,
                $COL_FOLLOW_UP_DATE TEXT,
                $COL_CREATED_AT TEXT DEFAULT CURRENT_TIMESTAMP,
                $COL_UPDATED_AT TEXT DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY ($COL_APPOINTMENT_ID) REFERENCES $TABLE_APPOINTMENT($COL_APPOINTMENT_ID) ON DELETE CASCADE,
                FOREIGN KEY ($COL_PATIENT_ID) REFERENCES $TABLE_PATIENT($COL_PATIENT_ID) ON DELETE CASCADE
            )
        """.trimIndent()
        
        db.execSQL(createPatientTable)
        db.execSQL(createDentistTable)
        db.execSQL(createServiceTable)
        db.execSQL(createAppointmentTable)
        db.execSQL(createPaymentTable)
        db.execSQL(createMedicalRecordTable)
        
        insertSampleData(db)
        
        Log.d("DatabaseHelper", "Database tables created successfully!")
    }
    
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        Log.d("DatabaseHelper", "Upgrading database from version $oldVersion to $newVersion")
        
        db.execSQL("DROP TABLE IF EXISTS $TABLE_MEDICAL_RECORD")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_PAYMENT")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_APPOINTMENT")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_SERVICE")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_DENTIST")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_PATIENT")
        
        onCreate(db)
    }
    
    private fun insertSampleData(db: SQLiteDatabase) {
        Log.d("DatabaseHelper", "Inserting sample data...")
        
        val insertDentists = """
            INSERT INTO $TABLE_DENTIST ($COL_FULL_NAME, $COL_SPECIALIZATION, $COL_LICENSE_NUMBER, $COL_WORKING_HOURS, $COL_EXPERIENCE, $COL_RATING) VALUES
            ('دکتر احمد محمدی', 'جراحی دهان و دندان', 'DENT001', '8:00-16:00', '15 سال تجربه', 4.8),
            ('دکتر فاطمه احمدی', 'ارتودنسی', 'DENT002', '9:00-17:00', '12 سال تجربه', 4.9),
            ('دکتر علی رضایی', 'پریودنتیست', 'DENT003', '8:30-16:30', '10 سال تجربه', 4.7),
            ('دکتر مریم حسینی', 'اندودنتیست', 'DENT004', '10:00-18:00', '8 سال تجربه', 4.6),
            ('دکتر حسن کریمی', 'پروتز', 'DENT005', '9:00-17:00', '20 سال تجربه', 4.9)
        """.trimIndent()
        
        val insertServices = """
            INSERT INTO $TABLE_SERVICE ($COL_SERVICE_NAME, $COL_COST, $COL_DURATION, $COL_DESCRIPTION) VALUES
            ('جرم‌گیری', 150000, 30, 'تمیز کردن دندان‌ها و حذف جرم'),
            ('پر کردن دندان', 300000, 45, 'پر کردن حفره‌های دندانی'),
            ('عصب‌کشی', 800000, 90, 'درمان ریشه دندان'),
            ('کشیدن دندان', 400000, 30, 'کشیدن دندان‌های غیرقابل درمان'),
            ('ارتودنسی', 5000000, 60, 'اصلاح ناهنجاری‌های دندانی'),
            ('لمینت', 2000000, 120, 'پوشش زیبایی دندان'),
            ('ایمپلنت', 3000000, 180, 'کاشت دندان مصنوعی'),
            ('جراحی لثه', 1200000, 90, 'درمان بیماری‌های لثه')
        """.trimIndent()
        
        val insertPatients = """
            INSERT INTO $TABLE_PATIENT ($COL_FULL_NAME, $COL_PHONE, $COL_BIRTH_DATE, $COL_ADDRESS, $COL_FIRST_VISIT_DATE) VALUES
            ('علی احمدی', '09123456789', '1985-03-15', 'تهران، خیابان ولیعصر، پلاک 123', '2024-01-15'),
            ('فاطمه محمدی', '09123456790', '1990-07-22', 'تهران، خیابان کریمخان، پلاک 456', '2024-01-20'),
            ('حسن رضایی', '09123456791', '1978-12-10', 'تهران، خیابان آزادی، پلاک 789', '2024-02-01'),
            ('مریم حسینی', '09123456792', '1995-05-18', 'تهران، خیابان انقلاب، پلاک 321', '2024-02-05'),
            ('محمد کریمی', '09123456793', '1982-09-25', 'تهران، خیابان شریعتی، پلاک 654', '2024-02-10')
        """.trimIndent()
        
        db.execSQL(insertDentists)
        db.execSQL(insertServices)
        db.execSQL(insertPatients)
        
        Log.d("DatabaseHelper", "Sample data inserted successfully!")
    }
}
