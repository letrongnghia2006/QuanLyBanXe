package com.example.sales.view;

import com.example.sales.SalesInvoicePdfExporter;
import com.example.sales.controller.ProductController;
import com.example.sales.controller.SalesOrderController;
import com.example.sales.controller.SalesOrderDetailController;
import com.example.sales.model.entity.SalesOrder;
import com.example.sales.model.entity.SalesOrderDetail;
import com.example.sales.model.entity.Vehicles;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.io.File;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class SalesOrderDetailManagementPanel extends JPanel {

    private final SalesOrderDetailController controller;
    private final SalesOrderController orderController;
    private final ProductController productController;

    private JTextField txtId;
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
    private static final Color COLOR_TEXT = new Color(33, 33, 33);
    private static final Color COLOR_BORDER = new Color(200, 204, 209);

    private static final Color BTN_BLUE_BG = new Color(0, 102, 204);
    private static final Color BTN_GRAY_BG = new Color(235, 237, 240);
    private static final Color BTN_RED_BG = new Color(253, 236, 234);
    private static final Color BTN_RED_BORDER = new Color(220, 53, 69);
    private static final Color BTN_RED_TEXT = new Color(220, 53, 69);

    private static final Color TABLE_HEADER_BG = Color.WHITE;
    private static final Color TABLE_STRIPE_BG = new Color(249, 250, 251);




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

    /**  Constructor nay nhận vào 3 Controllers thay vì 1 */
    public SalesOrderDetailManagementPanel(
            SalesOrderDetailController controller,
            SalesOrderController orderController,
            ProductController productController) {

        this.controller = controller;
        this.orderController = orderController;
        this.productController = productController;

        initComponents();
        loadOrders();   // Kéo dữ liệu thực
        loadProducts(); // Kéo dữ liệu thực
        loadDetailTable();
    }

    private void initComponents(){
        setLayout(new BorderLayout());
        setBackground(COLOR_BG);
        setBorder(new EmptyBorder(20,30,20,30));

        JLabel lblHeader = new JLabel("QUẢN LÝ CHI TIẾT ĐƠN BÁN");
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblHeader.setForeground(new Color(15,24,36));
        lblHeader.setBorder(new EmptyBorder(0,0,20,0));
        add(lblHeader,BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(0,20));
        centerPanel.setBackground(COLOR_BG);
        add(centerPanel,BorderLayout.CENTER);

        JPanel topPanel = new JPanel(new BorderLayout(0,20));
        topPanel.setBackground(COLOR_BG);
        topPanel.add(buildFormPanel(),BorderLayout.NORTH);
        topPanel.add(buildActionPanel(),BorderLayout.CENTER);

        centerPanel.add(topPanel,BorderLayout.NORTH);
        centerPanel.add(buildTablePanel(),BorderLayout.CENTER);
    }

    /**  Hàm load dữ liệu thực tế từ Database */
    private void loadOrders() {
        cboOrderId.removeAllItems();
        List<SalesOrder> orders = orderController.getAll();
        for (SalesOrder o : orders) {
            // Lấy chính xác hàm toString của SalesOrder để đồng bộ hiển thị
            cboOrderId.addItem(new OrderItem(o.getId(), o.toString()));
        }
    }

    private void loadProducts() {
        cboProductId.removeAllItems();
        List<Vehicles> products = productController.getAllProducts();
        for (Vehicles v : products) {
            // Lấy chính xác hàm toString của Vehicles
            cboProductId.addItem(new ProductItem(v.getId(), v.toString()));
        }
    }

    private JPanel buildFormPanel(){
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(COLOR_BG);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10,10,10,10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtId = createField(false);
        txtId.setBackground(new Color(233,236,239));

        cboOrderId = createModernComboBox();
        cboProductId = createModernComboBox();

        txtQuantity = createField(true);
        txtUnitPrice = createField(true);
        txtLineTotal = createField(false);

        gbc.gridx=0; gbc.gridy=0;
        formPanel.add(createLabel("ID"),gbc);
        gbc.gridx=1;
        formPanel.add(txtId,gbc);

        gbc.gridx=2;
        formPanel.add(createLabel("Đơn hàng"),gbc);
        gbc.gridx=3;
        formPanel.add(cboOrderId,gbc);

        gbc.gridx=0; gbc.gridy=1;
        formPanel.add(createLabel("Sản phẩm"),gbc);
        gbc.gridx=1;
        formPanel.add(cboProductId,gbc);

        gbc.gridx=2;
        formPanel.add(createLabel("Số lượng"),gbc);
        gbc.gridx=3;
        formPanel.add(txtQuantity,gbc);

        gbc.gridx=0; gbc.gridy=2;
        formPanel.add(createLabel("Đơn giá"),gbc);
        gbc.gridx=1;
        formPanel.add(txtUnitPrice,gbc);

        gbc.gridx=2;
        formPanel.add(createLabel("Thành tiền"),gbc);
        gbc.gridx=3;
        formPanel.add(txtLineTotal,gbc);

        JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
        wrapper.setBackground(COLOR_BG);
        wrapper.add(formPanel);

        return wrapper;
    }

    private JPanel buildActionPanel(){
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel,BoxLayout.X_AXIS));
        panel.setBackground(COLOR_BG);

        JButton btnAdd = createButton("+ Thêm",BTN_BLUE_BG,Color.WHITE,BTN_BLUE_BG);
        JButton btnUpdate = createButton("Cập nhật",BTN_GRAY_BG,new Color(40,70,110),COLOR_BORDER);
        JButton btnDelete = createButton(" - Xóa",BTN_RED_BG,BTN_RED_TEXT,BTN_RED_BORDER);
        JButton btnExport = createButton("Xuất PDF",BTN_GRAY_BG,new Color(40,70,110),COLOR_BORDER);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT,10,0));
        searchPanel.setBackground(COLOR_BG);

        txtSearch = createField(true);
        txtSearch.setPreferredSize(new Dimension(250,36));

        JButton btnSearch = createButton("Tìm", BTN_BLUE_BG, Color.WHITE, BTN_BLUE_BG);
        JButton btnRefresh = createButton("Làm mới",BTN_GRAY_BG,new Color(40,70,110),COLOR_BORDER);

        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);
        searchPanel.add(btnRefresh);

        panel.add(btnAdd);
        panel.add(Box.createRigidArea(new Dimension(10,0)));
        panel.add(btnUpdate);
        panel.add(Box.createRigidArea(new Dimension(10,0)));
        panel.add(btnDelete);
        panel.add(Box.createRigidArea(new Dimension(10,0)));
        panel.add(btnExport);

        panel.add(Box.createHorizontalGlue());
        panel.add(searchPanel);

        btnAdd.addActionListener(e->addDetail());
        btnUpdate.addActionListener(e->updateDetail());
        btnDelete.addActionListener(e->deleteDetail());
        btnSearch.addActionListener(e->searchDetails());
        txtSearch.addActionListener(e->searchDetails());
        btnRefresh.addActionListener(e->{clearForm(); loadDetailTable();});
        btnExport.addActionListener(e->exportInvoice());

        return panel;
    }

    private JScrollPane buildTablePanel(){
        String[] cols = {"ID","Đơn hàng","Sản phẩm","Số lượng","Đơn giá","Thành tiền"};

        tableModel = new DefaultTableModel(cols,0){
            public boolean isCellEditable(int r,int c){return false;}
        };

        tblDetails = new JTable(tableModel);
        tblDetails.setRowHeight(40);
        tblDetails.setFont(new Font("Segoe UI",Font.PLAIN,13));
        tblDetails.setShowGrid(false);

        JTableHeader header = tblDetails.getTableHeader();
        header.setFont(new Font("Segoe UI",Font.BOLD,13));
        header.setBackground(TABLE_HEADER_BG);
        header.setBorder(BorderFactory.createMatteBorder(1,0,1,0,COLOR_BORDER));

        tblDetails.setDefaultRenderer(Object.class,new DefaultTableCellRenderer(){
            public Component getTableCellRendererComponent(JTable table,Object value,boolean isSelected,boolean hasFocus,int row,int col){
                Component c = super.getTableCellRendererComponent(table,value,isSelected,hasFocus,row,col);
                if(isSelected){
                    c.setBackground(new Color(0,120,215));
                    c.setForeground(Color.WHITE);
                }else{
                    c.setBackground(row%2==0?COLOR_BG:TABLE_STRIPE_BG);
                    c.setForeground(Color.BLACK);
                }
                setBorder(new EmptyBorder(0,10,0,10));
                return c;
            }
        });

        tblDetails.getSelectionModel().addListSelectionListener(e->{
            if(!e.getValueIsAdjusting() && tblDetails.getSelectedRow()!=-1){
                fillFormFromSelectedRow();
            }
        });

        JScrollPane sp = new JScrollPane(tblDetails);
        sp.setBorder(BorderFactory.createEmptyBorder());
        return sp;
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

        f.setBorder(new CompoundBorder(
                new LineBorder(COLOR_BORDER,1,true),
                new EmptyBorder(8,12,8,12)
        ));

        f.addFocusListener(new java.awt.event.FocusAdapter(){
            public void focusGained(java.awt.event.FocusEvent e){
                f.setBorder(new CompoundBorder(
                        new LineBorder(new Color(0,120,215),2,true),
                        new EmptyBorder(7,11,7,11)
                ));
            }
            public void focusLost(java.awt.event.FocusEvent e){
                f.setBorder(new CompoundBorder(
                        new LineBorder(COLOR_BORDER,1,true),
                        new EmptyBorder(8,12,8,12)
                ));
            }
        });

        return f;
    }

    private <T> JComboBox<T> createModernComboBox() {
        JComboBox<T> cb = new JComboBox<>();
        cb.setPreferredSize(new Dimension(220, 36));
        cb.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cb.setBackground(Color.WHITE);
        cb.setBorder(new CompoundBorder(
                new LineBorder(COLOR_BORDER, 1, true),
                new EmptyBorder(4, 8, 4, 8)
        ));
        return cb;
    }

    private JButton createButton(String text, Color bg, Color fg, Color border){
        JButton btn = new JButton(text){
            @Override
            protected void paintComponent(Graphics g){
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                if(getModel().isPressed()){
                    g2.setColor(bg.darker());
                } else if(getModel().isRollover()){
                    g2.setColor(bg.brighter());
                } else {
                    g2.setColor(bg);
                }

                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();

                setForeground(fg);
                super.paintComponent(g);
            }
        };

        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setBorder(new EmptyBorder(10, 18, 10, 18));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return btn;
    }

    private void loadDetailTable(){
        renderTable(controller.getAll());
    }

    private void renderTable(List<SalesOrderDetail> list){
        tableModel.setRowCount(0);
        for(SalesOrderDetail d:list){
            tableModel.addRow(new Object[]{
                    d.getId(), d.getOrder(), d.getVehicles(),
                    d.getQuantity(), d.getUnitPrice(), d.getLineTotal()
            });
        }
    }

    private void addDetail(){
        try{
            OrderItem selectedOrder = (OrderItem) cboOrderId.getSelectedItem();
            if (selectedOrder == null) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn Đơn hàng!");
                return;
            }

            ProductItem selectedProduct = (ProductItem) cboProductId.getSelectedItem();
            if (selectedProduct == null) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn Sản phẩm!");
                return;
            }

            controller.add(
                    selectedOrder.getId(),
                    selectedProduct.getId(),
                    Integer.parseInt(txtQuantity.getText().trim()),
                    new BigDecimal(txtUnitPrice.getText().trim())
            );
            JOptionPane.showMessageDialog(this,"Thêm thành công!");
            clearForm(); loadDetailTable();
        }catch(NumberFormatException ex){
            JOptionPane.showMessageDialog(this, "Lỗi nhập liệu: Số lượng và Đơn giá phải là số hợp lệ!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }catch(Exception ex){
            JOptionPane.showMessageDialog(this,ex.getMessage());
        }
    }

    private void updateDetail(){
        try{
            if(selectedDetailId==null){
                JOptionPane.showMessageDialog(this, "Vui lòng chọn dòng để cập nhật!");
                return;
            }

            controller.update(selectedDetailId,
                    Integer.parseInt(txtQuantity.getText().trim()),
                    new BigDecimal(txtUnitPrice.getText().trim()));
            JOptionPane.showMessageDialog(this,"Cập nhật thành công!");
            clearForm(); loadDetailTable();
        }catch(NumberFormatException ex){
            JOptionPane.showMessageDialog(this, "Lỗi nhập liệu: Số lượng và Đơn giá phải là số hợp lệ!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }catch(Exception ex){
            JOptionPane.showMessageDialog(this,ex.getMessage());
        }
    }

    private void deleteDetail(){
        try{
            if(selectedDetailId==null){return;}
            int confirm = JOptionPane.showConfirmDialog(this,"Bạn có chắc muốn xóa?","Xác nhận",JOptionPane.YES_NO_OPTION);
            if(confirm==JOptionPane.YES_OPTION){
                controller.delete(selectedDetailId);
                clearForm(); loadDetailTable();
            }
        }catch(Exception ex){
            JOptionPane.showMessageDialog(this,ex.getMessage());
        }
    }

    private void searchDetails(){
        String keyword = txtSearch.getText().toLowerCase();
        List<SalesOrderDetail> list = controller.getAll().stream()
                .filter(d -> keyword.isEmpty()
                        || d.getOrder().toString().toLowerCase().contains(keyword))
                .toList();
        renderTable(list);
    }

    private void fillFormFromSelectedRow(){
        int r = tblDetails.getSelectedRow();
        if(r==-1) return;

        selectedDetailId = Long.valueOf(tblDetails.getValueAt(r,0).toString());
        txtId.setText(tblDetails.getValueAt(r,0).toString());

        // Match thông tin Đơn hàng dựa trên giá trị text
        String orderStr = tblDetails.getValueAt(r, 1) != null ? tblDetails.getValueAt(r, 1).toString() : "";
        for (int i = 0; i < cboOrderId.getItemCount(); i++) {
            if (cboOrderId.getItemAt(i).toString().equals(orderStr)) {
                cboOrderId.setSelectedIndex(i);
                break;
            }
        }

        // Match thông tin Sản phẩm dựa trên giá trị text
        String productStr = tblDetails.getValueAt(r, 2) != null ? tblDetails.getValueAt(r, 2).toString() : "";
        for (int i = 0; i < cboProductId.getItemCount(); i++) {
            if (cboProductId.getItemAt(i).toString().equals(productStr)) {
                cboProductId.setSelectedIndex(i);
                break;
            }
        }

        txtQuantity.setText(tblDetails.getValueAt(r,3).toString());
        txtUnitPrice.setText(tblDetails.getValueAt(r,4).toString());
        txtLineTotal.setText(tblDetails.getValueAt(r,5).toString());
    }

    private void exportInvoice(){
        try{
            int row = tblDetails.getSelectedRow();
            if(row==-1) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn một dòng để xuất hóa đơn!");
                return;
            }

            String orderCode = tblDetails.getValueAt(row,1).toString();
            List<SalesInvoicePdfExporter.Item> items = new ArrayList<>();

            for(int i=0;i<tblDetails.getRowCount();i++){
                if(orderCode.equals(tblDetails.getValueAt(i,1).toString())){
                    items.add(new SalesInvoicePdfExporter.Item(
                            tblDetails.getValueAt(i,2).toString(),
                            Integer.parseInt(tblDetails.getValueAt(i,3).toString()),
                            Double.parseDouble(tblDetails.getValueAt(i,4).toString())
                    ));
                }
            }

            new File("invoices").mkdirs();
            String path = "invoices/HD-"+orderCode+".pdf";

            SalesInvoicePdfExporter.export(orderCode,
                    new SalesInvoicePdfExporter.Customer("Khách hàng","0",""),
                    items,path);

            Desktop.getDesktop().open(new File(path));

        }catch(Exception e){
            JOptionPane.showMessageDialog(this,e.getMessage());
        }
    }

    private void clearForm(){
        selectedDetailId=null;
        txtId.setText("");

        if(cboOrderId.getItemCount() > 0) cboOrderId.setSelectedIndex(-1);
        if(cboProductId.getItemCount() > 0) cboProductId.setSelectedIndex(-1);

        txtQuantity.setText(""); txtUnitPrice.setText(""); txtLineTotal.setText("");
        txtSearch.setText(""); tblDetails.clearSelection();
    }
}