package com.example.sales.view;

import com.example.sales.controller.ProductController;
import com.example.sales.controller.PurchaseOrderController;
import com.example.sales.controller.PurchaseOrderDetailController;
import com.example.sales.model.entity.PurchaseOrderDetail;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

public class PurchaseOrderDetailManagementPanel extends JPanel {

    private final PurchaseOrderDetailController controller;
    private final PurchaseOrderController orderController;
    private final ProductController productController;

    private JTextField txtId;

    // Chuyển JTextField thành JComboBox
    private JComboBox<OrderItem> cboOrderId;
    private JComboBox<ProductItem> cboProductId;

    private JTextField txtQuantity;
    private JTextField txtUnitPrice;
    private JTextField txtLineTotal;
    private JTextField txtSearch;

    private JTable tblDetails;
    private DefaultTableModel tableModel;

    private Long selectedDetailId;

    private static final Color COLOR_BG = Color.WHITE;
    private static final Color COLOR_BORDER = new Color(200, 204, 209);
    private static final Color BTN_BLUE_BG = new Color(0, 102, 204);
    private static final Color BTN_RED_BG = new Color(253, 236, 234);
    private static final Color BTN_RED_TEXT = new Color(220, 53, 69);

    //  Class phụ trợ cho Đơn hàng
    private static class OrderItem {
        private Long id;
        private String display;

        public OrderItem(Long id, String display) {
            this.id = id;
            this.display = display;
        }
        public Long getId() { return id; }
        @Override public String toString() { return display; }
    }

    // Class phụ trợ cho Sản phẩm
    private static class ProductItem {
        private Long id;
        private String display;

        public ProductItem(Long id, String display) {
            this.id = id;
            this.display = display;
        }
        public Long getId() { return id; }
        @Override public String toString() { return display; }
    }

    /** Khởi tạo panel, thiết lập controller và nạp dữ liệu ban đầu */
    public PurchaseOrderDetailManagementPanel(
            PurchaseOrderDetailController controller,
            PurchaseOrderController orderController,
            ProductController productController) {

        this.controller = controller;
        this.orderController = orderController;
        this.productController = productController;

        initComponents();
        loadOrders();   // Gọi hàm kéo dữ liệu Đơn mua thật
        loadProducts(); // Gọi hàm kéo dữ liệu Sản phẩm (Xe) thật
        loadDetailTable();
    }

    /** Khởi tạo bố cục (Layout) và phân bổ các vùng giao diện chính */
    private void initComponents() {
        setLayout(new BorderLayout(10,10));
        setBorder(new EmptyBorder(12,12,12,12));
        setBackground(COLOR_BG);

        JLabel lblHeader = new JLabel("QUẢN LÝ CHI TIẾT ĐƠN MUA");
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 18));
        add(lblHeader, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(10,10));
        centerPanel.setBackground(COLOR_BG);
        add(centerPanel, BorderLayout.CENTER);

        centerPanel.add(buildFormPanel(), BorderLayout.NORTH);
        centerPanel.add(buildTablePanel(), BorderLayout.CENTER);
    }

    // : Hàm load dữ liệu mẫu cho ComboBox (Bạn sẽ thay bằng dữ liệu từ DB sau)
    private void loadOrders() {
        cboOrderId.removeAllItems();
        orderController.getAllOrders().forEach(o ->
                cboOrderId.addItem(new OrderItem(o.getId(), o.toString())));
    }

    private void loadProducts() {
        cboProductId.removeAllItems();
        productController.getAllProducts().forEach(p ->
                cboProductId.addItem(new ProductItem(p.getId(), p.toString())));
    }

    /** Xây dựng vùng nhập liệu (Form) và các nút điều khiển chức năng */
    private JPanel buildFormPanel() {
        JPanel panel = new JPanel(new BorderLayout(10,10));
        panel.setBackground(COLOR_BG);

        JPanel form = new JPanel(new GridLayout(4,4,8,8));
        form.setBackground(COLOR_BG);

        txtId = createModernField(false);
        txtId.setBackground(new Color(233,236,239));

        //  Khởi tạo ComboBox
        cboOrderId = createModernComboBox();
        cboProductId = createModernComboBox();

        txtQuantity = createModernField(true);
        txtUnitPrice = createModernField(true);
        txtLineTotal = createModernField(false);
        txtSearch = createModernField(true);

        form.add(new JLabel("ID")); form.add(txtId);

        // Đưa ComboBox vào form
        form.add(new JLabel("Đơn hàng")); form.add(cboOrderId);
        form.add(new JLabel("Sản phẩm")); form.add(cboProductId);

        form.add(new JLabel("Số lượng")); form.add(txtQuantity);

        form.add(new JLabel("Đơn giá")); form.add(txtUnitPrice);
        form.add(new JLabel("Thành tiền")); form.add(txtLineTotal);

        form.add(new JLabel("Tìm kiếm")); form.add(txtSearch);
        form.add(new JLabel()); form.add(new JLabel());

        panel.add(form, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonPanel.setBackground(COLOR_BG);

        JButton btnAdd = createModernButton("Thêm", BTN_BLUE_BG, Color.WHITE);
        JButton btnUpdate = createModernButton("Cập nhật", new Color(240,240,240), Color.BLACK);
        JButton btnDelete = createModernButton("Xóa", BTN_RED_BG, BTN_RED_TEXT);
        JButton btnSearch = createModernButton("Tìm", BTN_BLUE_BG, Color.WHITE);
        JButton btnRefresh = createModernButton("Làm mới", new Color(240,240,240), Color.BLACK);

        btnAdd.addActionListener(e -> addDetail());
        btnUpdate.addActionListener(e -> updateDetail());
        btnDelete.addActionListener(e -> deleteDetail());
        btnSearch.addActionListener(e -> searchDetails());
        btnRefresh.addActionListener(e -> {
            clearForm();
            loadDetailTable();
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

    /** Xây dựng bảng hiển thị dữ liệu và cấu hình giao diện dòng/cột */
    private JScrollPane buildTablePanel() {
        String[] columns = {"ID", "Đơn hàng", "Sản phẩm", "Số lượng", "Đơn giá", "Thành tiền"};

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        tblDetails = new JTable(tableModel);
        tblDetails.setRowHeight(40);
        tblDetails.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tblDetails.setShowGrid(false);
        tblDetails.setIntercellSpacing(new Dimension(0, 0));

        JTableHeader header = tblDetails.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(new Color(245, 247, 250));
        header.setForeground(new Color(80, 80, 80));
        header.setReorderingAllowed(false);
        header.setBorder(BorderFactory.createMatteBorder(1, 0, 1, 0, new Color(220, 225, 230)));

        tblDetails.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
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

        tblDetails.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblDetails.getSelectedRow() != -1) {
                fillFormFromSelectedRow();
            }
        });

        JScrollPane sp = new JScrollPane(tblDetails);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(Color.WHITE);

        return sp;
    }

    /** Tạo TextField modern với hiệu ứng đổi màu viền khi Focus */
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

    //  Hàm tạo ComboBox dùng chung chuẩn giao diện Modern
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

    /** Vẽ lại Button với bo góc và hiệu ứng màu sắc khi tương tác */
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

    /** Lấy toàn bộ dữ liệu từ Controller để hiển thị lên bảng */
    private void loadDetailTable(){
        renderTable(controller.getAllDetails());
    }

    /** Cập nhật nội dung hiển thị của bảng từ danh sách Entity */
    private void renderTable(List<PurchaseOrderDetail> details){
        tableModel.setRowCount(0);
        for(PurchaseOrderDetail d: details){
            tableModel.addRow(new Object[]{
                    d.getId(),
                    d.getOrder(),
                    d.getProduct(),
                    d.getQuantity(),
                    d.getUnitPrice(),
                    d.getLineTotal()
            });
        }
    }

    /** Xử lý thêm mới một chi tiết đơn mua hàng */
    private void addDetail(){
        try{
            // Lấy ID Đơn hàng
            OrderItem selectedOrder = (OrderItem) cboOrderId.getSelectedItem();
            if (selectedOrder == null) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn Đơn hàng!");
                return;
            }
            Long orderId = selectedOrder.getId();

            // Lấy ID Sản phẩm
            ProductItem selectedProduct = (ProductItem) cboProductId.getSelectedItem();
            if (selectedProduct == null) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn Sản phẩm!");
                return;
            }
            Long productId = selectedProduct.getId();

            controller.add(
                    orderId,
                    productId,
                    Integer.parseInt(txtQuantity.getText().trim()),
                    new BigDecimal(txtUnitPrice.getText().trim())
            );
            JOptionPane.showMessageDialog(this,"Thêm thành công!");
            clearForm();
            loadDetailTable();
        }catch(NumberFormatException ex){
            // Bắt lỗi thêm nếu người dùng gõ chữ vào ô Số lượng / Đơn giá
            JOptionPane.showMessageDialog(this, "Lỗi nhập liệu: Số lượng và Đơn giá phải là số hợp lệ!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }catch(Exception ex){
            JOptionPane.showMessageDialog(this,ex.getMessage());
        }
    }

    /** Cập nhật thông tin chi tiết đơn mua dựa trên bản ghi đang chọn */
    private void updateDetail(){
        if(selectedDetailId==null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn dòng cần cập nhật!");
            return;
        }

        try {
            // Hàm update cũ của bạn chỉ gọi sửa Quantity và UnitPrice
            controller.update(
                    selectedDetailId,
                    Integer.parseInt(txtQuantity.getText().trim()),
                    new BigDecimal(txtUnitPrice.getText().trim())
            );
            JOptionPane.showMessageDialog(this,"Cập nhật thành công!");
            loadDetailTable();
        }catch(NumberFormatException ex){
            JOptionPane.showMessageDialog(this, "Lỗi nhập liệu: Số lượng và Đơn giá phải là số hợp lệ!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }catch(Exception ex){
            JOptionPane.showMessageDialog(this,ex.getMessage());
        }
    }

    /** Xóa chi tiết đơn mua đang được chọn */
    private void deleteDetail(){
        if(selectedDetailId==null) return;
        controller.delete(selectedDetailId);
        loadDetailTable();
    }

    /** Lọc danh sách hiển thị dựa trên mã đơn hàng từ ô tìm kiếm */
    private void searchDetails() {
        String keyword = txtSearch.getText().trim().toLowerCase();
        List<PurchaseOrderDetail> details = controller.getAllDetails().stream()
                .filter(d -> keyword.isEmpty()
                        || (d.getOrder()!=null && d.getOrder().toString().toLowerCase().contains(keyword)))
                .toList();
        renderTable(details);
    }

    /** Đổ dữ liệu từ dòng được chọn trong bảng lên các ô nhập liệu của Form */
    private void fillFormFromSelectedRow(){
        int row = tblDetails.getSelectedRow();
        if(row==-1) return;

        selectedDetailId = Long.valueOf(tblDetails.getValueAt(row,0).toString());

        txtId.setText(tblDetails.getValueAt(row,0).toString());

        // Tự động match ComboBox Đơn hàng
        String orderStr = tblDetails.getValueAt(row, 1) != null ? tblDetails.getValueAt(row, 1).toString() : "";
        for (int i = 0; i < cboOrderId.getItemCount(); i++) {
            if (cboOrderId.getItemAt(i).toString().equals(orderStr)) {
                cboOrderId.setSelectedIndex(i);
                break;
            }
        }

        // Tự động match ComboBox Sản phẩm
        String productStr = tblDetails.getValueAt(row, 2) != null ? tblDetails.getValueAt(row, 2).toString() : "";
        for (int i = 0; i < cboProductId.getItemCount(); i++) {
            if (cboProductId.getItemAt(i).toString().equals(productStr)) {
                cboProductId.setSelectedIndex(i);
                break;
            }
        }

        txtQuantity.setText(tblDetails.getValueAt(row,3).toString());
        txtUnitPrice.setText(tblDetails.getValueAt(row,4).toString());
        txtLineTotal.setText(tblDetails.getValueAt(row,5).toString());
    }

    /** Xóa sạch nội dung các ô nhập liệu và hủy trạng thái chọn bảng */
    private void clearForm(){
        selectedDetailId = null;
        txtId.setText("");

        // Reset ComboBox về vị trí đầu
        if (cboOrderId.getItemCount() > 0) cboOrderId.setSelectedIndex(0);
        if (cboProductId.getItemCount() > 0) cboProductId.setSelectedIndex(0);

        txtQuantity.setText(""); txtUnitPrice.setText(""); txtLineTotal.setText("");
        txtSearch.setText("");
        tblDetails.clearSelection();
    }
}