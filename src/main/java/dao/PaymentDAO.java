package dao;

import project_workers.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Date; // انتبه للـ import ده

public class PaymentDAO {

    // 1. دالة تسجيل عملية دفع جديدة
    public boolean addPayment(double amount, Date date, String notes, Integer workerId, Integer partnerId) {
        String sql = "INSERT INTO payments (amount, payment_date, notes, worker_id, partner_id) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setDouble(1, amount);
            ps.setDate(2, date);
            ps.setString(3, notes);
            
            // التعامل مع القيم الفارغة (Null)
            // لو workerId مبعوت null، بنحط null في الداتا بيز
            if (workerId != null) ps.setInt(4, workerId); else ps.setNull(4, java.sql.Types.INTEGER);
            if (partnerId != null) ps.setInt(5, partnerId); else ps.setNull(5, java.sql.Types.INTEGER);
            
            return ps.executeUpdate() > 0;
            
        } catch (Exception e) {
            System.err.println("خطأ في تسجيل الدفع: " + e.getMessage());
            return false;
        }
    }

    // 2. دالة لحساب إجمالي المدفوعات لعامل معين (عشان نخصمها من حسابه)
    public double getTotalPaymentsForWorker(int workerId) {
        double total = 0.0;
        String sql = "SELECT SUM(amount) FROM payments WHERE worker_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setInt(1, workerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    total = rs.getDouble(1);
                }
            }
        } catch (Exception e) {
            System.err.println("خطأ حساب المدفوعات: " + e.getMessage());
        }
        return total;
    }
}