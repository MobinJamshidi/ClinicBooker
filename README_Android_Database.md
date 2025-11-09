# اتصال پایگاه داده SQLite به اپلیکیشن Android
## SQLite Database Integration with Android App

### توضیحات کلی
این پروژه نشان می‌دهد که چگونه می‌توان پایگاه داده SQLite را با اپلیکیشن Android متصل کرد و از آن در UI استفاده نمود.

### فایل‌های ایجاد شده

#### 1. Database Layer
- **`DatabaseHelper.kt`**: کلاس اصلی برای مدیریت پایگاه داده SQLite
- **`DentistDAO.kt`**: Data Access Object برای عملیات دندانپزشکان
- **`AppointmentDAO.kt`**: Data Access Object برای عملیات نوبت‌ها

#### 2. Repository Layer
- **`ClinicRepository.kt`**: Repository pattern برای مدیریت داده‌ها

#### 3. ViewModel Layer
- **`ClinicViewModel.kt`**: ViewModel برای مدیریت state و business logic

#### 4. UI Layer
- **`ViewDoctorsDatabase.kt`**: صفحه نمایش دندانپزشکان با اتصال به پایگاه داده
- **`AppointmentsDatabase.kt`**: صفحه نمایش نوبت‌ها با اتصال به پایگاه داده

### ویژگی‌های کلیدی

#### ✅ اتصال کامل به SQLite
- ایجاد جداول خودکار
- درج داده‌های نمونه
- عملیات CRUD کامل

#### ✅ Architecture Pattern
- **MVVM Pattern**: Model-View-ViewModel
- **Repository Pattern**: جداسازی منطق داده
- **DAO Pattern**: دسترسی به داده‌ها

#### ✅ UI Features
- **Real-time Data**: نمایش داده‌های زنده از پایگاه داده
- **Search & Filter**: جستجو و فیلتر کردن
- **Loading States**: نمایش وضعیت بارگذاری
- **Error Handling**: مدیریت خطاها

### نحوه استفاده

#### 1. در MainScreen.kt
```kotlin
// استفاده از screens جدید با پایگاه داده
"doctors" -> {
    ViewDoctorsDatabaseScreen(
        onBackClick = { currentScreen = "main" },
        onAppointmentCreated = { appointment ->
            // مدیریت نوبت جدید
        }
    )
}

"appointments" -> {
    AppointmentsDatabaseScreen(
        onBackClick = { currentScreen = "main" },
        newAppointments = appointments
    )
}
```

#### 2. در ViewModel
```kotlin
val viewModel: ClinicViewModel = viewModel()
val doctors by viewModel.filteredDoctors.collectAsState()
val isLoading by viewModel.isLoading.collectAsState()

// جستجوی دندانپزشکان
viewModel.searchDoctors("دکتر احمد")

// فیلتر بر اساس تخصص
viewModel.filterDoctorsBySpecialization("ارتودنسی")
```

#### 3. در Repository
```kotlin
val repository = ClinicRepository(context)

// دریافت تمام دندانپزشکان
val doctors = repository.getAllDentists()

// جستجوی دندانپزشکان
val searchResults = repository.searchDentists("احمد")

// ایجاد نوبت جدید
val appointmentId = repository.insertAppointment(appointment)
```

### عملیات پایگاه داده

#### دندانپزشکان (Dentists)
- ✅ دریافت تمام دندانپزشکان
- ✅ جستجو بر اساس نام یا تخصص
- ✅ فیلتر بر اساس تخصص
- ✅ ایجاد، ویرایش و حذف دندانپزشک
- ✅ دریافت آمار

#### نوبت‌ها (Appointments)
- ✅ دریافت تمام نوبت‌ها
- ✅ دریافت نوبت‌های امروز
- ✅ فیلتر بر اساس وضعیت
- ✅ ایجاد و به‌روزرسانی نوبت
- ✅ تغییر وضعیت نوبت

### مزایای استفاده از پایگاه داده

#### 1. **Performance**
- داده‌ها در حافظه محلی ذخیره می‌شوند
- دسترسی سریع به اطلاعات
- عدم نیاز به اتصال اینترنت

#### 2. **Data Persistence**
- داده‌ها پس از بستن اپلیکیشن حفظ می‌شوند
- امکان ذخیره تاریخچه کامل
- پشتیبان‌گیری خودکار

#### 3. **Scalability**
- قابلیت اضافه کردن جداول جدید
- امکان پیچیده‌تر کردن queries
- پشتیبانی از روابط پیچیده

#### 4. **Offline Support**
- کارکرد بدون اتصال اینترنت
- همگام‌سازی بعدی با سرور
- تجربه کاربری بهتر

### مقایسه با روش قبلی

#### روش قبلی (File-based)
```kotlin
// ذخیره در فایل
fun saveAppointmentsToFile(appointments: List<Appointment>) {
    // کد ذخیره در فایل
}

// خواندن از فایل
fun loadAppointmentsFromFile(): List<Appointment> {
    // کد خواندن از فایل
}
```

#### روش جدید (Database-based)
```kotlin
// ذخیره در پایگاه داده
fun createAppointment(appointment: Appointment) {
    viewModel.createAppointment(appointment)
}

// خواندن از پایگاه داده
val appointments by viewModel.appointments.collectAsState()
```

### نکات مهم

1. **Thread Safety**: تمام عملیات پایگاه داده در background thread انجام می‌شود
2. **Memory Management**: ViewModel به‌طور خودکار database connection را می‌بندد
3. **Error Handling**: خطاها به‌طور مناسب مدیریت و نمایش داده می‌شوند
4. **State Management**: UI state با LiveData مدیریت می‌شود

### مراحل بعدی

1. **اضافه کردن جداول بیشتر**: Patient, Service, Payment, MedicalRecord
2. **پیچیده‌تر کردن Queries**: گزارش‌های پیشرفته
3. **Data Synchronization**: همگام‌سازی با سرور
4. **Backup & Restore**: پشتیبان‌گیری و بازیابی
5. **Migration**: به‌روزرسانی schema پایگاه داده

### نتیجه‌گیری

با استفاده از این architecture، اپلیکیشن شما:
- ✅ **قابل اعتمادتر** می‌شود
- ✅ **سریع‌تر** عمل می‌کند  
- ✅ **قابل توسعه‌تر** می‌شود
- ✅ **تجربه کاربری بهتری** ارائه می‌دهد

این روش استاندارد صنعتی برای توسعه اپلیکیشن‌های Android است و برای پروژه‌های بزرگ و کوچک مناسب می‌باشد.
