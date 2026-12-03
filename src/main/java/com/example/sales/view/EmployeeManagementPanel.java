package com.example.sales.view;

import com.example.sales.controller.EmployeeController;
import com.example.sales.model.entity.Employee;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.List;

public class EmployeeManagementPanel extends JPanel {

    private final EmployeeController employeeController;

    private JTextField txtId;
    private JTextField txtEmployeeCode;
    private JTextField txtFullName;
    private JTextField txtPhone;
    private JTextField txtPosition;
    private JTextField txtSearch;

    private JCheckBox chkActive;

    private JTable tblEmployees;
    private DefaultTableModel employeeTableModel;

    private Long selectedEmployeeId;

    private static final Color COLOR_BG = Color.WHITE;
    private static final Color COLOR_BORDER = new Color(200, 204, 209);
    private static final Color BTN_BLUE_BG = new Color(0, 102, 204);
    private static final Color BTN_RED_BG = new Color(253, 236, 234);
    private static final Color BTN_RED_TEXT = new Color(220, 53, 69);

    /** Khởi tạo panel, thiết lập UI và nạp danh sách nhân viên ban đầu */
    public EmployeeManagementPanel(EmployeeController employeeController) {
        this.employeeController = employeeController;
        initComponents();
        loadEmployeeTable();
    }

    /** Khởi tạo cấu cục Layout và các thành phần chính của giao diện */
    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(12, 12, 12, 12));
        setBackground(COLOR_BG);

        JLabel lblHeader = new JLabel("QUẢN LÝ NHÂN VIÊN");
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 18));
        add(lblHeader, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBackground(COLOR_BG);
        add(centerPanel, BorderLayout.CENTER);

        centerPanel.add(buildFormPanel(), BorderLayout.NORTH);
        centerPanel.add(buildTablePanel(), BorderLayout.CENTER);
    }

    /** Xây dựng Panel chứa các ô nhập liệu và các nút bấm chức năng */
    private JPanel buildFormPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(COLOR_BG);

        JPanel form = new JPanel(new GridLayout(3, 4, 8, 8));
        form.setBackground(COLOR_BG);

        txtId = createModernField(false);
        txtId.setBackground(new Color(233,236,239));

        txtEmployeeCode = createModernField(true);
        txtFullName = createModernField(true);
        txtPhone = createModernField(true);
        txtPosition = createModernField(true);
        txtSearch = createModernField(true);

        chkActive = new JCheckBox("Active");
        chkActive.setSelected(true);
        chkActive.setBackground(COLOR_BG);
        chkActive.setFocusPainted(false);

        form.add(new JLabel("ID"));
        form.add(txtId);
        form.add(new JLabel("Mã NV"));
        form.add(txtEmployeeCode);

        form.add(new JLabel("Họ tên"));
        form.add(txtFullName);
        form.add(new JLabel("Điện thoại"));
        form.add(txtPhone);

        form.add(new JLabel("Chức vụ"));
        form.add(txtPosition);
        form.add(new JLabel("Trạng thái"));
        form.add(chkActive);

        panel.add(form, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonPanel.setBackground(COLOR_BG);

        JButton btnAdd = createModernButton("Thêm", BTN_BLUE_BG, Color.WHITE);
        JButton btnUpdate = createModernButton("Cập nhật", new Color(240,240,240), Color.BLACK);
        JButton btnDelete = createModernButton("Xóa", BTN_RED_BG, BTN_RED_TEXT);
        JButton btnSearch = createModernButton("Tìm", BTN_BLUE_BG, Color.WHITE);
        JButton btnRefresh = createModernButton("Làm mới", new Color(240,240,240), Color.BLACK);

        btnAdd.addActionListener(e -> createEmployee());
        btnUpdate.addActionListener(e -> updateEmployee());
        btnDelete.addActionListener(e -> deleteEmployee());
        btnSearch.addActionListener(e -> searchEmployees());
        btnRefresh.addActionListener(e -> {
            clearForm();
            loadEmployeeTable();
        });

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnSearch);
        buttonPanel.add(txtSearch);
        buttonPanel.add(btnRefresh);

        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    /** Xây dựng bảng hiển thị nhân viên với định dạng màu sắc xen kẽ */
    private JScrollPane buildTablePanel() {
        String[] columns = {"ID", "Mã NV", "Họ tên", "Điện thoại", "Chức vụ", "Active"};

        employeeTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }

        };

        tblEmployees = new JTable(employeeTableModel);
        tblEmployees.setRowHeight(40);
        tblEmployees.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tblEmployees.setShowGrid(false);
        tblEmployees.setIntercellSpacing(new Dimension(0, 0));

        // 1. Tùy chỉnh Header đồng bộ với các bảng trước
        JTableHeader header = tblEmployees.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13)); // Tiêu đề in đậm
        header.setBackground(new Color(245, 247, 250));
        header.setForeground(new Color(80, 80, 80));
        header.setReorderingAllowed(false);
        // Đường viền ngang sắc nét cho Header
        header.setBorder(BorderFactory.createMatteBorder(1, 0, 1, 0, new Color(220, 225, 230)));

        // 2. Thiết lập Renderer cho Zebra Striping và Padding
        tblEmployees.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int col) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);

                if (isSelected) {
                    c.setBackground(new Color(0, 120, 215));
                    c.setForeground(Color.WHITE);
                } else {
                    // Đổ màu xen kẽ: Trắng và Xám nhạt
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(245, 247, 250));
                    c.setForeground(new Color(33, 37, 41)); // Chữ màu xám đậm hiện đại
                }

                // Đồng bộ Padding 15px như các bảng trước
                setBorder(new EmptyBorder(0, 15, 0, 15));
                return c;
            }
        });

        // 3. Lắng nghe sự kiện chọn dòng
        tblEmployees.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblEmployees.getSelectedRow() != -1) {
                fillFormFromSelectedRow();
            }
        });

        // 4. Tùy chỉnh ScrollPane
        JScrollPane sp = new JScrollPane(tblEmployees);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(Color.WHITE); // Tránh khoảng trắng thừa bị xám

        return sp;
    }

    /** Tạo TextField hiện đại có bo góc và hiệu ứng thay đổi viền khi Focus */
    private JTextField createModernField(boolean editable){
        JTextField f = new JTextField();
        f.setPreferredSize(new Dimension(200,36));
        f.setFont(new Font("Segoe UI",Font.PLAIN,14));
        f.setEditable(editable);

        f.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(COLOR_BORDER,1,true),
                new EmptyBorder(8,10,8,10)
        ));

        f.addFocusListener(new java.awt.event.FocusAdapter(){
            public void focusGained(java.awt.event.FocusEvent e){
                f.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(new Color(0,120,215),2,true),
                        new EmptyBorder(7,9,7,9)
                ));
            }
            public void focusLost(java.awt.event.FocusEvent e){
                f.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(COLOR_BORDER,1,true),
                        new EmptyBorder(8,10,8,10)
                ));
            }
        });

        return f;
    }

    /** Tạo JButton tùy chỉnh đồ họa (vẽ bo góc, hiệu ứng Hover/Pressed) */
    private JButton createModernButton(String text, Color bg, Color fg){
        JButton btn = new JButton(text){
            protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);

                if(getModel().isPressed()) g2.setColor(bg.darker());
                else if(getModel().isRollover()) g2.setColor(bg.brighter());
                else g2.setColor(bg);

                g2.fillRoundRect(0,0,getWidth(),getHeight(),12,12);
                super.paintComponent(g);
            }
        };

        btn.setFont(new Font("Segoe UI",Font.BOLD,13));
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setBorder(new EmptyBorder(8,16,8,16));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return btn;
    }

    /** Gọi Controller lấy toàn bộ danh sách nhân viên */
    private void loadEmployeeTable() {
        renderEmployeeTable(employeeController.getAllEmployees());
    }

    /** Đổ dữ liệu từ danh sách vào Model của JTable */
    private void renderEmployeeTable(List<Employee> list) {
        employeeTableModel.setRowCount(0);
        for (Employee e : list) {
            employeeTableModel.addRow(new Object[]{
                    e.getId(),
                    e.getEmployeeCode(),
                    e.getFullName(),
                    e.getPhone(),
                    e.getPosition(),
                    e.getActive()
            });
        }
    }

    /** Thu thập dữ liệu từ Form và yêu cầu Controller thêm nhân viên mới */
    private void createEmployee() {
        try {
            Employee e = employeeController.createEmployee(
                    txtEmployeeCode.getText(),
                    txtFullName.getText(),
                    txtPhone.getText(),
                    txtPosition.getText(),
                    chkActive.isSelected()
            );
            JOptionPane.showMessageDialog(this, "Thêm thành công: " + e.getFullName());
            clearForm();
            loadEmployeeTable();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    /** Cập nhật thông tin nhân viên đang được chọn trong bảng */
    private void updateEmployee() {
        if(selectedEmployeeId==null) return;
        employeeController.updateEmployee(
                selectedEmployeeId,
                txtEmployeeCode.getText(),
                txtFullName.getText(),
                txtPhone.getText(),
                txtPosition.getText(),
                chkActive.isSelected()
        );
        loadEmployeeTable();
    }

    /** Xóa nhân viên đang được chọn khỏi cơ sở dữ liệu */
    private void deleteEmployee() {
        if(selectedEmployeeId==null) return;
        employeeController.deleteEmployee(selectedEmployeeId);
        loadEmployeeTable();
    }

    /** Tìm kiếm nhân viên theo từ khóa và nạp lại kết quả vào bảng */
    private void searchEmployees() {
        renderEmployeeTable(employeeController.searchEmployees(txtSearch.getText()));
    }

    /** Lấy dữ liệu từ dòng được chọn trong JTable để hiển thị lên các ô nhập liệu */
    private void fillFormFromSelectedRow() {
        int row = tblEmployees.getSelectedRow();
        if (row == -1) return;

        selectedEmployeeId = Long.valueOf(tblEmployees.getValueAt(row, 0).toString());

        txtId.setText(tblEmployees.getValueAt(row, 0).toString());
        txtEmployeeCode.setText(tblEmployees.getValueAt(row, 1).toString());
        txtFullName.setText(tblEmployees.getValueAt(row, 2).toString());
        txtPhone.setText(tblEmployees.getValueAt(row, 3) != null ? tblEmployees.getValueAt(row, 3).toString() : "");
        txtPosition.setText(tblEmployees.getValueAt(row, 4) != null ? tblEmployees.getValueAt(row, 4).toString() : "");
        chkActive.setSelected(Boolean.parseBoolean(tblEmployees.getValueAt(row, 5).toString()));
    }

    /** Làm mới toàn bộ các ô nhập liệu và xóa trạng thái chọn trên bảng */
    private void clearForm() {
        selectedEmployeeId = null;
        txtId.setText("");
        txtEmployeeCode.setText("");
        txtFullName.setText("");
        txtPhone.setText("");
        txtPosition.setText("");
        txtSearch.setText("");
        chkActive.setSelected(true);
        tblEmployees.clearSelection();
    }
}