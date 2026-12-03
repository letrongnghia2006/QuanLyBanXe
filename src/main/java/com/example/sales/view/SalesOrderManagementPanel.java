package com.example.sales.view;

import com.example.sales.controller.CustomerController;
import com.example.sales.controller.EmployeeController;
import com.example.sales.controller.SalesOrderController;
import com.example.sales.model.entity.Customer;
import com.example.sales.model.entity.Employee;
import com.example.sales.model.entity.SalesOrder;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class SalesOrderManagementPanel extends JPanel {

    private final SalesOrderController controller;

    //  Thêm Controller để lấy dữ liệu Khách hàng và Nhân viên
    private final CustomerController customerController;
    private final EmployeeController employeeController;

    private JTextField txtId, txtOrderCode;

    private JComboBox<CustomerItem> cboCustomerId;
    private JComboBox<EmployeeItem> cboEmployeeId;

    private JTextField txtOrderDate, txtTotalAmount, txtSearch;
    private JTable tblOrders;
    private DefaultTableModel tableModel;
    private Long selectedOrderId;

    // Định nghĩa bảng màu và hằng số giao diện (Modern UI)
    private static final Color COLOR_BG = Color.WHITE;
    private static final Color COLOR_TEXT = new Color(33, 33, 33);
    private static final Color COLOR_BORDER = new Color(200, 204, 209);
    private static final Color BTN_BLUE_BG = new Color(0, 102, 204);
    private static final Color BTN_GRAY_BG = new Color(235, 237, 240);
    private static final Color BTN_RED_BG = new Color(253, 236, 234);
    private static final Color BTN_RED_BORDER = new Color(220, 53, 69);
    private static final Color BTN_RED_TEXT = new Color(220, 53, 69);
    private static final Color TABLE_HEADER_BG = Color.WHITE;
    private static final Color TABLE_STRIPE_BG = new Color(249, 250, 251);

    private static class CustomerItem {
        private Long id;
        private String display;

        public CustomerItem(Long id, String display) {
            this.id = id;
            this.display = display;
        }
        public Long getId() { return id; }
        @Override public String toString() { return display; }
    }

    private static class EmployeeItem {
        private Long id;
        private String display;

        public EmployeeItem(Long id, String display) {
            this.id = id;
            this.display = display;
        }
        public Long getId() { return id; }
        @Override public String toString() { return display; }
    }

    /**  Constructor nhận thêm 2 Controllers */
    public SalesOrderManagementPanel(
            SalesOrderController controller,
            CustomerController customerController,
            EmployeeController employeeController) {

        this.controller = controller;
        this.customerController = customerController;
        this.employeeController = employeeController;

        initComponents();
        loadCustomers(); // Kéo danh sách khách hàng thật
        loadEmployees(); // Kéo danh sách nhân viên thật
        loadOrderTable();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10,10));
        setBackground(COLOR_BG);
        setBorder(new EmptyBorder(20,30,20,30));

        JLabel lblHeader = new JLabel("QUẢN LÝ ĐƠN BÁN");
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblHeader.setForeground(new Color(15,24,36));
        lblHeader.setBorder(new EmptyBorder(0,0,20,0));
        add(lblHeader, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(0,20));
        centerPanel.setBackground(COLOR_BG);
        add(centerPanel, BorderLayout.CENTER);

        centerPanel.add(buildFormPanel(), BorderLayout.NORTH);
        centerPanel.add(buildTablePanel(), BorderLayout.CENTER);
    }

    /**  Hàm load dữ liệu thật từ Database */
    private void loadCustomers() {
        cboCustomerId.removeAllItems();
        // Lấy danh sách khách hàng từ Controller (Đảm bảo tên hàm getAll() hoặc getAllCustomers() đúng với code của bạn)
        for (Customer c : customerController.getAllCustomers()) {
            cboCustomerId.addItem(new CustomerItem(c.getId(), c.toString()));
        }
    }

    private void loadEmployees() {
        cboEmployeeId.removeAllItems();
        // Lấy danh sách nhân viên từ Controller
        for (Employee e : employeeController.getAllEmployees()) {
            cboEmployeeId.addItem(new EmployeeItem(e.getId(), e.toString()));
        }
    }

    private JPanel buildFormPanel() {
        JPanel panel = new JPanel(new BorderLayout(10,10));
        panel.setBackground(COLOR_BG);

        JPanel form = new JPanel(new GridLayout(4,4,10,10));
        form.setBackground(COLOR_BG);

        txtId = createField(false);
        txtId.setBackground(new Color(233,236,239));
        txtOrderCode = createField(true);

        cboCustomerId = createModernComboBox();
        cboEmployeeId = createModernComboBox();

        txtOrderDate = createField(true);
        txtTotalAmount = createField(true);
        txtSearch = createField(true);

        form.add(createLabel("ID")); form.add(txtId);
        form.add(createLabel("Mã đơn hàng")); form.add(txtOrderCode);

        form.add(createLabel("Khách hàng")); form.add(cboCustomerId);
        form.add(createLabel("Nhân viên")); form.add(cboEmployeeId);

        form.add(createLabel("Ngày đặt (YYYY-MM-DD)")); form.add(txtOrderDate);
        form.add(createLabel("Tổng tiền")); form.add(txtTotalAmount);

        form.add(createLabel("Tìm kiếm")); form.add(txtSearch);
        form.add(new JLabel()); form.add(new JLabel());

        panel.add(form, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT,10,5));
        buttonPanel.setBackground(COLOR_BG);

        JButton btnAdd = createButton("Thêm", BTN_BLUE_BG, Color.WHITE, BTN_BLUE_BG);
        JButton btnUpdate = createButton("Cập nhật", BTN_GRAY_BG, new Color(40,70,110), COLOR_BORDER);
        JButton btnDelete = createButton("Xóa", BTN_RED_BG, BTN_RED_TEXT, BTN_RED_BORDER);
        JButton btnSearch = createButton("Tìm", BTN_BLUE_BG, Color.WHITE, BTN_BLUE_BG);
        JButton btnRefresh = createButton("Làm mới", BTN_GRAY_BG, new Color(40,70,110), COLOR_BORDER);

        btnAdd.addActionListener(e -> addOrder());
        btnUpdate.addActionListener(e -> updateOrder());
        btnDelete.addActionListener(e -> deleteOrder());
        btnSearch.addActionListener(e -> searchOrders());
        btnRefresh.addActionListener(e -> { clearForm(); loadOrderTable(); });

        buttonPanel.add(btnAdd); buttonPanel.add(btnUpdate); buttonPanel.add(btnDelete);
        buttonPanel.add(btnSearch); buttonPanel.add(txtSearch); buttonPanel.add(btnRefresh);

        panel.add(buttonPanel, BorderLayout.SOUTH);
        return panel;
    }

    private JScrollPane buildTablePanel() {
        String[] columns = {"ID","Mã đơn hàng","Khách hàng","Nhân viên","Ngày đặt","Tổng tiền"};
        tableModel = new DefaultTableModel(columns,0){
            @Override public boolean isCellEditable(int row,int column){ return false; }
        };

        tblOrders = new JTable(tableModel);
        tblOrders.setRowHeight(40);
        tblOrders.setFont(new Font("Segoe UI",Font.PLAIN,13));
        tblOrders.setShowGrid(false);

        JTableHeader header = tblOrders.getTableHeader();
        header.setFont(new Font("Segoe UI",Font.BOLD,13));
        header.setBackground(TABLE_HEADER_BG);
        header.setBorder(BorderFactory.createMatteBorder(1,0,1,0,COLOR_BORDER));

        tblOrders.setDefaultRenderer(Object.class,new DefaultTableCellRenderer(){
            public Component getTableCellRendererComponent(JTable table,Object value,boolean isSelected,boolean hasFocus,int row,int col){
                Component c = super.getTableCellRendererComponent(table,value,isSelected,hasFocus,row,col);
                c.setBackground(isSelected ? new Color(0,120,215) : (row%2==0?COLOR_BG:TABLE_STRIPE_BG));
                c.setForeground(isSelected ? Color.WHITE : Color.BLACK);
                return c;
            }
        });

        tblOrders.getSelectionModel().addListSelectionListener(e -> {
            if(!e.getValueIsAdjusting() && tblOrders.getSelectedRow() != -1) fillFormFromSelectedRow();
        });

        return new JScrollPane(tblOrders);
    }

    private JLabel createLabel(String t){
        JLabel lb = new JLabel(t);
        lb.setFont(new Font("Segoe UI",Font.PLAIN,13));
        lb.setForeground(COLOR_TEXT);
        return lb;
    }

    private JTextField createField(boolean editable){
        JTextField f = new JTextField();
        f.setPreferredSize(new Dimension(220,36));
        f.setEditable(editable);
        f.setFont(new Font("Segoe UI",Font.PLAIN,14));
        f.setBorder(new CompoundBorder(new LineBorder(COLOR_BORDER,1,true), new EmptyBorder(8,12,8,12)));

        f.addFocusListener(new java.awt.event.FocusAdapter(){
            public void focusGained(java.awt.event.FocusEvent e){
                f.setBorder(new CompoundBorder(new LineBorder(new Color(0,120,215),2,true), new EmptyBorder(7,11,7,11)));
            }
            public void focusLost(java.awt.event.FocusEvent e){
                f.setBorder(new CompoundBorder(new LineBorder(COLOR_BORDER,1,true), new EmptyBorder(8,12,8,12)));
            }
        });
        return f;
    }

    private <T> JComboBox<T> createModernComboBox() {
        JComboBox<T> cb = new JComboBox<>();
        cb.setPreferredSize(new Dimension(220, 36));
        cb.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cb.setBackground(Color.WHITE);
        cb.setBorder(new CompoundBorder(new LineBorder(COLOR_BORDER, 1, true), new EmptyBorder(4, 8, 4, 8)));
        return cb;
    }

    private JButton createButton(String text, Color bg, Color fg, Color border){
        JButton btn = new JButton(text){
            @Override
            protected void paintComponent(Graphics g){
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isPressed() ? bg.darker() : (getModel().isRollover() ? bg.brighter() : bg));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
                setForeground(fg);
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void loadOrderTable(){
        renderTable(controller.getAll());
    }

    private void renderTable(List<SalesOrder> orders){
        tableModel.setRowCount(0);
        for(SalesOrder o: orders){
            tableModel.addRow(new Object[]{o.getId(), o.getOrderCode(), o.getCustomer(), o.getEmployee(), o.getOrderDate(), o.getTotalAmount()});
        }
    }

    private void addOrder(){
        try{
            CustomerItem selectedCustomer = (CustomerItem) cboCustomerId.getSelectedItem();
            if (selectedCustomer == null) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn Khách hàng!");
                return;
            }
            Long customerId = selectedCustomer.getId();

            EmployeeItem selectedEmployee = (EmployeeItem) cboEmployeeId.getSelectedItem();
            if (selectedEmployee == null) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn Nhân viên!");
                return;
            }
            Long employeeId = selectedEmployee.getId();

            controller.create(
                    txtOrderCode.getText().trim(),
                    customerId,
                    employeeId,
                    LocalDate.parse(txtOrderDate.getText().trim()),
                    Double.parseDouble(txtTotalAmount.getText().trim())
            );
            JOptionPane.showMessageDialog(this,"Thêm đơn hàng thành công!");
            clearForm(); loadOrderTable();
        }catch(Exception ex){
            JOptionPane.showMessageDialog(this,"Lỗi nhập liệu: Vui lòng kiểm tra định dạng Ngày hoặc Tổng tiền.\n" + ex.getMessage(),"Lỗi thêm",JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateOrder(){
        try{
            if(selectedOrderId==null){
                JOptionPane.showMessageDialog(this,"Vui lòng chọn đơn hàng để cập nhật.");
                return;
            }

            CustomerItem selectedCustomer = (CustomerItem) cboCustomerId.getSelectedItem();
            if (selectedCustomer == null) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn Khách hàng!");
                return;
            }
            Long customerId = selectedCustomer.getId();

            EmployeeItem selectedEmployee = (EmployeeItem) cboEmployeeId.getSelectedItem();
            if (selectedEmployee == null) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn Nhân viên!");
                return;
            }
            Long employeeId = selectedEmployee.getId();

            controller.update(
                    selectedOrderId,
                    txtOrderCode.getText().trim(),
                    customerId,
                    employeeId,
                    LocalDate.parse(txtOrderDate.getText().trim()),
                    Double.parseDouble(txtTotalAmount.getText().trim())
            );
            JOptionPane.showMessageDialog(this,"Cập nhật thành công!");
            clearForm(); loadOrderTable();
        }catch(Exception ex){
            JOptionPane.showMessageDialog(this,"Lỗi nhập liệu: Vui lòng kiểm tra định dạng Ngày hoặc Tổng tiền.\n" + ex.getMessage(),"Lỗi cập nhật",JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteOrder(){
        try{
            if(selectedOrderId==null){
                JOptionPane.showMessageDialog(this,"Vui lòng chọn đơn hàng để xóa.");
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(this,"Bạn có chắc muốn xóa đơn hàng?","Xác nhận",JOptionPane.YES_NO_OPTION);
            if(confirm==JOptionPane.YES_OPTION){
                controller.delete(selectedOrderId);
                JOptionPane.showMessageDialog(this,"Xóa thành công!");
                clearForm(); loadOrderTable();
            }
        }catch(Exception ex){
            JOptionPane.showMessageDialog(this,ex.getMessage(),"Lỗi xóa",JOptionPane.ERROR_MESSAGE);
        }
    }

    private void searchOrders() {
        String keyword = txtSearch.getText().trim().toLowerCase();
        List<SalesOrder> orders = controller.getAll().stream()
                .filter(o -> keyword.isEmpty() || (o.getOrderCode() != null && o.getOrderCode().toLowerCase().contains(keyword)))
                .toList();
        renderTable(orders);
    }

    private void fillFormFromSelectedRow(){
        int row = tblOrders.getSelectedRow();
        if(row==-1) return;
        selectedOrderId = Long.valueOf(tblOrders.getValueAt(row,0).toString());
        txtId.setText(tblOrders.getValueAt(row,0).toString());
        txtOrderCode.setText(tblOrders.getValueAt(row,1).toString());

        String customerStr = tblOrders.getValueAt(row, 2) != null ? tblOrders.getValueAt(row, 2).toString() : "";
        for (int i = 0; i < cboCustomerId.getItemCount(); i++) {
            if (cboCustomerId.getItemAt(i).toString().equals(customerStr)) {
                cboCustomerId.setSelectedIndex(i);
                break;
            }
        }

        String employeeStr = tblOrders.getValueAt(row, 3) != null ? tblOrders.getValueAt(row, 3).toString() : "";
        for (int i = 0; i < cboEmployeeId.getItemCount(); i++) {
            if (cboEmployeeId.getItemAt(i).toString().equals(employeeStr)) {
                cboEmployeeId.setSelectedIndex(i);
                break;
            }
        }

        txtOrderDate.setText(tblOrders.getValueAt(row,4).toString());
        txtTotalAmount.setText(tblOrders.getValueAt(row,5).toString());
    }

    private void clearForm(){
        selectedOrderId=null;
        txtId.setText(""); txtOrderCode.setText("");

        if (cboCustomerId.getItemCount() > 0) cboCustomerId.setSelectedIndex(0);
        if (cboEmployeeId.getItemCount() > 0) cboEmployeeId.setSelectedIndex(0);

        txtOrderDate.setText(""); txtTotalAmount.setText("");
        txtSearch.setText("");
        tblOrders.clearSelection();
    }
}