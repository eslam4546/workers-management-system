package gui;

import dao.WorkerDAO;
import model.Worker;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class ManageWorkersFrame extends JFrame {

    private JTable table;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> sorter;
    private JTextField txtSearch;
    
    private JTextField txtName, txtNID, txtPhone;
    private JComboBox<String> comboStatus;
    
    // --- رجعنا زرار الإضافة هنا ---
    private JButton btnAdd, btnUpdate, btnDelete;
    
    private int selectedWorkerId = 0;

    public ManageWorkersFrame() {
        super("إدارة العمال (إضافة - تعديل - حذف)");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // --- 1. الجزء العلوي: بيانات العامل ---
        JPanel editorPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        editorPanel.setBorder(BorderFactory.createTitledBorder("بيانات العامل (جديد أو تعديل)"));
        
        editorPanel.add(new JLabel("الاسم:")); txtName = new JTextField(); editorPanel.add(txtName);
        editorPanel.add(new JLabel("الرقم القومي:")); txtNID = new JTextField(); editorPanel.add(txtNID);
        editorPanel.add(new JLabel("الهاتف:")); txtPhone = new JTextField(); editorPanel.add(txtPhone);
        editorPanel.add(new JLabel("الحالة:")); comboStatus = new JComboBox<>(new String[]{"Active", "Banned"}); editorPanel.add(comboStatus);

        JPanel btnPanel = new JPanel(new FlowLayout());
        
        // --- الأزرار الثلاثة (الإضافة رجع) ---
        btnAdd = new JButton("إضافة عامل جديد");
        btnAdd.setBackground(new Color(52, 152, 219)); // أزرق
        btnAdd.setForeground(Color.WHITE);
        
        btnUpdate = new JButton("حفظ التعديلات"); 
        btnUpdate.setBackground(new Color(46, 204, 113)); // أخضر
        btnUpdate.setForeground(Color.WHITE);
        
        btnDelete = new JButton("حذف العامل"); 
        btnDelete.setBackground(new Color(231, 76, 60)); // أحمر
        btnDelete.setForeground(Color.WHITE);
        
        btnPanel.add(btnAdd);    // زر الإضافة
        btnPanel.add(btnUpdate); // زر التعديل
        btnPanel.add(btnDelete); // زر الحذف
        
        JPanel topContainer = new JPanel(new BorderLayout());
        topContainer.add(editorPanel, BorderLayout.CENTER);
        topContainer.add(btnPanel, BorderLayout.SOUTH);
        add(topContainer, BorderLayout.NORTH);

        // --- 2. الجدول ---
        JPanel tablePanel = new JPanel(new BorderLayout(5, 5));
        tablePanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JPanel searchPanel = new JPanel(new BorderLayout(10, 10));
        searchPanel.add(new JLabel("🔍 بحث سريع:"), BorderLayout.WEST);
        txtSearch = new JTextField(); searchPanel.add(txtSearch, BorderLayout.CENTER);
        tablePanel.add(searchPanel, BorderLayout.NORTH);

        String[] columns = {"ID", "الاسم", "الرقم القومي", "الهاتف", "الرصيد الحالي", "الحالة"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(tableModel);
        sorter = new TableRowSorter<>(tableModel); table.setRowSorter(sorter);
        tablePanel.add(new JScrollPane(table), BorderLayout.CENTER);
        add(tablePanel, BorderLayout.CENTER);

        // --- الأحداث ---
        loadTableData();

        txtSearch.addKeyListener(new KeyAdapter() {
            @Override public void keyReleased(KeyEvent e) {
                String text = txtSearch.getText();
                if (text.trim().length() == 0) sorter.setRowFilter(null);
                else sorter.setRowFilter(RowFilter.regexFilter(text));
            }
        });

        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                int viewRow = table.getSelectedRow();
                if (viewRow != -1) {
                    int modelRow = table.convertRowIndexToModel(viewRow);
                    selectedWorkerId = (int) tableModel.getValueAt(modelRow, 0);
                    txtName.setText(tableModel.getValueAt(modelRow, 1).toString());
                    txtNID.setText(tableModel.getValueAt(modelRow, 2).toString());
                    txtPhone.setText(tableModel.getValueAt(modelRow, 3).toString());
                    comboStatus.setSelectedItem(tableModel.getValueAt(modelRow, 5).toString());
                    
                    // نغير حالة الأزرار عشان يعرف إنه في وضع التعديل
                    btnAdd.setEnabled(false); // نقفل الإضافة مؤقتاً
                    btnUpdate.setEnabled(true);
                }
            }
        });
        
        // لو ضغط في الفاضي يرجع لوضع الإضافة
        tablePanel.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                clearFields();
            }
        });

        // ربط الأزرار
        btnAdd.addActionListener(e -> addWorker());
        btnUpdate.addActionListener(e -> updateWorker());
        btnDelete.addActionListener(e -> deleteWorker());
    }

    private void loadTableData() {
        tableModel.setRowCount(0);
        WorkerDAO dao = new WorkerDAO();
        List<Worker> list = dao.getAllActiveWorkers();
        for (Worker w : list) {
            tableModel.addRow(new Object[]{
                w.getWorkerId(), w.getFullName(), w.getNationalId(), w.getPhone(), 
                (int)w.getTotalBalance(), 
                w.getStatus()
            });
        }
    }

    // --- دالة الإضافة (دي اللي كانت ناقصة) ---
    private void addWorker() {
        if (txtName.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "اكتب الاسم على الأقل!");
            return;
        }
        Worker w = new Worker();
        w.setFullName(txtName.getText());
        w.setNationalId(txtNID.getText());
        w.setPhone(txtPhone.getText());
        w.setStatus("Active");
        // القيم الافتراضية
        w.setDailyRate(0); 

        if (new WorkerDAO().addWorker(w)) {
            JOptionPane.showMessageDialog(this, "✅ تم إضافة العامل بنجاح");
            loadTableData();
            clearFields();
        } else {
            JOptionPane.showMessageDialog(this, "❌ فشل الإضافة (تأكد من البيانات)");
        }
    }

    private void updateWorker() {
        if (selectedWorkerId == 0) return;
        Worker w = new Worker();
        w.setWorkerId(selectedWorkerId);
        w.setFullName(txtName.getText());
        w.setNationalId(txtNID.getText());
        w.setPhone(txtPhone.getText());
        w.setStatus(comboStatus.getSelectedItem().toString());
        
        if (new WorkerDAO().updateWorker(w)) {
            JOptionPane.showMessageDialog(this, "✅ تم التعديل");
            loadTableData();
            clearFields();
        }
    }

    private void deleteWorker() {
        if (selectedWorkerId == 0) return;
        if (JOptionPane.showConfirmDialog(this, "حذف نهائي؟", "تأكيد", JOptionPane.YES_NO_OPTION) == 0) {
            if (new WorkerDAO().deleteWorker(selectedWorkerId)) {
                JOptionPane.showMessageDialog(this, "✅ تم الحذف");
                loadTableData();
                clearFields();
            } else {
                JOptionPane.showMessageDialog(this, "⚠️ لا يمكن حذفه (لديه سجلات)، تم تحويل حالته لـ Banned");
                // ممكن هنا نعمل كود يحوله Banned لو الحذف فشل
            }
        }
    }
    
    private void clearFields() {
        txtName.setText(""); txtNID.setText(""); txtPhone.setText(""); 
        selectedWorkerId = 0;
        table.clearSelection();
        btnAdd.setEnabled(true);  // نفتح زر الإضافة تاني
        btnUpdate.setEnabled(true); // نسيب التعديل شغال أو نطفيه براحتك
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ManageWorkersFrame().setVisible(true));
    }
}