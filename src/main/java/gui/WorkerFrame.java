package gui;

import dao.WorkerDAO;     // تأكد إن ده مسار الـ DAO بتاعك
import model.Worker;      // تأكد إن ده مسار الموديل بتاعك
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

// بنخلي الكلاس يورث من JFrame عشان يبقى هو نفسه الشاشة
public class WorkerFrame extends JFrame {

    // تعريف الأدوات (نقدر نعدلهم براحتنا هنا)
    private JTextField txtName, txtNationalId, txtPhone;
    private JComboBox<String> comboStatus;
    private JButton btnSave;

    // الكونستركتور: أول ما الشاشة تشتغل، الكود ده بيتنفذ
    public WorkerFrame() {
        // 1. إعدادات الشاشة الأساسية
        super("نظام إدارة العمال - إضافة عامل"); // عنوان الشاشة
        setSize(450, 400); // مقاس الشاشة
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // تقفل البرنامج لما تدوس X
        setLocationRelativeTo(null); // تفتح في نص الشاشة بالظبط
        setLayout(new BorderLayout(10, 10)); // تقسيم الشاشة (شمال وجنوب ووسط)

        // 2. عملنا لوحة (Panel) عشان نرص فيها الخانات بشكل منظم
        // (GridLayout) يعني شبكة مكونة من 5 صفوف وعمودين
        JPanel formPanel = new JPanel(new GridLayout(5, 2, 10, 20));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20)); // هوامش من الجوانب

        // --- إضافة الخانات للوحة ---
        // الصف الأول
        formPanel.add(new JLabel("اسم العامل (رباعي):"));
        txtName = new JTextField();
        formPanel.add(txtName);

        // الصف الثاني
        formPanel.add(new JLabel("الرقم القومي (14 رقم):"));
        txtNationalId = new JTextField();
        formPanel.add(txtNationalId);

        // الصف الثالث
        formPanel.add(new JLabel("رقم الهاتف:"));
        txtPhone = new JTextField();
        formPanel.add(txtPhone);

        // الصف الرابع
        formPanel.add(new JLabel("الحالة:"));
        String[] statusOptions = {"Active", "Banned"};
        comboStatus = new JComboBox<>(statusOptions);
        formPanel.add(comboStatus);
        
        // الصف الخامس (فاضي أو ممكن نحط فيه زرار تاني)
        formPanel.add(new JLabel("")); 
        formPanel.add(new JLabel("")); 

        // 3. زرار الحفظ (بنجهزه ونلونه)
        btnSave = new JButton("حفظ البيانات");
        btnSave.setFont(new Font("Arial", Font.BOLD, 14));
        btnSave.setBackground(new Color(0, 153, 51)); // أخضر
        btnSave.setForeground(Color.WHITE);
        
        // --- الأكشن: ماذا يحدث عند الضغط؟ ---
        btnSave.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // بننادي على دالة الحفظ اللي كتبناها تحت
                saveWorkerData();
            }
        });

        // 4. تجميع القطع في الشاشة الرئيسية
        add(new JLabel("شاشة تسجيل العمال", SwingConstants.CENTER), BorderLayout.NORTH);
        add(formPanel, BorderLayout.CENTER); // اللوحة في النص
        add(btnSave, BorderLayout.SOUTH);   // الزرار تحت
    }

    // --- دالة المنطق: بتاخد البيانات وتبعتها للداتا بيز ---
    private void saveWorkerData() {
        // أ) استلام البيانات
        String name = txtName.getText();
        String nid = txtNationalId.getText();
        String phone = txtPhone.getText();
        String status = (String) comboStatus.getSelectedItem();

        // ب) التحقق (Validation)
        if (name.trim().isEmpty() || nid.trim().isEmpty() || phone.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "من فضلك املأ كل البيانات!", "تنبيه", JOptionPane.WARNING_MESSAGE);
            return; // وقف هنا متكملش
        }

        // ج) تعبئة الموديل (الشنطة)
        Worker worker = new Worker();
        worker.setFullName(name);
        worker.setNationalId(nid);
        worker.setPhone(phone);
        worker.setStatus(status);

        // د) الاتصال بالورشة (DAO)
        WorkerDAO dao = new WorkerDAO();
        boolean success = dao.addWorker(worker);

        // هـ) النتيجة
        if (success) {
            JOptionPane.showMessageDialog(this, "✅ تم الحفظ بنجاح!");
            clearFields(); // فضي الخانات
        } else {
            JOptionPane.showMessageDialog(this, "❌ فشل الحفظ! (راجع الرقم القومي أو الاتصال)", "خطأ", JOptionPane.ERROR_MESSAGE);
        }
    }

    // دالة لتفريغ الخانات بعد الحفظ
    private void clearFields() {
        txtName.setText("");
        txtNationalId.setText("");
        txtPhone.setText("");
        comboStatus.setSelectedIndex(0);
    }

    // التشغيل
    public static void main(String[] args) {
        // تشغيل الشاشة
        SwingUtilities.invokeLater(() -> {
            new WorkerFrame().setVisible(true);
        });
    }
}