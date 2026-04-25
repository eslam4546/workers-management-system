package gui;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class BackupFrame extends JFrame {

    private JTextField txtUser;
    private JPasswordField txtPass;
    private JButton btnBackup;
    private JButton btnRestore; // 1. زر الاستعادة الجديد

    public BackupFrame() {
        super("النسخ الاحتياطي والاستعادة - Oracle 10g");
        setSize(550, 400); // كبرنا الشاشة شوية
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // --- 1. العنوان ---
        JLabel lblTitle = new JLabel("إدارة النسخ الاحتياطي واستعادة البيانات", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
        lblTitle.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        lblTitle.setOpaque(true);
        lblTitle.setBackground(new Color(44, 62, 80));
        lblTitle.setForeground(Color.WHITE);
        add(lblTitle, BorderLayout.NORTH);

        // --- 2. فورم البيانات ---
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(new Color(236, 240, 241));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // صف الاسم
        gbc.gridx = 0; gbc.gridy = 0;
        JLabel lblUser = new JLabel("اسم مستخدم الداتا بيز:");
        lblUser.setFont(new Font("Arial", Font.BOLD, 14));
        lblUser.setForeground(Color.BLACK);
        formPanel.add(lblUser, gbc);

        gbc.gridx = 1; gbc.gridy = 0;
        txtUser = new JTextField("system", 15);
        styleTextField(txtUser);
        formPanel.add(txtUser, gbc);

        // صف الباسورد
        gbc.gridx = 0; gbc.gridy = 1;
        JLabel lblPass = new JLabel("كلمة المرور:");
        lblPass.setFont(new Font("Arial", Font.BOLD, 14));
        lblPass.setForeground(Color.BLACK);
        formPanel.add(lblPass, gbc);

        gbc.gridx = 1; gbc.gridy = 1;
        txtPass = new JPasswordField("root", 15); // اكتب هنا الباسورد بتاعك
        styleTextField(txtPass);
        formPanel.add(txtPass, gbc);

        add(formPanel, BorderLayout.CENTER);

        // --- 3. لوحة الأزرار (Backup & Restore) ---
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        
        // زر النسخ (الأخضر)
        btnBackup = new JButton("💾 حفظ نسخة احتياطية");
        btnBackup.setBackground(new Color(39, 174, 96));
        btnBackup.setForeground(Color.WHITE);
        btnBackup.setFont(new Font("Arial", Font.BOLD, 14));
        btnBackup.setPreferredSize(new Dimension(200, 50));
        
        // زر الاستعادة (الأحمر) - الجديد
        btnRestore = new JButton("🔄 استعادة نسخة قديمة");
        btnRestore.setBackground(new Color(192, 57, 43)); // أحمر غامق للتحذير
        btnRestore.setForeground(Color.WHITE);
        btnRestore.setFont(new Font("Arial", Font.BOLD, 14));
        btnRestore.setPreferredSize(new Dimension(200, 50));

        btnPanel.add(btnBackup);
        btnPanel.add(btnRestore);
        
        add(btnPanel, BorderLayout.SOUTH);

        // --- الأحداث ---
        btnBackup.addActionListener(e -> performBackup());
        btnRestore.addActionListener(e -> performRestore()); // ربط الزر الجديد
    }

    // دالة التنسيق
    private void styleTextField(JTextField txt) {
        txt.setFont(new Font("Arial", Font.PLAIN, 14));
        txt.setForeground(Color.BLACK);
        txt.setBackground(Color.WHITE);
        txt.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        txt.setCaretColor(Color.BLACK);
    }

    // --- دالة النسخ الاحتياطي (EXP) ---
    private void performBackup() {
        String user = txtUser.getText();
        String pass = new String(txtPass.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "أدخل بيانات الداتا بيز أولاً!");
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("احفظ ملف النسخة الاحتياطية");

        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmm", Locale.ENGLISH);
        String defaultName = "Backup_" + sdf.format(new Date()) + ".dmp";
        
        fileChooser.setSelectedFile(new File(defaultName));

        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            String savePath = fileToSave.getAbsolutePath();
            
            if (!savePath.toLowerCase().endsWith(".dmp")) savePath += ".dmp";

            try {
                // أمر النسخ
                String expCommand = "exp userid=" + user + "/" + pass + " file=\"" + savePath + "\" owner=" + user;
                String runCommand = "cmd /c start cmd.exe /k \"" + expCommand + "\"";

                Runtime.getRuntime().exec(runCommand);
                
                JOptionPane.showMessageDialog(this, "✅ تم بدء عملية النسخ في نافذة خارجية.");
                this.dispose(); 

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "خطأ: " + ex.getMessage());
            }
        }
    }

    // --- دالة الاستعادة (IMP) - الجديدة ---
    private void performRestore() {
        String user = txtUser.getText();
        String pass = new String(txtPass.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "أدخل بيانات الداتا بيز أولاً!");
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("اختر ملف النسخة (.dmp) للاستعادة");
        
        // فلتر لملفات dmp فقط
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Oracle Dump File (.dmp)", "dmp"));

        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            String filePath = fileChooser.getSelectedFile().getAbsolutePath();

            // تحذير مهم قبل الاستعادة
            int confirm = JOptionPane.showConfirmDialog(this, 
                "⚠️ تحذير خطير!\nاستعادة البيانات قد تؤدي لمسح البيانات الحالية أو تكرارها.\nهل أنت متأكد أنك تريد استرجاع هذا الملف؟", 
                "تأكيد الاستعادة", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    // أمر الاستعادة
                    // full=y: يرجع كل حاجة
                    // ignore=y: لو الجدول موجود ميمسحوش، يكمل عليه (عشان يتجنب الايرور)
                    String impCommand = "imp userid=" + user + "/" + pass + " file=\"" + filePath + "\" full=y ignore=y";
                    String runCommand = "cmd /c start cmd.exe /k \"" + impCommand + "\"";

                    Runtime.getRuntime().exec(runCommand);
                    
                    JOptionPane.showMessageDialog(this, "✅ بدأت عملية الاستعادة في نافذة خارجية.\nيرجى الانتظار حتى تغلق النافذة السوداء، ثم أعد تشغيل البرنامج.");
                    this.dispose();

                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "خطأ: " + ex.getMessage());
                }
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BackupFrame().setVisible(true));
    }
}