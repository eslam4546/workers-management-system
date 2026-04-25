package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.DailyLog;
import project_workers.DBConnection;

public class DailyLogDAO {

    // --- 1. دالة الإضافة الرئيسية (بتاخد كل التفاصيل: 5 متغيرات) ---
    // دي اللي شاشة "تسجيل الحضور" بتستخدمها دلوقتي
    public boolean addDailyLog(int workerId, double shifts, double price, int factoryId, int supplierId) {
        String sql = "INSERT INTO daily_log (worker_id, shifts_count, shift_price, factory_id, supplier_id, log_date) VALUES (?, ?, ?, ?, ?, SYSDATE)";
        
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setInt(1, workerId);
            ps.setDouble(2, shifts);
            ps.setDouble(3, price);
            
            // التعامل مع القيم الفارغة للمصنع والمورد
            if (factoryId == 0) ps.setNull(4, java.sql.Types.INTEGER);
            else ps.setInt(4, factoryId);
            
            if (supplierId == 0) ps.setNull(5, java.sql.Types.INTEGER);
            else ps.setInt(5, supplierId);

            return ps.executeUpdate() > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // --- 2. دالة إضافة مختصرة (للتوافق مع الكود القديم) ---
    // لو حد نادى الدالة بـ 3 متغيرات بس، نبعت أصفار للمصنع والمورد
    public boolean addDailyLog(int workerId, double shifts, double price) {
        return addDailyLog(workerId, shifts, price, 0, 0);
    }

    // --- 3. دالة إضافة باستخدام الكائن (DailyLog object) ---
    // دي اللي كانت مطلعة Error عندك، صلحناها عشان تنادي الدالة الرئيسية صح
    public boolean addDailyLog(DailyLog log) {
        // بنبعت 0 للمصنع والمورد لأن كائن DailyLog حالياً مبيخزنش الـ IDs بتاعتهم (بيخزن الأسماء بس للعرض)
        return addDailyLog(log.getWorkerId(), log.getShiftsCount(), log.getShiftPrice(), 0, 0);
    }

    // --- 4. دالة جلب اليوميات (لشاشة التعديل) ---
    public List<DailyLog> getLogsByDate(java.sql.Date date) {
        List<DailyLog> list = new ArrayList<>();
        String sql = "SELECT l.log_id, w.full_name, l.shifts_count, l.shift_price, " +
                     "f.partner_name AS factory_name, " +
                     "s.partner_name AS supplier_name " +
                     "FROM daily_log l " +
                     "JOIN workers w ON l.worker_id = w.worker_id " +
                     "LEFT JOIN partners f ON l.factory_id = f.partner_id " +
                     "LEFT JOIN partners s ON l.supplier_id = s.partner_id " +
                     "WHERE l.log_date = ?";
                     
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, date);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                DailyLog log = new DailyLog();
                log.setLogId(rs.getInt("log_id"));
                log.setWorkerName(rs.getString("full_name"));
                log.setShiftsCount(rs.getDouble("shifts_count"));
                log.setShiftPrice(rs.getDouble("shift_price"));
                log.setFactoryName(rs.getString("factory_name"));
                log.setSupplierName(rs.getString("supplier_name"));
                list.add(log);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    // --- 5. دالة التعديل ---
    public boolean updateLog(int logId, double count, double price) {
        String sql = "UPDATE daily_log SET shifts_count = ?, shift_price = ? WHERE log_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDouble(1, count);
            ps.setDouble(2, price);
            ps.setInt(3, logId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // --- 6. دالة الحذف ---
    public boolean deleteLog(int logId) {
        String sql = "DELETE FROM daily_log WHERE log_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, logId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}