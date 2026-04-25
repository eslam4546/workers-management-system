package gui;

import dao.DailyLogDAO;
import model.DailyLog;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Date;
import java.time.LocalDate;
import java.util.List;

public class EditDailyLogFrame extends JFrame {

    private JTextField txtDate;
    private JTable table;
    private DefaultTableModel model;
    private JButton btnSearch, btnSave, btnDelete;

    public EditDailyLogFrame() {
        super("تعديل وتصحيح اليوميات");
        setSize(900, 550); // كبرنا الشاشة شوية عشان الأعمدة الجديدة
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // --- 1. شريط البحث العلوي ---
        JPanel topPanel = new JPanel(new FlowLayout());
        topPanel.add(new JLabel("اكتب التاريخ (YYYY-MM-DD):"));
        txtDate = new JTextField(LocalDate.now().toString(), 10);
        topPanel.add(txtDate);
        
        btnSearch = new JButton("بحث عن اليوميات");
        btnSearch.setBackground(new Color(52, 152, 219));
        btnSearch.setForeground(Color.WHITE);
        topPanel.add(btnSearch);
        
        add(topPanel, BorderLayout.NORTH);

        // --- 2. جدول العرض والتعديل ---
        // الأعمدة بالترتيب: 
        // 0:LogID (مخفي) | 1:اسم العامل | 2:المصنع | 3:المورد | 4:العدد (تعديل) | 5:السعر (تعديل)
        String[] cols = {"LogID", "اسم العامل", "المصنع", "المورد", "عدد الورديات (تعديل)", "سعر الوردية (تعديل)"};
        
        model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                // التعديل مسموح فقط في آخر عمودين (العدد والسعر)
                // المصنع والمورد للعرض فقط هنا
                return column == 4 || column == 5;
            }
        };

        table = new JTable(model);
        table.setRowHeight(25);
        
        // إخفاء عمود الـ ID (العمود رقم 0)
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);
        table.getColumnModel().getColumn(0).setWidth(0);
        
        // تنسيق عرض الأعمدة
        table.getColumnModel().getColumn(1).setPreferredWidth(200); // اسم العامل
        table.getColumnModel().getColumn(2).setPreferredWidth(150); // المصنع
        table.getColumnModel().getColumn(3).setPreferredWidth(150); // المورد
        
        add(new JScrollPane(table), BorderLayout.CENTER);

        // --- 3. أزرار التحكم السفلية ---
        JPanel bottomPanel = new JPanel(new FlowLayout());
        
        btnSave = new JButton("حفظ التعديلات");
        btnSave.setBackground(new Color(46, 204, 113));
        btnSave.setForeground(Color.WHITE);
        
        btnDelete = new JButton("حذف السجل المحدد");
        btnDelete.setBackground(new Color(231, 76, 60));
        btnDelete.setForeground(Color.WHITE);
        
        bottomPanel.add(btnSave);
        bottomPanel.add(btnDelete);
        add(bottomPanel, BorderLayout.SOUTH);

        // --- الأحداث (Events) ---
        btnSearch.addActionListener(e -> loadLogs());
        btnSave.addActionListener(e -> saveChanges());
        btnDelete.addActionListener(e -> deleteSelectedLog());
    }

    private void loadLogs() {
        try {
            Date date = Date.valueOf(txtDate.getText());
            model.setRowCount(0); // مسح الجدول القديم
            DailyLogDAO dao = new DailyLogDAO();
            List<DailyLog> logs = dao.getLogsByDate(date);
            
            for (DailyLog log : logs) {
                model.addRow(new Object[]{
                    log.getLogId(),          // 0
                    log.getWorkerName(),     // 1
                    log.getFactoryName(),    // 2 (الجديد)
                    log.getSupplierName(),   // 3 (الجديد)
                    log.getShiftsCount(),    // 4
                    log.getShiftPrice()      // 5
                });
            }
            if (logs.isEmpty()) {
                JOptionPane.showMessageDialog(this, "لا توجد يوميات مسجلة في هذا التاريخ");
            }
        } catch (Exception ex) {
            ex.printStackTrace(); // عشان نعرف لو في خطأ
            JOptionPane.showMessageDialog(this, "تأكد من صحة التاريخ (YYYY-MM-DD)");
        }
    }

    private void saveChanges() {
        if (table.isEditing()) table.getCellEditor().stopCellEditing();
        
        DailyLogDAO dao = new DailyLogDAO();
        int successCount = 0;
        
        for (int i = 0; i < model.getRowCount(); i++) {
            // انتبه للترتيب الجديد للأعمدة
            int id = (int) model.getValueAt(i, 0); 
            // العمود 4 هو العدد
            double count = Double.parseDouble(model.getValueAt(i, 4).toString());
            // العمود 5 هو السعر
            double price = Double.parseDouble(model.getValueAt(i, 5).toString());
            
            if (dao.updateLog(id, count, price)) {
                successCount++;
            }
        }
        JOptionPane.showMessageDialog(this, "تم تحديث " + successCount + " سجل بنجاح.");
        loadLogs(); // إعادة تحميل للتأكيد
    }

    private void deleteSelectedLog() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "اختر صفاً للحذف أولاً");
            return;
        }
        
        if (JOptionPane.showConfirmDialog(this, "هل أنت متأكد من حذف هذه اليومية نهائياً؟\nسيتم خصم رصيدها من العامل.", "تأكيد الحذف", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            int id = (int) model.getValueAt(row, 0);
            if (new DailyLogDAO().deleteLog(id)) {
                JOptionPane.showMessageDialog(this, "تم الحذف بنجاح");
                loadLogs();
            } else {
                JOptionPane.showMessageDialog(this, "فشل الحذف");
            }
        }
    }
}