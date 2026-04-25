package gui;

import dao.PartnerDAO;
import dao.WorkerDAO;
import model.Partner;
import model.Worker;
import util.ReportService;
import javax.swing.*;
import java.awt.*;
import java.util.List;

public class ReportsFrame extends JFrame {
    
    
    

    public ReportsFrame() {
        super("مركز التقارير الموحد");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // استخدام نظام التبويبات (Tabs)
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Arial", Font.BOLD, 14));
        
        // التبويب 1: تقارير العمال (الكود القديم)
        tabbedPane.addTab("تقارير العمال", createWorkerPanel());
        
        // التبويب 2: تقارير المصانع والموردين (الجديد)
        tabbedPane.addTab("تقارير المصانع/الموردين", createPartnerPanel());
        
        add(tabbedPane);
    }

    // --- لوحة العمال ---
    private JPanel createWorkerPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JComboBox<Worker> comboWorkers = new JComboBox<>();
        comboWorkers.setPreferredSize(new Dimension(250, 30));
        
        // تحميل العمال
        WorkerDAO dao = new WorkerDAO();
        for (Worker w : dao.getAllActiveWorkers()) comboWorkers.addItem(w);

        JButton btnPrint = new JButton("طباعة كشف حساب عامل");
        styleButton(btnPrint, new Color(255, 140, 0));
        
        btnPrint.addActionListener(e -> {
            Worker selected = (Worker) comboWorkers.getSelectedItem();
            if (selected != null) {
                new ReportService().generateWorkerReport(selected.getWorkerId(), selected.getFullName());
            }
        });

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("اختر العامل:"), gbc);
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(comboWorkers, gbc);
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(btnPrint, gbc);
        
        return panel;
    }

    // --- لوحة المصانع والموردين ---
    private JPanel createPartnerPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // اختيار النوع
        JComboBox<String> comboType = new JComboBox<>(new String[]{"Factory", "Supplier"});
        JComboBox<Partner> comboPartners = new JComboBox<>();
        comboPartners.setPreferredSize(new Dimension(250, 30));

        // عند تغيير النوع، نحدث قائمة الأسماء
        comboType.addActionListener(e -> {
            comboPartners.removeAllItems();
            PartnerDAO dao = new PartnerDAO();
            String type = (String) comboType.getSelectedItem();
            for (Partner p : dao.getPartnersByType(type)) comboPartners.addItem(p);
        });

        // تحميل مبدئي للمصانع
        comboType.setSelectedIndex(0); 

        JButton btnPrint = new JButton("طباعة كشف الحساب");
        styleButton(btnPrint, new Color(142, 68, 173)); // بنفسجي

        btnPrint.addActionListener(e -> {
            Partner selected = (Partner) comboPartners.getSelectedItem();
            if (selected != null) {
                new ReportService().generatePartnerReport(selected.getPartnerId(), selected.getPartnerName(), selected.getType());
            }
        });

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("نوع التقرير:"), gbc);
        gbc.gridx = 1; gbc.gridy = 0;
        panel.add(comboType, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("اسم المنشأة:"), gbc);
        gbc.gridx = 1; gbc.gridy = 1;
        panel.add(comboPartners, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.gridwidth = 2;
        panel.add(btnPrint, gbc);

        return panel;
    }

    private void styleButton(JButton btn, Color color) {
        btn.setFont(new Font("Arial", Font.BOLD, 14));
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ReportsFrame().setVisible(true));
    }
    
    
    
}