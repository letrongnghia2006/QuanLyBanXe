package com.example.sales.view;

import com.example.sales.controller.EmployeeController;
import com.example.sales.controller.PurchaseOrderController;
import com.example.sales.controller.SupplierController;
import com.example.sales.controller.WarrantyController;
import com.example.sales.model.entity.PurchaseOrder;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class PurchaseOrderManagementPanel extends JPanel {

    private final PurchaseOrderController purchaseOrderController;
    private final SupplierController supplierController;
    private final EmployeeController employeeController;

    private JTextField txtId;
    private JTextField txtOrderCode;

    private JComboBox<SupplierItem> cboSupplierId;
    //  Chuyển txtEmployeeId thành JComboBox
    private JComboBox<EmployeeItem> cboEmployeeId;

    private JTextField txtOrderDate;
    private JTextField txtTotalAmount;
    private JTextField txtSearch;

    private JTable tblOrders;
    private DefaultTableModel orderTableModel;

    private Long selectedOrderId;

    private static final Color COLOR_BG = Color.WHITE;
    private static final Color COLOR_BORDER = new Color(200, 204, 209);
    private static final Color BTN_BLUE_BG = new Color(0, 102, 204);
    private static final Color BTN_RED_BG = new Color(253, 236, 234);
    private static final Color BTN_RED_TEXT = new Color(220, 53, 69);

    // Class phụ trợ cho Nhà cung cấp
    private static class SupplierItem {
        private Long id;
        private String display;

        public SupplierItem(Long id, String display) {
            this.id = id;
            this.display = display;
        }

        public Long getId() { return id; }

        @Override
        public String toString() { return display; }
    }

    // Class phụ trợ cho Nhân viên
    private static class EmployeeItem {
        private Long id;
        private String display;

        public EmployeeItem(Long id, String display) {
            this.id = id;
            this.display = display;
        }

        public Long getId() { return id; }

        @Override
        public String toString() { return display; }
    }

    /** Khởi tạo panel, thiết lập controller và nạp dữ liệu ban đầu lên bảng */
    public PurchaseOrderManagementPanel(PurchaseOrderController controller,
                                        SupplierController supplierController,
                                        EmployeeController employeeController) {
        this.purchaseOrderController = controller;
        this.supplierController = supplierController; // Lưu vào biến field
        this.employeeController = employeeController; // Lưu vào biến field
        initComponents();
        loadSuppliers();
        loadEmployees();
        loadOrderTable();
    }

    /** Khởi tạo bố cục Layout và các vùng thành phần chính của giao diện */
    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(12, 12, 12, 12));
        setBackground(COLOR_BG);

        JLabel lblHeader = new JLabel("QUẢN LÝ ĐƠN MUA");
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 18));
        add(lblHeader, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBackground(COLOR_BG);
        add(centerPanel, BorderLayout.CENTER);

        centerPanel.add(buildFormPanel(), BorderLayout.NORTH);
        centerPanel.add(buildTablePanel(), BorderLayout.CENTER);
    }

    private void loadSuppliers() {
        cboSupplierId.removeAllItems();
        supplierController.getAllSuppliers().forEach(s ->
                cboSupplierId.addItem(new SupplierItem(s.getId(), s.toString())));
    }

    //  Hàm load dữ liệu nhân viên mẫu
    private void loadEmployees() {
        cboEmployeeId.removeAllItems();
        employeeController.getAllEmployees().forEach(e ->
                cboEmployeeId.addItem(new EmployeeItem(e.getId(), e.toString())));
    }

    /** Xây dựng vùng nhập liệu (Form) và nhóm các nút thao tác */
    private JPanel buildFormPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(COLOR_BG);

        JPanel form = new JPanel(new GridLayout(4, 4, 8, 8));
        form.setBackground(COLOR_BG);

        txtId = createModernField(false);
        txtId.setBackground(new Color(233,236,239));

        txtOrderCode = createModernField(true);
        cboSupplierId = createModernComboBox();

        // Khởi tạo ComboBox cho nhân viên
        cboEmployeeId = createModernComboBox();

        txtOrderDate = createModernField(true);
        txtTotalAmount = createModernField(true);
        txtSearch = createModernField(true);

        form.add(new JLabel("ID"));
        form.add(txtId);
        form.add(new JLabel("Mã đơn hàng"));
        form.add(txtOrderCode);

        form.add(new JLabel("Nhà cung cấp"));
        form.add(cboSupplierId);

        // Đổi nhãn và thêm ComboBox nhân viên vào Form
        form.add(new JLabel("Nhân viên phụ trách"));
        form.add(cboEmployeeId);

        form.add(new JLabel("Ngày đặt (YYYY-MM-DD)"));
        form.add(txtOrderDate);
        form.add(new JLabel("Tổng tiền"));
        form.add(txtTotalAmount);

        form.add(new JLabel("Tìm kiếm"));
        form.add(txtSearch);
        form.add(new JLabel());
        form.add(new JLabel());

        panel.add(form, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonPanel.setBackground(COLOR_BG);

        JButton btnAdd = createModernButton("Thêm", BTN_BLUE_BG, Color.WHITE);
        JButton btnUpdate = createModernButton("Cập nhật", new Color(240,240,240), Color.BLACK);
        JButton btnDelete = createModernButton("Xóa", BTN_RED_BG, BTN_RED_TEXT);
        JButton btnSearch = createModernButton("Tìm", BTN_BLUE_BG, Color.WHITE);
        JButton btnRefresh = createModernButton("Làm mới", new Color(240,240,240), Color.BLACK);

        btnAdd.addActionListener(e -> createOrder());
        btnUpdate.addActionListener(e -> updateOrder());
        btnDelete.addActionListener(e -> deleteOrder());
        btnSearch.addActionListener(e -> searchOrders());
        btnRefresh.addActionListener(e -> {
            clearForm();
            loadOrderTable();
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

    /** Xây dựng bảng dữ liệu đơn hàng và cấu hình hiển thị/sự kiện chọn dòng */
    private JScrollPane buildTablePanel() {
        // Cập nhật lại tiêu đề cột cho chuẩn
        String[] columns = {"ID", "Mã đơn hàng", "Nhà cung cấp", "Nhân viên", "Ngày đặt", "Tổng tiền"};

        orderTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        tblOrders = new JTable(orderTableModel);
        tblOrders.setRowHeight(40);
        tblOrders.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tblOrders.setShowGrid(false);
        tblOrders.setIntercellSpacing(new Dimension(0, 0));

        JTableHeader header = tblOrders.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(new Color(245, 247, 250));
        header.setForeground(new Color(80, 80, 80));
        header.setReorderingAllowed(false);
        header.setBorder(BorderFactory.createMatteBorder(1, 0, 1, 0, new Color(220, 225, 230)));

        tblOrders.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int col) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);

                if (isSelected) {
                    c.setBackground(new Color(0, 120, 215));
                    c.setForeground(Color.WHITE);
                } else {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(245, 247, 250));
                    c.setForeground(new Color(33, 37, 41));
                }
                setBorder(new EmptyBorder(0, 15, 0, 15));
                return c;
            }
        });

        tblOrders.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblOrders.getSelectedRow() != -1) {
                fillFormFromSelectedRow();
            }
        });

        JScrollPane sp = new JScrollPane(tblOrders);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(Color.WHITE);

        return sp;
    }

    /** Tạo TextField modern với thiết kế bo góc */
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

    // Hàm tạo ComboBox dùng chung (Generic) để bớt lặp code
    private <T> JComboBox<T> createModernComboBox() {
        JComboBox<T> cb = new JComboBox<>();
        cb.setPreferredSize(new Dimension(200, 36));
        cb.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cb.setBackground(Color.WHITE);
        cb.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(COLOR_BORDER, 1, true),
                new EmptyBorder(4, 8, 4, 8)
        ));
        return cb;
    }

    /** Vẽ lại Button với đồ họa tùy chỉnh */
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

    private void loadOrderTable() {
        renderOrderTable(purchaseOrderController.getAllOrders());
    }

    private void renderOrderTable(List<PurchaseOrder> orders) {
        orderTableModel.setRowCount(0);
        for (PurchaseOrder o : orders) {
            orderTableModel.addRow(new Object[]{
                    o.getId(),
                    o.getOrderCode(),
                    o.getSupplier(),
                    o.getEmployee(),
                    o.getOrderDate(),
                    o.getTotalAmount()
            });
        }
    }

    /** Thu thập dữ liệu từ Form và gọi Controller để thêm đơn mua hàng mới */
    private void createOrder() {
        try {
            // Lấy ID Nhà cung cấp
            SupplierItem selectedSupplier = (SupplierItem) cboSupplierId.getSelectedItem();
            if (selectedSupplier == null) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn Nhà cung cấp!");
                return;
            }
            Long supplierId = selectedSupplier.getId();

            // Lấy ID Nhân viên an toàn từ ComboBox
            EmployeeItem selectedEmployee = (EmployeeItem) cboEmployeeId.getSelectedItem();
            if (selectedEmployee == null) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn Nhân viên phụ trách!");
                return;
            }
            Long employeeId = selectedEmployee.getId();

            purchaseOrderController.create(
                    txtOrderCode.getText().trim(),
                    supplierId,
                    employeeId, // Dùng biến an toàn
                    LocalDate.parse(txtOrderDate.getText().trim()),
                    Double.parseDouble(txtTotalAmount.getText().trim())
            );
            JOptionPane.showMessageDialog(this, "Thêm thành công!");
            clearForm();
            loadOrderTable();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi nhập liệu: (Lưu ý Ngày đặt phải là năm-tháng-ngày)\n" + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Gửi yêu cầu cập nhật thông tin đơn mua hàng dựa trên ID đang được chọn */
    private void updateOrder() {
        if (selectedOrderId == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn đơn hàng để cập nhật!");
            return;
        }

        try {
            // Lấy ID Nhà cung cấp
            SupplierItem selectedSupplier = (SupplierItem) cboSupplierId.getSelectedItem();
            if (selectedSupplier == null) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn Nhà cung cấp!");
                return;
            }
            Long supplierId = selectedSupplier.getId();

            // Lấy ID Nhân viên
            EmployeeItem selectedEmployee = (EmployeeItem) cboEmployeeId.getSelectedItem();
            if (selectedEmployee == null) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn Nhân viên phụ trách!");
                return;
            }
            Long employeeId = selectedEmployee.getId();

            purchaseOrderController.update(
                    selectedOrderId,
                    txtOrderCode.getText().trim(),
                    supplierId,
                    employeeId,
                    LocalDate.parse(txtOrderDate.getText().trim()),
                    Double.parseDouble(txtTotalAmount.getText().trim())
            );
            JOptionPane.showMessageDialog(this, "Cập nhật thành công!");
            loadOrderTable();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi cập nhật: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Xóa đơn mua hàng đang được chọn khỏi hệ thống qua Controller */
    private void deleteOrder() {
        if (selectedOrderId == null) return;
        purchaseOrderController.delete(selectedOrderId);
        loadOrderTable();
    }

    /** Lọc danh sách đơn hàng theo mã đơn nhập từ ô tìm kiếm */
    private void searchOrders() {
        String keyword = txtSearch.getText().trim().toLowerCase();
        List<PurchaseOrder> orders = purchaseOrderController.getAllOrders().stream()
                .filter(o -> keyword.isEmpty()
                        || (o.getOrderCode() != null && o.getOrderCode().toLowerCase().contains(keyword)))
                .toList();
        renderOrderTable(orders);
    }

    /** Lấy dữ liệu từ dòng đang chọn trong bảng để điền ngược lại Form nhập liệu */
    private void fillFormFromSelectedRow() {
        int row = tblOrders.getSelectedRow();
        if (row == -1) return;

        selectedOrderId = Long.valueOf(tblOrders.getValueAt(row, 0).toString());

        txtId.setText(tblOrders.getValueAt(row, 0).toString());
        txtOrderCode.setText(tblOrders.getValueAt(row, 1).toString());

        // Tự động match Nhà cung cấp
        String supplierStr = tblOrders.getValueAt(row, 2) != null ? tblOrders.getValueAt(row, 2).toString() : "";
        for (int i = 0; i < cboSupplierId.getItemCount(); i++) {
            if (cboSupplierId.getItemAt(i).toString().equals(supplierStr)) {
                cboSupplierId.setSelectedIndex(i);
                break;
            }
        }

        // Tự động match Nhân viên khi click vào dòng trong bảng
        String employeeStr = tblOrders.getValueAt(row, 3) != null ? tblOrders.getValueAt(row, 3).toString() : "";
        for (int i = 0; i < cboEmployeeId.getItemCount(); i++) {
            if (cboEmployeeId.getItemAt(i).toString().equals(employeeStr)) {
                cboEmployeeId.setSelectedIndex(i);
                break;
            }
        }

        txtOrderDate.setText(tblOrders.getValueAt(row, 4).toString());
        txtTotalAmount.setText(tblOrders.getValueAt(row, 5).toString());
    }

    /** Xóa trắng nội dung trên Form và hủy trạng thái chọn dòng trong bảng */
    private void clearForm() {
        selectedOrderId = null;
        txtId.setText("");
        txtOrderCode.setText("");

        // Reset combobox
        if (cboSupplierId.getItemCount() > 0) cboSupplierId.setSelectedIndex(0);
        if (cboEmployeeId.getItemCount() > 0) cboEmployeeId.setSelectedIndex(0); // Cập nhật thêm dòng này

        txtOrderDate.setText("");
        txtTotalAmount.setText("");
        txtSearch.setText("");
        tblOrders.clearSelection();
    }
}