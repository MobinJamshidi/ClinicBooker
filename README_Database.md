# پایگاه داده سیستم مدیریت کلینیک دندانپزشکی
## Dental Clinic Management System Database

### توضیحات کلی

### جداول اصلی

#### 1. جدول Patient (بیماران)
- **PatientID**: شناسه یکتای بیمار (Primary Key)
- **FullName**: نام کامل بیمار
- **Phone**: شماره تلفن (Unique)
- **BirthDate**: تاریخ تولد
- **Address**: آدرس
- **FirstVisitDate**: تاریخ اولین مراجعه

#### 2. جدول Dentist (دندانپزشکان)
- **DentistID**: شناسه یکتای دندانپزشک (Primary Key)
- **FullName**: نام کامل دندانپزشک
- **Specialization**: تخصص
- **LicenseNumber**: شماره پروانه (Unique)
- **WorkingHours**: ساعات کاری

#### 3. جدول Service (خدمات)
- **ServiceID**: شناسه یکتای خدمت (Primary Key)
- **ServiceName**: نام خدمت
- **Cost**: هزینه
- **Duration**: مدت زمان (به دقیقه)
- **Description**: توضیحات

#### 4. جدول Appointment (نوبت‌ها)
- **AppointmentID**: شناسه یکتای نوبت (Primary Key)
- **PatientID**: شناسه بیمار (Foreign Key)
- **ServiceID**: شناسه خدمت (Foreign Key)
- **DentistID**: شناسه دندانپزشک (Foreign Key)
- **DateTime**: تاریخ و زمان نوبت
- **Status**: وضعیت نوبت (Scheduled, Completed, Cancelled, NoShow)
- **Notes**: یادداشت‌ها

#### 5. جدول Payment (پرداخت‌ها)
- **PaymentID**: شناسه یکتای پرداخت (Primary Key)
- **AppointmentID**: شناسه نوبت (Foreign Key)
- **Amount**: مبلغ پرداخت
- **Method**: روش پرداخت (Cash, Card, BankTransfer, Insurance)
- **PaymentDate**: تاریخ پرداخت
- **TransactionReference**: شماره مرجع تراکنش

#### 6. جدول MedicalRecord (سوابق پزشکی)
- **RecordID**: شناسه یکتای سابقه (Primary Key)
- **AppointmentID**: شناسه نوبت (Foreign Key)
- **PatientID**: شناسه بیمار (Foreign Key)
- **Diagnosis**: تشخیص
- **Treatment**: درمان
- **Prescription**: نسخه
- **FollowUpDate**: تاریخ پیگیری

### روابط بین جداول

1. **Patient** ←→ **Appointment**: یک بیمار می‌تواند چندین نوبت داشته باشد
2. **Dentist** ←→ **Appointment**: یک دندانپزشک می‌تواند چندین نوبت داشته باشد
3. **Service** ←→ **Appointment**: یک خدمت می‌تواند در چندین نوبت استفاده شود
4. **Appointment** ←→ **Payment**: یک نوبت می‌تواند چندین پرداخت داشته باشد
5. **Appointment** ←→ **MedicalRecord**: یک نوبت می‌تواند یک سابقه پزشکی داشته باشد
6. **Patient** ←→ **MedicalRecord**: یک بیمار می‌تواند چندین سابقه پزشکی داشت باشد

### ویژگی‌های اضافی

#### Views (نمای‌ها)
- **AppointmentDetails**: نمایش اطلاعات کامل نوبت‌ها
- **DailyRevenue**: نمایش درآمد روزانه
- **PatientStatistics**: نمایش آمار بیماران

#### Stored Procedures (روال‌های ذخیره شده)
- **CreateAppointment**: ایجاد نوبت جدید
- **RecordPayment**: ثبت پرداخت
- **GetMonthlyStats**: دریافت آمار ماهانه

#### Triggers (تریگرها)
- **UpdatePatientLastVisit**: به‌روزرسانی خودکار تاریخ آخرین بازدید بیمار

### نحوه استفاده

#### 1. ایجاد پایگاه داده
```sql
-- اجرای فایل database_schema.sql
SOURCE database_schema.sql;
```

#### 2. اجرای پرس و جوهای نمونه
```sql
-- اجرای فایل sample_queries.sql
SOURCE sample_queries.sql;
```

### پرس و جوهای مهم

#### نمایش نوبت‌های امروز
```sql
SELECT 
    a.AppointmentID,
    p.FullName AS PatientName,
    d.FullName AS DentistName,
    s.ServiceName,
    a.DateTime,
    a.Status
FROM Appointment a
JOIN Patient p ON a.PatientID = p.PatientID
JOIN Dentist d ON a.DentistID = d.DentistID
JOIN Service s ON a.ServiceID = s.ServiceID
WHERE DATE(a.DateTime) = CURDATE()
ORDER BY a.DateTime;
```

#### محاسبه درآمد روزانه
```sql
SELECT 
    DATE(PaymentDate) AS PaymentDate,
    COUNT(*) AS PaymentCount,
    SUM(Amount) AS TotalAmount,
    AVG(Amount) AS AverageAmount
FROM Payment
WHERE DATE(PaymentDate) = CURDATE()
GROUP BY DATE(PaymentDate);
```

#### نمایش بیماران جدید
```sql
SELECT 
    PatientID,
    FullName,
    Phone,
    BirthDate,
    FirstVisitDate
FROM Patient
WHERE YEAR(FirstVisitDate) = YEAR(CURDATE())
AND MONTH(FirstVisitDate) = MONTH(CURDATE())
ORDER BY FirstVisitDate DESC;
```

### نکات مهم

1. **ایمنی داده‌ها**: تمام کلیدهای خارجی با قید CASCADE تعریف شده‌اند
2. **بهینه‌سازی**: Index های مناسب برای جستجوی سریع ایجاد شده‌اند
3. **یکتایی**: شماره تلفن بیماران و شماره پروانه دندانپزشکان یکتا هستند
4. **اعتبارسنجی**: وضعیت نوبت‌ها و روش‌های پرداخت با ENUM محدود شده‌اند
5. **زمان‌بندی**: فیلدهای CreatedAt و UpdatedAt برای ردیابی تغییرات

### فایل‌های موجود

- **database_schema.sql**: ایجاد جداول، داده‌های نمونه، Views، Procedures و Triggers
- **sample_queries.sql**: 30 پرس و جوی نمونه برای کاربردهای مختلف
- **README_Database.md**: این فایل توضیحات

### نیازمندی‌های سیستم

- MySQL 5.7 یا بالاتر
- یا MariaDB 10.2 یا بالاتر
- حداقل 100MB فضای خالی برای داده‌های نمونه
