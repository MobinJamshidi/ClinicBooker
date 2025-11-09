-- =============================================
-- پرس و جوهای نمونه برای سیستم مدیریت کلینیک دندانپزشکی
-- Sample Queries for Dental Clinic Management System
-- =============================================

-- =============================================
-- 1. نمایش تمام بیماران
-- =============================================
SELECT 
    PatientID,
    FullName,
    Phone,
    BirthDate,
    Address,
    FirstVisitDate
FROM Patient
ORDER BY FullName;

-- =============================================
-- 2. نمایش تمام دندانپزشکان و تخصص آن‌ها
-- =============================================
SELECT 
    DentistID,
    FullName,
    Specialization,
    LicenseNumber,
    WorkingHours
FROM Dentist
ORDER BY Specialization, FullName;

-- =============================================
-- 3. نمایش تمام خدمات و قیمت آن‌ها
-- =============================================
SELECT 
    ServiceID,
    ServiceName,
    Cost,
    Duration,
    Description
FROM Service
ORDER BY Cost DESC;

-- =============================================
-- 4. نمایش نوبت‌های امروز
-- =============================================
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

-- =============================================
-- 5. نمایش نوبت‌های یک بیمار خاص
-- =============================================
SELECT 
    a.AppointmentID,
    p.FullName AS PatientName,
    d.FullName AS DentistName,
    s.ServiceName,
    a.DateTime,
    a.Status,
    a.Notes
FROM Appointment a
JOIN Patient p ON a.PatientID = p.PatientID
JOIN Dentist d ON a.DentistID = d.DentistID
JOIN Service s ON a.ServiceID = s.ServiceID
WHERE p.FullName = 'علی احمدی'
ORDER BY a.DateTime DESC;

-- =============================================
-- 6. نمایش نوبت‌های یک دندانپزشک خاص
-- =============================================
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
WHERE d.FullName = 'دکتر احمد محمدی'
ORDER BY a.DateTime;

-- =============================================
-- 7. نمایش پرداخت‌های امروز
-- =============================================
SELECT 
    p.PaymentID,
    a.AppointmentID,
    pat.FullName AS PatientName,
    p.Amount,
    p.Method,
    p.PaymentDate,
    p.TransactionReference
FROM Payment p
JOIN Appointment a ON p.AppointmentID = a.AppointmentID
JOIN Patient pat ON a.PatientID = pat.PatientID
WHERE DATE(p.PaymentDate) = CURDATE()
ORDER BY p.PaymentDate DESC;

-- =============================================
-- 8. محاسبه درآمد روزانه
-- =============================================
SELECT 
    DATE(PaymentDate) AS PaymentDate,
    COUNT(*) AS PaymentCount,
    SUM(Amount) AS TotalAmount,
    AVG(Amount) AS AverageAmount
FROM Payment
WHERE DATE(PaymentDate) = CURDATE()
GROUP BY DATE(PaymentDate);

-- =============================================
-- 9. نمایش بیمارانی که بیشترین تعداد نوبت را دارند
-- =============================================
SELECT 
    p.PatientID,
    p.FullName,
    p.Phone,
    COUNT(a.AppointmentID) AS AppointmentCount
FROM Patient p
JOIN Appointment a ON p.PatientID = a.PatientID
GROUP BY p.PatientID, p.FullName, p.Phone
ORDER BY AppointmentCount DESC
LIMIT 10;

-- =============================================
-- 10. نمایش دندانپزشکانی که بیشترین تعداد نوبت را دارند
-- =============================================
SELECT 
    d.DentistID,
    d.FullName,
    d.Specialization,
    COUNT(a.AppointmentID) AS AppointmentCount
FROM Dentist d
JOIN Appointment a ON d.DentistID = a.DentistID
GROUP BY d.DentistID, d.FullName, d.Specialization
ORDER BY AppointmentCount DESC;

-- =============================================
-- 11. نمایش خدمات محبوب (بیشترین درخواست)
-- =============================================
SELECT 
    s.ServiceID,
    s.ServiceName,
    s.Cost,
    COUNT(a.AppointmentID) AS RequestCount,
    SUM(s.Cost) AS TotalRevenue
FROM Service s
JOIN Appointment a ON s.ServiceID = a.ServiceID
GROUP BY s.ServiceID, s.ServiceName, s.Cost
ORDER BY RequestCount DESC;

-- =============================================
-- 12. نمایش نوبت‌های لغو شده
-- =============================================
SELECT 
    a.AppointmentID,
    p.FullName AS PatientName,
    d.FullName AS DentistName,
    s.ServiceName,
    a.DateTime,
    a.Notes
FROM Appointment a
JOIN Patient p ON a.PatientID = p.PatientID
JOIN Dentist d ON a.DentistID = d.DentistID
JOIN Service s ON a.ServiceID = s.ServiceID
WHERE a.Status = 'Cancelled'
ORDER BY a.DateTime DESC;

-- =============================================
-- 13. نمایش بیمارانی که نوبت لغو کرده‌اند
-- =============================================
SELECT 
    p.PatientID,
    p.FullName,
    p.Phone,
    COUNT(CASE WHEN a.Status = 'Cancelled' THEN 1 END) AS CancelledCount,
    COUNT(a.AppointmentID) AS TotalAppointments
FROM Patient p
JOIN Appointment a ON p.PatientID = a.PatientID
GROUP BY p.PatientID, p.FullName, p.Phone
HAVING CancelledCount > 0
ORDER BY CancelledCount DESC;

-- =============================================
-- 14. نمایش درآمد ماهانه
-- =============================================
SELECT 
    YEAR(PaymentDate) AS Year,
    MONTH(PaymentDate) AS Month,
    COUNT(*) AS PaymentCount,
    SUM(Amount) AS TotalAmount,
    AVG(Amount) AS AverageAmount
FROM Payment
WHERE YEAR(PaymentDate) = YEAR(CURDATE())
GROUP BY YEAR(PaymentDate), MONTH(PaymentDate)
ORDER BY Year DESC, Month DESC;

-- =============================================
-- 15. نمایش بیماران جدید (ماه جاری)
-- =============================================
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

-- =============================================
-- 16. نمایش نوبت‌های فردا
-- =============================================
SELECT 
    a.AppointmentID,
    p.FullName AS PatientName,
    p.Phone AS PatientPhone,
    d.FullName AS DentistName,
    s.ServiceName,
    a.DateTime,
    a.Status
FROM Appointment a
JOIN Patient p ON a.PatientID = p.PatientID
JOIN Dentist d ON a.DentistID = d.DentistID
JOIN Service s ON a.ServiceID = s.ServiceID
WHERE DATE(a.DateTime) = DATE_ADD(CURDATE(), INTERVAL 1 DAY)
ORDER BY a.DateTime;

-- =============================================
-- 17. نمایش سوابق پزشکی یک بیمار
-- =============================================
SELECT 
    mr.RecordID,
    p.FullName AS PatientName,
    d.FullName AS DentistName,
    s.ServiceName,
    mr.Diagnosis,
    mr.Treatment,
    mr.Prescription,
    mr.FollowUpDate,
    a.DateTime AS AppointmentDate
FROM MedicalRecord mr
JOIN Patient p ON mr.PatientID = p.PatientID
JOIN Appointment a ON mr.AppointmentID = a.AppointmentID
JOIN Dentist d ON a.DentistID = d.DentistID
JOIN Service s ON a.ServiceID = s.ServiceID
WHERE p.FullName = 'علی احمدی'
ORDER BY a.DateTime DESC;

-- =============================================
-- 18. نمایش پرداخت‌های نقدی
-- =============================================
SELECT 
    p.PaymentID,
    pat.FullName AS PatientName,
    p.Amount,
    p.PaymentDate,
    p.TransactionReference
FROM Payment p
JOIN Appointment a ON p.AppointmentID = a.AppointmentID
JOIN Patient pat ON a.PatientID = pat.PatientID
WHERE p.Method = 'Cash'
ORDER BY p.PaymentDate DESC;

-- =============================================
-- 19. نمایش پرداخت‌های بیمه
-- =============================================
SELECT 
    p.PaymentID,
    pat.FullName AS PatientName,
    p.Amount,
    p.PaymentDate,
    p.TransactionReference
FROM Payment p
JOIN Appointment a ON p.AppointmentID = a.AppointmentID
JOIN Patient pat ON a.PatientID = pat.PatientID
WHERE p.Method = 'Insurance'
ORDER BY p.PaymentDate DESC;

-- =============================================
-- 20. نمایش آمار کلی کلینیک
-- =============================================
SELECT 
    (SELECT COUNT(*) FROM Patient) AS TotalPatients,
    (SELECT COUNT(*) FROM Dentist) AS TotalDentists,
    (SELECT COUNT(*) FROM Service) AS TotalServices,
    (SELECT COUNT(*) FROM Appointment) AS TotalAppointments,
    (SELECT COUNT(*) FROM Payment) AS TotalPayments,
    (SELECT SUM(Amount) FROM Payment) AS TotalRevenue,
    (SELECT AVG(Amount) FROM Payment) AS AveragePayment;

-- =============================================
-- 21. نمایش نوبت‌های هفته جاری
-- =============================================
SELECT 
    a.AppointmentID,
    p.FullName AS PatientName,
    d.FullName AS DentistName,
    s.ServiceName,
    a.DateTime,
    a.Status,
    DAYNAME(a.DateTime) AS DayName
FROM Appointment a
JOIN Patient p ON a.PatientID = p.PatientID
JOIN Dentist d ON a.DentistID = d.DentistID
JOIN Service s ON a.ServiceID = s.ServiceID
WHERE YEARWEEK(a.DateTime) = YEARWEEK(CURDATE())
ORDER BY a.DateTime;

-- =============================================
-- 22. نمایش بیمارانی که نیاز به پیگیری دارند
-- =============================================
SELECT 
    p.PatientID,
    p.FullName,
    p.Phone,
    mr.FollowUpDate,
    mr.Diagnosis,
    DATEDIFF(CURDATE(), mr.FollowUpDate) AS DaysOverdue
FROM Patient p
JOIN MedicalRecord mr ON p.PatientID = mr.PatientID
WHERE mr.FollowUpDate < CURDATE()
ORDER BY DaysOverdue DESC;

-- =============================================
-- 23. نمایش درآمد بر اساس روش پرداخت
-- =============================================
SELECT 
    Method,
    COUNT(*) AS PaymentCount,
    SUM(Amount) AS TotalAmount,
    AVG(Amount) AS AverageAmount,
    (SUM(Amount) / (SELECT SUM(Amount) FROM Payment) * 100) AS Percentage
FROM Payment
GROUP BY Method
ORDER BY TotalAmount DESC;

-- =============================================
-- 24. نمایش نوبت‌های خالی (بدون پرداخت)
-- =============================================
SELECT 
    a.AppointmentID,
    p.FullName AS PatientName,
    d.FullName AS DentistName,
    s.ServiceName,
    s.Cost,
    a.DateTime,
    a.Status
FROM Appointment a
JOIN Patient p ON a.PatientID = p.PatientID
JOIN Dentist d ON a.DentistID = d.DentistID
JOIN Service s ON a.ServiceID = s.ServiceID
LEFT JOIN Payment pay ON a.AppointmentID = pay.AppointmentID
WHERE pay.PaymentID IS NULL
ORDER BY a.DateTime;

-- =============================================
-- 25. نمایش آمار سنی بیماران
-- =============================================
SELECT 
    CASE 
        WHEN TIMESTAMPDIFF(YEAR, BirthDate, CURDATE()) < 18 THEN 'زیر 18 سال'
        WHEN TIMESTAMPDIFF(YEAR, BirthDate, CURDATE()) BETWEEN 18 AND 30 THEN '18-30 سال'
        WHEN TIMESTAMPDIFF(YEAR, BirthDate, CURDATE()) BETWEEN 31 AND 50 THEN '31-50 سال'
        WHEN TIMESTAMPDIFF(YEAR, BirthDate, CURDATE()) BETWEEN 51 AND 70 THEN '51-70 سال'
        ELSE 'بالای 70 سال'
    END AS AgeGroup,
    COUNT(*) AS PatientCount,
    (COUNT(*) / (SELECT COUNT(*) FROM Patient) * 100) AS Percentage
FROM Patient
GROUP BY AgeGroup
ORDER BY PatientCount DESC;

-- =============================================
-- 26. نمایش نوبت‌های اضطراری (امروز)
-- =============================================
SELECT 
    a.AppointmentID,
    p.FullName AS PatientName,
    p.Phone,
    d.FullName AS DentistName,
    s.ServiceName,
    a.DateTime,
    a.Notes
FROM Appointment a
JOIN Patient p ON a.PatientID = p.PatientID
JOIN Dentist d ON a.DentistID = d.DentistID
JOIN Service s ON a.ServiceID = s.ServiceID
WHERE DATE(a.DateTime) = CURDATE()
AND (a.Notes LIKE '%اضطراری%' OR a.Notes LIKE '%فوری%' OR s.ServiceName LIKE '%کشیدن%')
ORDER BY a.DateTime;

-- =============================================
-- 27. نمایش درآمد بر اساس تخصص دندانپزشک
-- =============================================
SELECT 
    d.Specialization,
    COUNT(DISTINCT a.AppointmentID) AS AppointmentCount,
    SUM(p.Amount) AS TotalRevenue,
    AVG(p.Amount) AS AverageRevenue
FROM Dentist d
JOIN Appointment a ON d.DentistID = a.DentistID
JOIN Payment p ON a.AppointmentID = p.AppointmentID
GROUP BY d.Specialization
ORDER BY TotalRevenue DESC;

-- =============================================
-- 28. نمایش بیمارانی که بیشترین مبلغ را پرداخت کرده‌اند
-- =============================================
SELECT 
    p.PatientID,
    p.FullName,
    p.Phone,
    COUNT(pay.PaymentID) AS PaymentCount,
    SUM(pay.Amount) AS TotalPaid,
    AVG(pay.Amount) AS AveragePayment
FROM Patient p
JOIN Appointment a ON p.PatientID = a.PatientID
JOIN Payment pay ON a.AppointmentID = pay.AppointmentID
GROUP BY p.PatientID, p.FullName, p.Phone
ORDER BY TotalPaid DESC
LIMIT 10;

-- =============================================
-- 29. نمایش نوبت‌های تکمیل شده این ماه
-- =============================================
SELECT 
    DATE(a.DateTime) AS AppointmentDate,
    COUNT(*) AS CompletedAppointments,
    SUM(s.Cost) AS TotalRevenue
FROM Appointment a
JOIN Service s ON a.ServiceID = s.ServiceID
WHERE a.Status = 'Completed'
AND YEAR(a.DateTime) = YEAR(CURDATE())
AND MONTH(a.DateTime) = MONTH(CURDATE())
GROUP BY DATE(a.DateTime)
ORDER BY AppointmentDate;

-- =============================================
-- 30. نمایش خلاصه عملکرد روزانه
-- =============================================
SELECT 
    CURDATE() AS Today,
    (SELECT COUNT(*) FROM Appointment WHERE DATE(DateTime) = CURDATE()) AS TodayAppointments,
    (SELECT COUNT(*) FROM Appointment WHERE DATE(DateTime) = CURDATE() AND Status = 'Completed') AS CompletedToday,
    (SELECT COUNT(*) FROM Appointment WHERE DATE(DateTime) = CURDATE() AND Status = 'Cancelled') AS CancelledToday,
    (SELECT SUM(Amount) FROM Payment WHERE DATE(PaymentDate) = CURDATE()) AS TodayRevenue,
    (SELECT COUNT(DISTINCT PatientID) FROM Appointment WHERE DATE(DateTime) = CURDATE()) AS UniquePatientsToday;
