package gui;

import dao.DailyLogDAO;
import dao.WorkerDAO;
import model.Worker;
import project_workers.DBConnection; // تأكد من مسار الاتصال
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.List;

public class DailyLogFrame extends JFrame {

    private JTable table;
    private DefaultTableModel model;
    
    // الخانات
    private JTextField txtShifts; 
    private JTextField txtPrice;
    
    // القوائم الجديدة (Dropdowns)
    private JComboBox<ComboItem> cmbFactory;
    private JComboBox<ComboItem> cmbSupplier;
    
    private JButton btnSave, btnSelectAll, btnOpenEdit;

    public DailyLogFrame() {
        super("تسجيل الحضور اليومي (تحديد المصنع والمورد)");
        setSize(1000, 650); // كبرنا الشاشة
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // --- 1. تصميم الجزء العلوي (البيانات الأساسية) ---
        JPanel topPanel = new JPanel(new GridLayout(2, 1, 5, 5)); // صفين عشان تكفي
        topPanel.setBorder(BorderFactory.createTitledBorder("بيانات الوردية والموقع"));

        // الصف الأول: العدد والسعر
        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5));
        row1.add(new JLabel("عدد الورديات:"));
        txtShifts = new JTextField("1", 4);
        txtShifts.setFont(new Font("Arial", Font.BOLD, 14));
        txtShifts.setHorizontalAlignment(JTextField.CENTER);
        row1.add(txtShifts);

        row1.add(new JLabel("سعر الوردية:"));
        txtPrice = new JTextField("150", 6);
        txtPrice.setFont(new Font("Arial", Font.BOLD, 14));
        txtPrice.setHorizontalAlignment(JTextField.CENTER);
        row1.add(txtPrice);
        
        btnSelectAll = new JButton("تحديد الكل");
        btnSelectAll.setBackground(Color.LIGHT_GRAY);
        row1.add(btnSelectAll);

        // الصف الثاني: المصنع والمورد (الجديد)
        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5));
        
        row2.add(new JLabel("🏭 المصنع/الموقع:"));
        cmbFactory = new JComboBox<>();
        loadPartners(cmbFactory, "Factory"); // تحميل المصانع
        row2.add(cmbFactory);

        row2.add(new JLabel("🚚 المورد/المقاول:"));
        cmbSupplier = new JComboBox<>();
        loadPartners(cmbSupplier, "Supplier"); // تحميل الموردين
        row2.add(cmbSupplier);

        topPanel.add(row1);
        topPanel.add(row2);
        add(topPanel, BorderLayout.NORTH);

        // --- 2. الجدول ---
        String[] columns = {"تحديد", "ID", "اسم العامل", "الهاتف"};
        model = new DefaultTableModel(columns, 0) {
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0) return Boolean.class;
                return super.getColumnClass(columnIndex);
            }
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 0;
            }
        };

        table = new JTable(model);
        table.setRowHeight(30);
        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(2).setPreferredWidth(300);
        
        loadWorkers();
        add(new JScrollPane(table), BorderLayout.CENTER);

        // --- 3. الجزء السفلي (الأزرار) ---
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        
        btnSave = new JButton("💾 حفظ الحضور");
        btnSave.setFont(new Font("Arial", Font.BOLD, 14));
        btnSave.setBackground(new Color(46, 204, 113));
        btnSave.setForeground(Color.WHITE);
        btnSave.setPreferredSize(new Dimension(200, 45));
        bottomPanel.add(btnSave);

        btnOpenEdit = new JButton("🛠️ تعديل يوميات سابقة");
        btnOpenEdit.setFont(new Font("Arial", Font.BOLD, 14));
        btnOpenEdit.setBackground(new Color(230, 126, 34)); 
        btnOpenEdit.setForeground(Color.WHITE);
        btnOpenEdit.setPreferredSize(new Dimension(200, 45));
        bottomPanel.add(btnOpenEdit);

        add(bottomPanel, BorderLayout.SOUTH);

        // --- الأحداث ---
        btnSelectAll.addActionListener(e -> {
            for (int i = 0; i < model.getRowCount(); i++) model.setValueAt(true, i, 0);
        });

        btnSave.addActionListener(e -> saveAttendance());
        
        btnOpenEdit.addActionListener(e -> new EditDailyLogFrame().setVisible(true));
    }

    // دالة لتحميل العمال
    private void loadWorkers() {
        WorkerDAO dao = new WorkerDAO();
        List<Worker> list = dao.getAllActiveWorkers();
        for (Worker w : list) {
            model.addRow(new Object[]{false, w.getWorkerId(), w.getFullName(), w.getPhone()});
        }
    }

    // دالة لتحميل المصانع والموردين في القوائم
    private void loadPartners(JComboBox<ComboItem> box, String type) {
        box.addItem(new ComboItem(0, "--- اختر ---")); // الخيار الافتراضي
        String sql = "SELECT partner_id, partner_name FROM partners WHERE type = '" + type + "'";
        try (Connection con = DBConnection.getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while(rs.next()){
                box.addItem(new ComboItem(rs.getInt("partner_id"), rs.getString("partner_name")));
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void saveAttendance() {
        if (table.isEditing()) table.getCellEditor().stopCellEditing();

        try {
            double shifts = Double.parseDouble(txtShifts.getText());
            double price = Double.parseDouble(txtPrice.getText()); 
            
            // الحصول على ID المصنع والمورد المختارين
            int factoryId = ((ComboItem) cmbFactory.getSelectedItem()).getId();
            int supplierId = ((ComboItem) cmbSupplier.getSelectedItem()).getId();

            DailyLogDAO logDao = new DailyLogDAO();
            int count = 0;

            for (int i = 0; i < table.getRowCount(); i++) {
                Boolean isChecked = (Boolean) table.getValueAt(i, 0);
                if (isChecked != null && isChecked) {
                    int workerId = (int) table.getValueAt(i, 1);
                    // استدعاء الدالة الجديدة بـ 5 متغيرات
                    if (logDao.addDailyLog(workerId, shifts, price, factoryId, supplierId)) {
                        count++;
                    }
                }
            }

            if (count > 0) {
                JOptionPane.showMessageDialog(this, "✅ تم الحفظ لـ " + count + " عامل.\nالمصنع: " + cmbFactory.getSelectedItem() + "\nالمورد: " + cmbSupplier.getSelectedItem());
                for (int i = 0; i < model.getRowCount(); i++) model.setValueAt(false, i, 0);
            } else {
                JOptionPane.showMessageDialog(this, "⚠️ اختر عمالاً أولاً!");
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "❌ تأكد من الأرقام!");
            ex.printStackTrace(); 
        }
    }

    // كلاس داخلي عشان نخزن الاسم والـ ID في القائمة
    class ComboItem {
        private int id;
        private String name;

        public ComboItem(int id, String name) {
            this.id = id;
            this.name = name;
        }
        public int getId() { return id; }
        @Override
        public String toString() { return name; } // ده اللي بيظهر في القائمة
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new DailyLogFrame().setVisible(true));
    }
}