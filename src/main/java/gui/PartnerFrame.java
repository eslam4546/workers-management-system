package gui;

import dao.PartnerDAO;
import model.Partner;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class PartnerFrame extends JFrame {

    private JTextField txtName, txtContact, txtPhone;
    private JComboBox<String> comboType;
    private JButton btnSave;

    public PartnerFrame() {
        super("إدارة المصانع والموردين");
        setSize(450, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // DISPOSE عشان ميقفلش البرنامج كله لو فتحتها من شاشة تانية
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // --- لوحة الإدخال ---
        JPanel formPanel = new JPanel(new GridLayout(5, 2, 10, 20));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 1. الاسم
        formPanel.add(new JLabel("اسم المنشأة (المصنع/المورد):"));
        txtName = new JTextField();
        formPanel.add(txtName);

        // 2. النوع (أهم خانة)
        formPanel.add(new JLabel("نوع النشاط:"));
        String[] types = {"Factory", "Supplier"}; // لازم نفس الكلمات اللي في الداتا بيز (Check Constraint)
        comboType = new JComboBox<>(types);
        formPanel.add(comboType);

        // 3. المسؤول
        formPanel.add(new JLabel("اسم المسؤول هناك:"));
        txtContact = new JTextField();
        formPanel.add(txtContact);

        // 4. الهاتف
        formPanel.add(new JLabel("رقم الهاتف:"));
        txtPhone = new JTextField();
        formPanel.add(txtPhone);

        // مسافة فاضية
        formPanel.add(new JLabel(""));
        formPanel.add(new JLabel(""));

        // --- زر الحفظ ---
        btnSave = new JButton("حفظ شريك جديد");
        btnSave.setFont(new Font("Arial", Font.BOLD, 14));
        btnSave.setBackground(new Color(0, 102, 204)); // أزرق
        btnSave.setForeground(Color.WHITE);

        btnSave.addActionListener((ActionEvent e) -> {
            savePartner();
        });

        add(new JLabel("تسجيل المصانع والموردين", SwingConstants.CENTER), BorderLayout.NORTH);
        add(formPanel, BorderLayout.CENTER);
        add(btnSave, BorderLayout.SOUTH);
    }

    private void savePartner() {
        String name = txtName.getText();
        String type = (String) comboType.getSelectedItem();
        String contact = txtContact.getText();
        String phone = txtPhone.getText();

        if (name.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "اسم المنشأة مطلوب!", "تنبيه", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Partner p = new Partner();
        p.setPartnerName(name);
        p.setType(type);
        p.setContactPerson(contact);
        p.setPhone(phone);

        PartnerDAO dao = new PartnerDAO();
        if (dao.addPartner(p)) {
            JOptionPane.showMessageDialog(this, "✅ تم الحفظ بنجاح!");
            txtName.setText("");
            txtContact.setText("");
            txtPhone.setText("");
        } else {
            JOptionPane.showMessageDialog(this, "❌ فشل الحفظ!", "خطأ", JOptionPane.ERROR_MESSAGE);
        }
    }

    // للتجربة
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PartnerFrame().setVisible(true));
    }
}