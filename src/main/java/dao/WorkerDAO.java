package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import model.Worker;
import project_workers.DBConnection; // ⚠️ تأكد أن هذا السطر يطابق مكان كلاس الاتصال عندك

public class WorkerDAO {

    // دالة لإضافة عامل جديد للداتا بيز
    public boolean addWorker(Worker worker) {
        // لاحظ: استخدمنا workers_seq.NEXTVAL لأننا في Oracle 10g
        String sql = "INSERT INTO workers (worker_id, full_name, national_id, phone, status) "
                   + "VALUES (workers_seq.NEXTVAL, ?, ?, ?, ?)";

        // استخدام try-with-resources لغلق الاتصال أوتوماتيكياً (أمان عالي)
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            // ملء علامات الاستفهام بالبيانات القادمة من "الحقيبة"
            ps.setString(1, worker.getFullName());
            ps.setString(2, worker.getNationalId());
            ps.setString(3, worker.getPhone());
            ps.setString(4, worker.getStatus());

            // تنفيذ الأمر
            int result = ps.executeUpdate();
            
            // لو النتيجة 1 يعني تم إضافة صف واحد بنجاح
            return result > 0;

        } catch (SQLException e) {
            System.err.println("❌ خطأ أثناء إضافة العامل: " + e.getMessage());
            return false;
        }
    }

    // --- منطقة التجربة (Test Area) ---
    // هذه الدالة Main مؤقتة، فقط لنتأكد أن الكود شغال قبل ما نبني الشاشات
    public static void main(String[] args) {
        // 1. تجهيز بيانات عامل وهمي للتجربة
        Worker testWorker = new Worker();
        testWorker.setFullName("تجربة محمد أحمد");
        testWorker.setNationalId("12345678901234");
        testWorker.setPhone("01000000000");
        testWorker.setStatus("Active");

        // 2. محاولة الإضافة
        WorkerDAO dao = new WorkerDAO();
        boolean isAdded = dao.addWorker(testWorker);

        // 3. النتيجة
        if (isAdded) {
            System.out.println("✅ نجاح! تم إضافة العامل للداتا بيز.");
        } else {
            System.out.println("❌ فشل! لم يتم الإضافة.");
        }
    }
    
public java.util.List<model.Worker> getAllActiveWorkers() {
        java.util.List<model.Worker> list = new java.util.ArrayList<>();
        String sql = "SELECT * FROM workers WHERE status = 'Active' ORDER BY worker_id";
        
        try (java.sql.Connection con = project_workers.DBConnection.getConnection();
             java.sql.PreparedStatement ps = con.prepareStatement(sql);
             java.sql.ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                model.Worker w = new model.Worker();
                w.setWorkerId(rs.getInt("worker_id"));
                w.setFullName(rs.getString("full_name"));
                w.setNationalId(rs.getString("national_id"));
                w.setPhone(rs.getString("phone"));
                w.setStatus(rs.getString("status"));
                // بنجيب سعر اليومية الافتراضي (للعرض فقط)
                try { w.setDailyRate(rs.getDouble("daily_rate")); } catch(Exception e) { w.setDailyRate(0); }

                // --- الحساب الأصلي النضيف (بدون بونص) ---
                
                // 1. حساب العامل اشتغل بكام فلوس؟ (عدد الورديات * سعر الوردية في وقتها)
                // لاحظ: بنضرب السعر في العدد جوه الداتا بيز نفسها
                double totalEarnings = 0;
                String sqlEarn = "SELECT SUM(shifts_count * shift_price) FROM daily_log WHERE worker_id = ?";
                try (java.sql.PreparedStatement ps2 = con.prepareStatement(sqlEarn)) {
                    ps2.setInt(1, w.getWorkerId());
                    java.sql.ResultSet rs2 = ps2.executeQuery();
                    if (rs2.next()) totalEarnings = rs2.getDouble(1);
                }

                // 2. حساب العامل سحب كام؟
                double totalPaid = 0;
                String sqlPay = "SELECT SUM(amount) FROM payments WHERE worker_id = ?";
                try (java.sql.PreparedStatement ps3 = con.prepareStatement(sqlPay)) {
                    ps3.setInt(1, w.getWorkerId());
                    java.sql.ResultSet rs3 = ps3.executeQuery();
                    if (rs3.next()) totalPaid = rs3.getDouble(1);
                }

                // 3. الرصيد النهائي
                w.setTotalBalance(totalEarnings - totalPaid);
                
                list.add(w);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
    // دالة تعديل بيانات عامل موجود (Update)
    public boolean updateWorker(Worker worker) {
        String sql = "UPDATE workers SET full_name=?, national_id=?, phone=?, status=? WHERE worker_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setString(1, worker.getFullName());
            ps.setString(2, worker.getNationalId());
            ps.setString(3, worker.getPhone());
            ps.setString(4, worker.getStatus()); // هنا مربط الفرس (نغير الحالة)
            ps.setInt(5, worker.getWorkerId());  // بنعدل بناءً على الـ ID
            
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("خطأ في التعديل: " + e.getMessage());
            return false;
        }
    }

    // دالة حذف عامل (Delete)
    public boolean deleteWorker(int workerId) {
        String sql = "DELETE FROM workers WHERE worker_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setInt(1, workerId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("خطأ في الحذف (قد يكون للعامل يوميات مسجلة): " + e.getMessage());
            return false;
        }
    }
    
    // دالة لتحديث السعر فقط (للاستخدام في التعديل الجماعي)
    public boolean updateWorkerRate(int workerId, double newRate) {
        String sql = "UPDATE workers SET daily_rate = ? WHERE worker_id = ?";
        try (java.sql.Connection con = project_workers.DBConnection.getConnection();
             java.sql.PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setDouble(1, newRate);
            ps.setInt(2, workerId);
            
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            return false;
        }
    }
    
}