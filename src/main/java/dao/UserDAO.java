package dao;

import project_workers.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class UserDAO {

    // دالة التحقق من الدخول
    public boolean checkLogin(String username, String password) {
        boolean isValid = false;
        
        // بنسأل الداتا بيز: هل فيه يوزر بالاسم ده والباسورد ده؟
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
        
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setString(1, username);
            ps.setString(2, password);
            
            try (ResultSet rs = ps.executeQuery()) {
                // لو الـ ResultSet رجع بنتيجة (next == true) يبقى البيانات صح
                if (rs.next()) {
                    isValid = true;
                }
            }
        } catch (Exception e) {
            System.err.println("خطأ في تسجيل الدخول: " + e.getMessage());
        }
        
        return isValid;
    }
    
    // (اختياري) دالة تغيير الباسورد للمستقبل
    public boolean changePassword(String username, String newPassword) {
        String sql = "UPDATE users SET password = ? WHERE username = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setString(1, newPassword);
            ps.setString(2, username);
            
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            return false;
        }
    }
}