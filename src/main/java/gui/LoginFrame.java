package gui;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;

    public LoginFrame() {
        super("تسجيل الدخول - نظام إدارة العمال");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // قفل البرنامج لو قفل الشاشة دي
        setLocationRelativeTo(null); // في نص الشاشة
        setLayout(new BorderLayout());

        // 1. عنوان الشاشة (Header)
        JLabel lblTitle = new JLabel("تسجيل الدخول", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 22));
        lblTitle.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        lblTitle.setOpaque(true);
        lblTitle.setBackground(new Color(52, 73, 94)); // كحلي غامق
        lblTitle.setForeground(Color.WHITE);
        add(lblTitle, BorderLayout.NORTH);

        // 2. نموذج الإدخال (الوسط)
        JPanel formPanel = new JPanel(new GridLayout(2, 2, 10, 20));
        formPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        formPanel.add(new JLabel("اسم المستخدم:"));
        txtUsername = new JTextField(); // فاضي
        formPanel.add(txtUsername);

        formPanel.add(new JLabel("كلمة المرور:"));
        txtPassword = new JPasswordField(); // فاضي 
        formPanel.add(txtPassword);

        add(formPanel, BorderLayout.CENTER);

        // 3. زر الدخول (الأسفل)
        btnLogin = new JButton("دخول للنظام");
        btnLogin.setFont(new Font("Arial", Font.BOLD, 16));
        btnLogin.setBackground(new Color(46, 204, 113)); // أخضر
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFocusPainted(false);
        
        // مسافة حول الزرار عشان ميبقاش لازق في الحواف
        JPanel btnPanel = new JPanel();
        btnPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        btnPanel.add(btnLogin);
        add(btnPanel, BorderLayout.SOUTH);

        // --- برمجة الزر ---
        btnLogin.addActionListener(e -> performLogin());
    }

    private void performLogin() {
        String user = txtUsername.getText();
        String pass = new String(txtPassword.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "من فضلك ادخل البيانات كاملة");
            return;
        }

        // استخدام الـ DAO الجديد (الطريقة الاحترافية)
        dao.UserDAO userDAO = new dao.UserDAO();
        
        if (userDAO.checkLogin(user, pass)) {
            // بيانات صحيحة -> افتح البرنامج
            this.dispose(); // اقفل شاشة الدخول
            new MainFrame().setVisible(true); // افتح الرئيسية
        } else {
            // بيانات خطأ
            JOptionPane.showMessageDialog(this, "اسم المستخدم أو كلمة المرور غير صحيحة!", "فشل الدخول", JOptionPane.ERROR_MESSAGE);
        }
    }
 public static void main(String[] args) {
        // تفعيل ثيم نيمبس (Nimbus) الموجود أصلاً في الجافا
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ex) {
            java.util.logging.Logger.getLogger(LoginFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }

        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}