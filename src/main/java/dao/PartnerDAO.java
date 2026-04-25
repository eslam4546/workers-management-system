package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import model.Partner;
import project_workers.DBConnection; // تأكد من المسار زي المرة اللي فاتت

public class PartnerDAO {

    public boolean addPartner(Partner partner) {
        // جملة الإدخال مع العداد التلقائي
        String sql = "INSERT INTO partners (partner_id, partner_name, type, contact_person, phone) "
                   + "VALUES (partners_seq.NEXTVAL, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, partner.getPartnerName());
            ps.setString(2, partner.getType()); // هنا هنحدد نوعه (مصنع ولا مورد)
            ps.setString(3, partner.getContactPerson());
            ps.setString(4, partner.getPhone());

            int result = ps.executeUpdate();
            return result > 0;

        } catch (SQLException e) {
            System.err.println("❌ خطأ أثناء إضافة الشريك: " + e.getMessage());
            return false;
        }
    }
    // دالة تجيب الشركاء حسب النوع (Factory أو Supplier)
    public java.util.List<Partner> getPartnersByType(String type) {
        java.util.List<Partner> list = new java.util.ArrayList<>();
        String sql = "SELECT * FROM partners WHERE type = ? ORDER BY partner_name";
        
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ps.setString(1, type);
            try (java.sql.ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Partner p = new Partner();
                    p.setPartnerId(rs.getInt("partner_id"));
                    p.setPartnerName(rs.getString("partner_name"));
                    p.setType(rs.getString("type"));
                    list.add(p);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching partners: " + e.getMessage());
        }
        return list;
    }
}