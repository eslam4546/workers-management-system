package gui;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    public MainFrame() {
        super("نظام إدارة العمال والمقاولات V2.0"); // غيرنا الإصدار لـ 2.0 ;)
        setSize(700, 550); // كبرنا الشاشة شوية عشان الزرار الجديد
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // 1. عنوان في الأعلى
        JLabel lblTitle = new JLabel("الرئيسية - نظام الإدارة المتكامل", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 26));
        lblTitle.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        lblTitle.setOpaque(true);
        lblTitle.setBackground(new Color(52, 73, 94)); // كحلي غامق
        lblTitle.setForeground(Color.WHITE);
        add(lblTitle, BorderLayout.NORTH);

        // 2. لوحة الأزرار (في المنتصف)
        // التغيير هنا: (0, 2) معناها "أي عدد صفوف"، وعمودين
        JPanel buttonPanel = new JPanel(new GridLayout(0, 2, 20, 20)); 
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        // زر 1: إدارة العمال
        JButton btnWorkers = createButton("إدارة وتعديل العمال", new Color(41, 128, 185));
        // التعديل: ربطناه بشاشة الإدارة الجديدة اللي فيها بحث
        btnWorkers.addActionListener(e -> new ManageWorkersFrame().setVisible(true));
        buttonPanel.add(btnWorkers);

        // زر 2: إدارة الشركاء
        JButton btnPartners = createButton("المصانع والموردين", new Color(142, 68, 173));
        btnPartners.addActionListener(e -> new PartnerFrame().setVisible(true));
        buttonPanel.add(btnPartners);

        // زر 3: تسجيل اليومية
        JButton btnDaily = createButton("تسجيل يومية جديدة", new Color(39, 174, 96));
        btnDaily.addActionListener(e -> new DailyLogFrame().setVisible(true));
        buttonPanel.add(btnDaily);

        // زر 4: التقارير
        JButton btnReports = createButton("مركز التقارير والطباعة", new Color(211, 84, 0));
        btnReports.addActionListener(e -> new ReportsFrame().setVisible(true));
        buttonPanel.add(btnReports);

        // زر 5: (الجديد) الخزنة والمدفوعات
        JButton btnPayment = createButton("الخزنة / المدفوعات", new Color(243, 156, 18)); // لون ذهبي
        btnPayment.addActionListener(e -> new PaymentFrame().setVisible(true));
        buttonPanel.add(btnPayment);
        

        // زر 6: النسخ الاحتياطي (جديد)
        JButton btnBackup = createButton("نسخ احتياطي للبيانات", new Color(127, 140, 141)); // لون رمادي وقور
        btnBackup.addActionListener(e -> new BackupFrame().setVisible(true));
        buttonPanel.add(btnBackup);

        // زر 7: تسجيل خروج (الزرار الأخير)
        // ... (باقي الكود زي ما هو)

        // زر 6: (مستقبلي) زر خروج أو إعدادات (عشان الشكل يبقى متناسق)
      //  JButton btnExit = createButton("تسجيل خروج", new Color(192, 57, 43));
//        btnExit.addActionListener(e -> {
//            this.dispose(); // يقفل الرئيسية
//            new LoginFrame().setVisible(true); // يرجع لصفحة الدخول
//        });
//       // buttonPanel.add(btnExit);

        add(buttonPanel, BorderLayout.CENTER);

        // 3. تذييل بسيط في الأسفل
        JLabel lblFooter = new JLabel("تم التطوير بواسطة: المهندس إسلام هاني", SwingConstants.CENTER);
        lblFooter.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        add(lblFooter, BorderLayout.SOUTH);
    }

    // دالة مساعدة لتصميم الأزرار
    private JButton createButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Arial", Font.BOLD, 18));
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        return btn;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}