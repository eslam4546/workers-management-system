package gui;

import dao.PartnerDAO;
import dao.PaymentDAO;
import dao.WorkerDAO;
import model.Partner;
import model.Worker;
import javax.swing.*;
import java.awt.*;
import java.sql.Date;
import java.time.LocalDate;
import java.util.List;

public class PaymentFrame extends JFrame {

    private JComboBox<String> comboType;
    private JComboBox comboNames;
    private JTextField txtAmount, txtNotes, txtDate;
    private JButton btnSave;

    public PaymentFrame() {
        super("الخزنة - تسجيل المدفوعات والمقبوضات");
        setSize(500, 450);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel formPanel = new JPanel(new GridLayout(6, 2, 10, 20));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        formPanel.add(new JLabel("التاريخ:"));
        txtDate = new JTextField(LocalDate.now().toString());
        formPanel.add(txtDate);

        formPanel.add(new JLabel("نوع العملية:"));
        comboType = new JComboBox<>(new String[]{"دفع مستحقات لعامل", "تحصيل من مصنع/مورد"});
        formPanel.add(comboType);

        formPanel.add(new JLabel("الاسم:"));
        comboNames = new JComboBox();
        formPanel.add(comboNames);

        formPanel.add(new JLabel("المبلغ (جنيه):"));
        txtAmount = new JTextField("0");
        formPanel.add(txtAmount);

        formPanel.add(new JLabel("ملاحظات (بيان):"));
        txtNotes = new JTextField("تصفية حساب / سلفة");
        formPanel.add(txtNotes);
        
        btnSave = new JButton("تسجيل العملية");
        btnSave.setBackground(new Color(39, 174, 96));
        btnSave.setForeground(Color.WHITE);
        btnSave.setFont(new Font("Arial", Font.BOLD, 14));
        
        add(new JLabel("إدارة المدفوعات المالية", SwingConstants.CENTER), BorderLayout.NORTH);
        add(formPanel, BorderLayout.CENTER);
        add(btnSave, BorderLayout.SOUTH);

        comboType.addActionListener(e -> loadNames());
        loadNames();
        btnSave.addActionListener(e -> savePayment());
    }

    private void loadNames() {
        comboNames.removeAllItems();
        String type = (String) comboType.getSelectedItem();
        
        if (type.equals("دفع مستحقات لعامل")) {
            WorkerDAO dao = new WorkerDAO();
            List<Worker> workers = dao.getAllActiveWorkers();
            for (Worker w : workers) comboNames.addItem(w);
        } else {
            PartnerDAO dao = new PartnerDAO();
            List<Partner> partners = dao.getPartnersByType("Factory"); 
            partners.addAll(dao.getPartnersByType("Supplier"));
            for (Partner p : partners) comboNames.addItem(p);
        }
    }

    private void savePayment() {
        try {
            double amount = Double.parseDouble(txtAmount.getText());
            Date date = Date.valueOf(txtDate.getText());
            String notes = txtNotes.getText();
            String type = (String) comboType.getSelectedItem();
            
            Integer workerId = null;
            Integer partnerId = null;
            
            if (amount <= 0) {
                JOptionPane.showMessageDialog(this, "يجب إدخال مبلغ صحيح!");
                return;
            }

            if (type.equals("دفع مستحقات لعامل")) {
                Worker w = (Worker) comboNames.getSelectedItem();
                if (w != null) {
                    workerId = w.getWorkerId();
                    
                    // --- التعديل هنا: استخدام الدالة المصححة ---
                    double currentBalance = getWorkerCurrentBalance(workerId);
                    
                    if (amount > currentBalance) {
                        String message = "تنبيه هام!\n" +
                                         "رصيد العامل الحالي هو: " + (int)currentBalance + " جنيه فقط.\n" +
                                         "وأنت تحاول دفع: " + amount + " جنيه.\n" +
                                         "هذا سيجعل العامل مديوناً للشركة بـ " + (amount - currentBalance) + " جنيه.\n\n" +
                                         "هل تريد الاستمرار والدفع (بالدين)؟";
                                         
                        int choice = JOptionPane.showConfirmDialog(this, message, "تحذير تجاوز الرصيد", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                        
                        if (choice == JOptionPane.NO_OPTION) {
                            return;
                        }
                    }
                }
            } else {
                Partner p = (Partner) comboNames.getSelectedItem();
                if (p != null) partnerId = p.getPartnerId();
            }

            PaymentDAO dao = new PaymentDAO();
            if (dao.addPayment(amount, date, notes, workerId, partnerId)) {
                JOptionPane.showMessageDialog(this, "✅ تم تسجيل العملية المالية بنجاح");
                txtAmount.setText("0");
            } else {
                JOptionPane.showMessageDialog(this, "❌ فشل التسجيل");
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "تأكد من كتابة الأرقام بشكل صحيح");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, "صيغة التاريخ خطأ (YYYY-MM-DD)");
        }
    }

    // --- الدالة المصححة للعمل مع نظام السعر الجديد ---
    private double getWorkerCurrentBalance(int workerId) {
        double balance = 0.0;
        
        // 1. حساب المستحقات بناءً على نظام السعر الجديد (shifts_count * shift_price)
        String sqlWork = "SELECT SUM(shifts_count * shift_price) FROM daily_log WHERE worker_id = ?";
        
        // 2. حساب المسحوبات من جدول المدفوعات
        String sqlPay = "SELECT SUM(amount) FROM payments WHERE worker_id = ?";
        
        try (java.sql.Connection con = project_workers.DBConnection.getConnection()) {
            // حساب الشغل
            try (java.sql.PreparedStatement ps = con.prepareStatement(sqlWork)) {
                ps.setInt(1, workerId);
                try (java.sql.ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) balance += rs.getDouble(1);
                }
            }
            // خصم المدفوعات
            try (java.sql.PreparedStatement ps = con.prepareStatement(sqlPay)) {
                ps.setInt(1, workerId);
                try (java.sql.ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) balance -= rs.getDouble(1);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return balance;
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PaymentFrame().setVisible(true));
    }
}