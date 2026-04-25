package model;

import java.sql.Date;

public class DailyLog {
    private int logId;
    private Date logDate;
    private int workerId;
    private int factoryId;
    private int supplierId;
    private double shiftsCount;
    private double workerRate;
    private double clientRate;
    private double dailyAdvance;
    private double shiftPrice;
    private String factoryName;
    private String supplierName;
    public DailyLog() {}

    public int getLogId() { return logId; }
    public void setLogId(int logId) { this.logId = logId; }

    public Date getLogDate() { return logDate; }
    public void setLogDate(Date logDate) { this.logDate = logDate; }

    public int getWorkerId() { return workerId; }
    public void setWorkerId(int workerId) { this.workerId = workerId; }

    public int getFactoryId() { return factoryId; }
    public void setFactoryId(int factoryId) { this.factoryId = factoryId; }

    public int getSupplierId() { return supplierId; }
    public void setSupplierId(int supplierId) { this.supplierId = supplierId; }

    public double getShiftsCount() { return shiftsCount; }
    public void setShiftsCount(double shiftsCount) { this.shiftsCount = shiftsCount; }

    public double getWorkerRate() { return workerRate; }
    public void setWorkerRate(double workerRate) { this.workerRate = workerRate; }

    public double getClientRate() { return clientRate; }
    public void setClientRate(double clientRate) { this.clientRate = clientRate; }

    public double getDailyAdvance() { return dailyAdvance; }
    public void setDailyAdvance(double dailyAdvance) { this.dailyAdvance = dailyAdvance; }

    
    private String workerName;

    // Getters and Setters
   
    public double getShiftPrice() { return shiftPrice; }
    public void setShiftPrice(double shiftPrice) { this.shiftPrice = shiftPrice; }

    // دوال الاسم الجديد
    public String getWorkerName() { return workerName; }
    public void setWorkerName(String workerName) { this.workerName = workerName; }
   // --- ضيف الـ Getters و Setters للجدد ---
    public String getFactoryName() { return factoryName; }
    public void setFactoryName(String factoryName) { this.factoryName = factoryName; }

    public String getSupplierName() { return supplierName; }
    public void setSupplierName(String supplierName) { this.supplierName = supplierName; }
}