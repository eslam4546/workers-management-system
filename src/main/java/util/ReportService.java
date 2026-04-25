package util;

import dao.PaymentDAO;
import project_workers.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.HashMap;
import java.util.Map;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.design.JRDesignQuery;
import net.sf.jasperreports.engine.design.JasperDesign;
import net.sf.jasperreports.engine.xml.JRXmlLoader;
import net.sf.jasperreports.view.JasperViewer;

public class ReportService {

 // --- 1. تقرير العمال (المعدل ليعمل مع التصميم القديم) ---
    public void generateWorkerReport(int workerId, String workerName) {
        try {
            String reportPath = System.getProperty("user.dir") + "/reports/worker_report.jrxml";

            double realTotal = calcNetBalance(workerId);
            String phone = getWorkerPhone(workerId);

            Map<String, Object> parameters = new HashMap<>();
            parameters.put("WorkerName", workerName);
            parameters.put("WorkerPhone", phone);
            parameters.put("TotalAmount", realTotal);

            // --- التعديل السحري هنا ---
            // 1. بناخد shift_price ونسميه worker_rate عشان التقرير ما يزعلش
            // 2. بنبعت 0 ونسميه daily_advance عشان خانة الخصم ماتبقاش فاضية وتضرب
            String sql = "SELECT log_date, shifts_count, " +
                         "shift_price AS worker_rate, " + 
                         "0 AS daily_advance " +
                         "FROM daily_log WHERE worker_id = " + workerId + " ORDER BY log_date";

            printReport(reportPath, sql, parameters, "كشف حساب - " + workerName);

        } catch (Exception e) {
            e.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(null, "حدث خطأ: \n" + e.getMessage());
        }
    }

    // --- 2. تقرير المصانع والموردين ---
    public void generatePartnerReport(int partnerId, String partnerName, String type) {
        try {
            String reportPath = System.getProperty("user.dir") + "/reports/partner_report.jrxml";
            
            // تحديد العمود المناسب للهوية (مصنع أم مورد)
            String idColumn = type.equals("Factory") ? "factory_id" : "supplier_id";

            // حساب الإجمالي بناءً على السعر المسجل في اليوميات (shift_price)
            double total = 0.0;
            String sumSql = "SELECT SUM(shifts_count * shift_price) FROM daily_log WHERE " + idColumn + " = ?";
            
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sumSql)) {
                ps.setInt(1, partnerId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) total = rs.getDouble(1);
                }
            }

            Map<String, Object> parameters = new HashMap<>();
            parameters.put("PartnerName", partnerName);
            parameters.put("PartnerType", type.equals("Factory") ? "المصنع" : "المورد");
            parameters.put("TotalAmount", total);

            // استعلام التقرير مع عرض اسم العامل وسعر الوردية في حينها
            String sql = "SELECT l.log_date, w.full_name AS WORKER_NAME, l.shifts_count, l.shift_price AS RATE " +
                         "FROM daily_log l " +
                         "JOIN workers w ON l.worker_id = w.worker_id " +
                         "WHERE l." + idColumn + " = " + partnerId + " " +
                         "ORDER BY l.log_date";

            printReport(reportPath, sql, parameters, "تقرير - " + partnerName);

        } catch (Exception e) {
            e.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(null, "حدث خطأ: " + e.getMessage());
        }
    }

    // --- دوال مساعدة (Helpers) ---

    private void printReport(String reportPath, String sql, Map<String, Object> params, String title) throws Exception {
        try (Connection con = DBConnection.getConnection()) {
            JRDesignQuery newQuery = new JRDesignQuery();
            newQuery.setText(sql);
            
            JasperDesign design = JRXmlLoader.load(reportPath);
            design.setQuery(newQuery);
            
            JasperReport compiledReport = JasperCompileManager.compileReport(design);
            JasperPrint print = JasperFillManager.fillReport(compiledReport, params, con);

            JasperViewer viewer = new JasperViewer(print, false);
            viewer.setTitle(title);
            viewer.setVisible(true);
        }
    }

    // تعديل دالة الحساب لتعتمد على (الورديات × السعر الجديد)
    private double calcNetBalance(int workerId) {
        double workBalance = 0.0;
        // المعادلة الجديدة الموحدة مع الخزنة وإدارة العمال
        String sql = "SELECT SUM(shifts_count * shift_price) FROM daily_log WHERE worker_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, workerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) workBalance = rs.getDouble(1);
            }
        } catch (Exception e) {}

        PaymentDAO payDao = new PaymentDAO();
        double totalPayments = payDao.getTotalPaymentsForWorker(workerId);

        return workBalance - totalPayments;
    }

    private String getWorkerPhone(int workerId) {
        String phone = "غير مسجل";
        String sql = "SELECT phone FROM workers WHERE worker_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, workerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) phone = rs.getString("phone");
            }
        } catch (Exception e) {}
        return phone;
    }
}