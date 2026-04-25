package model;

import java.sql.Timestamp;

public class Worker {
    private int workerId;
    private String fullName;
    private String nationalId;
    private String phone;
    private String status;
    private Timestamp createdAt;
    private double totalBalance; 
    

    // 2. ضيف الـ Getter والـ Setter بتوعه
    public double getTotalBalance() {
        return totalBalance;
    }

    public void setTotalBalance(double totalBalance) {
        this.totalBalance = totalBalance;
    }

    // كونستركتور فارغ (Empty Constructor)
    public Worker() {}

    // كونستركتور كامل (للتسهيل أثناء الإنشاء)
    public Worker(int workerId, String fullName, String nationalId, String phone, String status) {
        this.workerId = workerId;
        this.fullName = fullName;
        this.nationalId = nationalId;
        this.phone = phone;
        this.status = status;
    }

    // Getters and Setters (عشان نعرف نقرأ ونكتب البيانات)
    public int getWorkerId() { return workerId; }
    public void setWorkerId(int workerId) { this.workerId = workerId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getNationalId() { return nationalId; }
    public void setNationalId(String nationalId) { this.nationalId = nationalId; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
    
    // دالة للطباعة عشان لما تحتاج تجرب تطبع بيانات العامل
    @Override
    public String toString() {
        return fullName; // ده عشان لما نحطه في قائمة منسدلة يظهر اسمه بس
    }
    // 1. المتغير
    private double dailyRate; // سعر اليومية

    // 2. دوال الـ Get و Set (عشان الخطأ يروح)
    public double getDailyRate() {
        return dailyRate;
    }

    public void setDailyRate(double dailyRate) {
        this.dailyRate = dailyRate;
    }
    
}