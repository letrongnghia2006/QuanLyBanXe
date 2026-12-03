package com.example.sales.view;

import com.example.sales.controller.CustomerController;
import com.example.sales.model.entity.Customer;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.List;

public class CustomerManagementPanel extends JPanel {

    private final CustomerController customerController;

    private JTextField txtId;
    private JTextField txtCustomerCode;
    private JTextField txtFullName;
    private JTextField txtPhone;
    private JTextField txtAddress;
    private JTextField txtSearch;

    private JTable tblCustomers;
    private DefaultTableModel customerTableModel;

    private Long selectedCustomerId;

    // ===== COLOR =====
    private static final Color COLOR_BG = Color.WHITE;
    private static final Color COLOR_BORDER = new Color(200, 204, 209);
    private static final Color BTN_BLUE_BG = new Color(0, 102, 204);
    private static final Color BTN_RED_BG = new Color(253, 236, 234);
    private static final Color BTN_RED_TEXT = new Color(220, 53, 69);

    /** Khởi tạo panel, thiết lập giao diện và nạp dữ liệu */
    public CustomerManagementPanel(CustomerController customerController) {
        this.customerController = customerController;
        initComponents();
        loadCustomerTable();
    }

    /** Thiết lập bố cục tổng thể và các thành phần chính của Panel */
    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(12, 12, 12, 12));
        setBackground(COLOR_BG);

        JLabel lblHeader = new JLabel("QUẢN LÝ KHÁCH HÀNG");
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 18));
        add(lblHeader, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBackground(COLOR_BG);
        add(centerPanel, BorderLayout.CENTER);

        centerPanel.add(buildFormPanel(), BorderLayout.NORTH);
        centerPanel.add(buildTablePanel(), BorderLayout.CENTER);
    }

    /** Xây dựng Panel chứa form nhập liệu và nhóm nút chức năng */
    private JPanel buildFormPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(COLOR_BG);

        JPanel form = new JPanel(new GridLayout(3, 4, 8, 8));
        form.setBackground(COLOR_BG);

        txtId = createModernField(false);
        txtId.setBackground(new Color(233,236,239));

        txtCustomerCode = createModernField(true);
        txtFullName = createModernField(true);
        txtPhone = createModernField(true);
        txtAddress = createModernField(true);
        txtSearch = createModernField(true);

        form.add(new JLabel("ID"));
        form.add(txtId);
        form.add(new JLabel("Mã KH"));
        form.add(txtCustomerCode);

        form.add(new JLabel("Họ tên"));
        form.add(txtFullName);
        form.add(new JLabel("Điện thoại"));
        form.add(txtPhone);

        form.add(new JLabel("Địa chỉ"));
        form.add(txtAddress);
        form.add(new JLabel("Tìm kiếm"));
        form.add(txtSearch);

        panel.add(form, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonPanel.setBackground(COLOR_BG);

        JButton btnAdd = createModernButton("Thêm", BTN_BLUE_BG, Color.WHITE);
        JButton btnUpdate = createModernButton("Cập nhật", new Color(240,240,240), Color.BLACK);
        JButton btnDelete = createModernButton("Xóa", BTN_RED_BG, BTN_RED_TEXT);
        JButton btnSearch = createModernButton("Tìm", BTN_BLUE_BG, Color.WHITE);
        JButton btnRefresh = createModernButton("Làm mới", new Color(240,240,240), Color.BLACK);

        btnAdd.addActionListener(e -> createCustomer());
        btnUpdate.addActionListener(e -> updateCustomer());
        btnDelete.addActionListener(e -> deleteCustomer());
        btnSearch.addActionListener(e -> searchCustomers());
        btnRefresh.addActionListener(e -> {
            clearForm();
            loadCustomerTable();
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

    /** Xây dựng bảng hiển thị dữ liệu và cấu hình Renderer, Listener */
    private JScrollPane buildTablePanel() {
        String[] columns = {"ID", "Mã KH", "Họ tên", "Điện thoại", "Địa chỉ"};

        customerTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblCustomers = new JTable(customerTableModel);
        tblCustomers.setRowHeight(40); // Thống nhất độ cao dòng
        tblCustomers.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tblCustomers.setShowGrid(false);
        tblCustomers.setIntercellSpacing(new Dimension(0, 0));

        // 1. Tinh chỉnh Header đồng bộ (Có Font Bold và Border Matte)
        JTableHeader header = tblCustomers.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(new Color(245, 247, 250));
        header.setForeground(new Color(80, 80, 80));
        header.setReorderingAllowed(false);
        // Tạo đường kẻ ngang trên và dưới cho Header
        header.setBorder(BorderFactory.createMatteBorder(1, 0, 1, 0, new Color(220, 225, 230)));

        // 2. Thiết lập Renderer cho Zebra Striping và Padding
        tblCustomers.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {

                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                if (isSelected) {
                    c.setBackground(new Color(0, 120, 215));
                    c.setForeground(Color.WHITE);
                } else {
                    // Xen kẽ màu trắng và xám nhạt (đồng bộ với Category/Product)
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(245, 247, 250));
                    c.setForeground(new Color(33, 37, 41));
                }

                // Tăng padding lên 15px để text thông thoáng hơn như các bảng trước
                setBorder(new EmptyBorder(0, 15, 0, 15));
                return c;
            }
        });

        // 3. Sự kiện chọn dòng
        tblCustomers.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblCustomers.getSelectedRow() != -1) {
                fillFormFromSelectedRow();
            }
        });

        // 4. Tinh chỉnh ScrollPane
        JScrollPane scrollPane = new JScrollPane(tblCustomers);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(Color.WHITE);

        return scrollPane;
    }

    /** Tạo ô nhập liệu tùy chỉnh với hiệu ứng khi focus */
    private JTextField createModernField(boolean editable) {
        JTextField field = new JTextField();

        field.setPreferredSize(new Dimension(200, 36));
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setEditable(editable);

        field.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(COLOR_BORDER, 1, true),
                new EmptyBorder(8, 10, 8, 10)
        ));

        field.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                field.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(new Color(0,120,215), 2, true),
                        new EmptyBorder(7, 9, 7, 9)
                ));
            }

            public void focusLost(java.awt.event.FocusEvent evt) {
                field.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(COLOR_BORDER, 1, true),
                        new EmptyBorder(8, 10, 8, 10)
                ));
            }
        });

        return field;
    }

    /** Tạo nút bấm hiện đại với đồ họa tự vẽ (bo góc, hiệu ứng màu) */
    private JButton createModernButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                if (getModel().isPressed()) {
                    g2.setColor(bg.darker());
                } else if (getModel().isRollover()) {
                    g2.setColor(bg.brighter());
                } else {
                    g2.setColor(bg);
                }

                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                super.paintComponent(g);
            }
        };

        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setBorder(new EmptyBorder(8, 16, 8, 16));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return btn;
    }

    /** Lấy toàn bộ danh sách khách hàng từ controller và nạp vào bảng */
    private void loadCustomerTable() {
        List<Customer> customers = customerController.getAllCustomers();
        renderCustomerTable(customers);
    }

    /** Cập nhật nội dung Model của bảng bằng danh sách khách hàng mới */
    private void renderCustomerTable(List<Customer> customers) {
        customerTableModel.setRowCount(0);

        for (Customer c : customers) {
            customerTableModel.addRow(new Object[]{
                    c.getId(),
                    c.getCustomerCode(),
                    c.getFullName(),
                    c.getPhone(),
                    c.getAddress()
            });
        }
    }

    /** Thu thập dữ liệu từ form và gọi controller để lưu khách hàng mới */
    private void createCustomer() {
        try {
            Customer customer = customerController.createCustomer(
                    txtCustomerCode.getText(),
                    txtFullName.getText(),
                    txtPhone.getText(),
                    txtAddress.getText()
            );

            JOptionPane.showMessageDialog(this, "Thêm thành công: " + customer.getFullName());

            clearForm();
            loadCustomerTable();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Gọi controller để cập nhật thông tin khách hàng dựa trên ID đã chọn */
    private void updateCustomer() {
        try {
            if (selectedCustomerId == null) {
                JOptionPane.showMessageDialog(this, "Chọn khách hàng!");
                return;
            }

            Customer customer = customerController.updateCustomer(
                    selectedCustomerId,
                    txtCustomerCode.getText(),
                    txtFullName.getText(),
                    txtPhone.getText(),
                    txtAddress.getText()
            );

            JOptionPane.showMessageDialog(this, "Cập nhật thành công: " + customer.getFullName());

            clearForm();
            loadCustomerTable();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Xóa khách hàng khỏi hệ thống sau khi nhận xác nhận từ người dùng */
    private void deleteCustomer() {
        try {
            if (selectedCustomerId == null) {
                JOptionPane.showMessageDialog(this, "Chọn khách hàng!");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Bạn chắc chắn xóa?",
                    "Xác nhận",
                    JOptionPane.YES_NO_OPTION
            );

            if (confirm == JOptionPane.YES_OPTION) {
                customerController.deleteCustomer(selectedCustomerId);
                JOptionPane.showMessageDialog(this, "Đã xóa!");
                clearForm();
                loadCustomerTable();
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Tìm kiếm khách hàng theo từ khóa và hiển thị kết quả lên bảng */
    private void searchCustomers() {
        String keyword = txtSearch.getText();
        List<Customer> customers = customerController.searchCustomers(keyword);
        renderCustomerTable(customers);
    }

    /** Lấy dữ liệu từ dòng đang chọn trong bảng để điền ngược lại form nhập liệu */
    private void fillFormFromSelectedRow() {
        int row = tblCustomers.getSelectedRow();

        selectedCustomerId = Long.valueOf(tblCustomers.getValueAt(row, 0).toString());

        txtId.setText(String.valueOf(tblCustomers.getValueAt(row, 0)));
        txtCustomerCode.setText(String.valueOf(tblCustomers.getValueAt(row, 1)));
        txtFullName.setText(String.valueOf(tblCustomers.getValueAt(row, 2)));
        txtPhone.setText(tblCustomers.getValueAt(row, 3) != null ? tblCustomers.getValueAt(row, 3).toString() : "");
        txtAddress.setText(tblCustomers.getValueAt(row, 4) != null ? tblCustomers.getValueAt(row, 4).toString() : "");
    }

    /** Đưa các ô nhập liệu về trạng thái trống và hủy chọn dòng trên bảng */
    private void clearForm() {
        selectedCustomerId = null;
        txtId.setText("");
        txtCustomerCode.setText("");
        txtFullName.setText("");
        txtPhone.setText("");
        txtAddress.setText("");
        txtSearch.setText("");
        tblCustomers.clearSelection();
    }
}