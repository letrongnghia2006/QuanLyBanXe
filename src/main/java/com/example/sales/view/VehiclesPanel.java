package com.example.sales.view;

import com.example.sales.controller.CategoryController;
import com.example.sales.controller.ProductController;
import com.example.sales.model.entity.Category;
import com.example.sales.model.entity.Vehicles;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

public class VehiclesPanel extends JPanel {

    private final ProductController controller;

    // Thêm CategoryController để lấy dữ liệu danh mục từ DB
    private final CategoryController categoryController;

    private JTextField txtId;
    private JTextField txtSku;
    private JTextField txtProductName;

    private JComboBox<CategoryItem> cboCategoryId;

    private JTextField txtColor;
    private JTextField txtPrice;
    private JTextField txtStockQty;
    private JCheckBox chkActive;
    private JTextField txtSearch;

    private JTable tblProducts;
    private DefaultTableModel tableModel;
    private Long selectedProductId;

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

    private static class CategoryItem {
        private Long id;
        private String display;

        public CategoryItem(Long id, String display) {
            this.id = id;
            this.display = display;
        }

        public Long getId() { return id; }

        @Override
        public String toString() { return display; }
    }

    // Thêm CategoryController vào Constructor
    public VehiclesPanel(ProductController controller, CategoryController categoryController) {
        this.controller = controller;
        this.categoryController = categoryController;
        initComponents();
        loadCategories(); // Gọi hàm tải dữ liệu thật cho ComboBox
        loadTable();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10,10));
        setBackground(COLOR_BG);
        setBorder(new EmptyBorder(20,30,20,30));

        JLabel lblHeader = new JLabel("QUẢN LÝ XE");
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

    //  Load dữ liệu thật từ Database
    private void loadCategories() {
        cboCategoryId.removeAllItems();
        // Lấy danh sách danh mục (Lưu ý: Nếu hàm của bạn tên khác như getAllCategories() thì hãy đổi lại cho đúng nhé)
        for (Category c : categoryController.getAllCategories()) {
            cboCategoryId.addItem(new CategoryItem(c.getId(), c.toString()));
        }
    }

    private JPanel buildFormPanel() {
        JPanel panel = new JPanel(new BorderLayout(10,10));
        panel.setBackground(COLOR_BG);

        JPanel form = new JPanel(new GridLayout(5,2,10,10));
        form.setBackground(COLOR_BG);

        txtId = createField(false);
        txtId.setBackground(new Color(233,236,239));
        txtSku = createField(true);
        txtProductName = createField(true);

        cboCategoryId = createComboBox();

        txtColor = createField(true);
        txtPrice = createField(true);
        txtStockQty = createField(true);

        chkActive = new JCheckBox("Active");
        chkActive.setSelected(true);
        chkActive.setBackground(COLOR_BG);
        chkActive.setFocusPainted(false);

        form.add(createLabel("ID")); form.add(txtId);
        form.add(createLabel("SKU")); form.add(txtSku);
        form.add(createLabel("Tên sản phẩm")); form.add(txtProductName);
        form.add(createLabel("Category ID")); form.add(cboCategoryId);
        form.add(createLabel("Màu")); form.add(txtColor);
        form.add(createLabel("Giá")); form.add(txtPrice);
        form.add(createLabel("Số lượng")); form.add(txtStockQty);
        form.add(createLabel("Trạng thái")); form.add(chkActive);

        panel.add(form, BorderLayout.NORTH);

        JPanel actionPanel = new JPanel();
        actionPanel.setLayout(new BoxLayout(actionPanel, BoxLayout.X_AXIS));
        actionPanel.setBackground(COLOR_BG);

        JButton btnAdd = createButton("Thêm", BTN_BLUE_BG, Color.WHITE, BTN_BLUE_BG);
        JButton btnUpdate = createButton("Cập nhật", BTN_GRAY_BG, new Color(40,70,110), COLOR_BORDER);
        JButton btnDelete = createButton("Xóa", BTN_RED_BG, BTN_RED_TEXT, BTN_RED_BORDER);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT,10,0));
        searchPanel.setBackground(COLOR_BG);

        txtSearch = createField(true);
        txtSearch.setPreferredSize(new Dimension(250,36));

        JLabel icon = new JLabel("🔍");

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(COLOR_BG);
        wrapper.add(icon, BorderLayout.WEST);
        wrapper.add(txtSearch, BorderLayout.CENTER);
        wrapper.setBorder(new CompoundBorder(
                new LineBorder(COLOR_BORDER,1,true),
                new EmptyBorder(0,8,0,0)
        ));
        txtSearch.setBorder(new EmptyBorder(5,5,5,5));

        JButton btnSearch = createButton("Tìm", BTN_BLUE_BG, Color.WHITE, BTN_BLUE_BG);
        JButton btnRefresh = createButton("Làm mới", BTN_GRAY_BG, new Color(40,70,110), COLOR_BORDER);

        searchPanel.add(wrapper);
        searchPanel.add(btnSearch);
        searchPanel.add(btnRefresh);

        actionPanel.add(btnAdd);
        actionPanel.add(Box.createRigidArea(new Dimension(10,0)));
        actionPanel.add(btnUpdate);
        actionPanel.add(Box.createRigidArea(new Dimension(10,0)));
        actionPanel.add(btnDelete);
        actionPanel.add(Box.createHorizontalGlue());
        actionPanel.add(searchPanel);

        btnAdd.addActionListener(e -> addProduct());
        btnUpdate.addActionListener(e -> updateProduct());
        btnDelete.addActionListener(e -> deleteProduct());
        btnSearch.addActionListener(e -> searchProducts());
        btnRefresh.addActionListener(e -> { clearForm(); loadTable(); });

        panel.add(actionPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JScrollPane buildTablePanel() {
        String[] columns = {"ID","SKU","Tên SP","Category ID","Màu","Giá","Số lượng","Active"};

        tableModel = new DefaultTableModel(columns,0){
            @Override public boolean isCellEditable(int row,int col){ return false; }
        };

        tblProducts = new JTable(tableModel);
        tblProducts.setRowHeight(40);
        tblProducts.setFont(new Font("Segoe UI",Font.PLAIN,13));
        tblProducts.setShowGrid(false);

        JTableHeader header = tblProducts.getTableHeader();
        header.setFont(new Font("Segoe UI",Font.BOLD,13));
        header.setBackground(TABLE_HEADER_BG);
        header.setBorder(BorderFactory.createMatteBorder(1,0,1,0,COLOR_BORDER));

        tblProducts.setDefaultRenderer(Object.class,new DefaultTableCellRenderer(){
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

        tblProducts.getSelectionModel().addListSelectionListener(e -> {
            if(!e.getValueIsAdjusting() && tblProducts.getSelectedRow()!=-1){
                fillFormFromSelectedRow();
            }
        });

        JScrollPane sp = new JScrollPane(tblProducts);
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

    private JComboBox<CategoryItem> createComboBox() {
        JComboBox<CategoryItem> cb = new JComboBox<>();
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

    private void loadTable(){
        List<Vehicles> products = controller.getAllProducts();
        renderTable(products);
    }

    private void renderTable(List<Vehicles> products){
        tableModel.setRowCount(0);
        for(Vehicles v: products){
            tableModel.addRow(new Object[]{
                    v.getId(), v.getSku(), v.getProductName(), v.getCategory(),
                    v.getColor(), v.getPrice(), v.getStockQty(), v.getActive()
            });
        }
    }

    private void addProduct() {
        try {
            CategoryItem selectedCat = (CategoryItem) cboCategoryId.getSelectedItem();
            if (selectedCat == null) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn Category!");
                return;
            }
            Long categoryId = selectedCat.getId();

            BigDecimal price = BigDecimal.ZERO;
            int stockQty = 0;

            try {
                price = new BigDecimal(txtPrice.getText().trim());
                stockQty = Integer.parseInt(txtStockQty.getText().trim());
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this,
                        "Lỗi nhập liệu: Giá và Số lượng phải là định dạng số!",
                        "Lỗi định dạng",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            controller.createProduct(
                    txtSku.getText().trim(),
                    txtProductName.getText().trim(),
                    categoryId,
                    txtColor.getText().trim(),
                    price,
                    stockQty,
                    chkActive.isSelected()
            );
            JOptionPane.showMessageDialog(this, "Thêm sản phẩm thành công!");
            clearForm();
            loadTable();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi thêm", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateProduct() {
        try {
            if (selectedProductId == null) {
                JOptionPane.showMessageDialog(this, "Chọn sản phẩm để cập nhật.");
                return;
            }

            CategoryItem selectedCat = (CategoryItem) cboCategoryId.getSelectedItem();
            if (selectedCat == null) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn Category!");
                return;
            }
            Long categoryId = selectedCat.getId();

            BigDecimal price = BigDecimal.ZERO;
            int stockQty = 0;

            try {
                price = new BigDecimal(txtPrice.getText().trim());
                stockQty = Integer.parseInt(txtStockQty.getText().trim());
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this,
                        "Lỗi nhập liệu: Giá và Số lượng phải là con số!",
                        "Lỗi định dạng",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            controller.updateProduct(
                    selectedProductId,
                    txtSku.getText().trim(),
                    txtProductName.getText().trim(),
                    categoryId,
                    txtColor.getText().trim(),
                    price,
                    stockQty,
                    chkActive.isSelected()
            );
            JOptionPane.showMessageDialog(this, "Cập nhật thành công!");
            clearForm();
            loadTable();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi cập nhật", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteProduct(){
        try{
            if(selectedProductId==null){
                JOptionPane.showMessageDialog(this,"Chọn sản phẩm để xóa.");
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(this,"Bạn có chắc xóa sản phẩm?","Xác nhận",JOptionPane.YES_NO_OPTION);
            if(confirm==JOptionPane.YES_OPTION){
                controller.deleteProduct(selectedProductId);
                JOptionPane.showMessageDialog(this,"Xóa thành công!");
                clearForm(); loadTable();
            }
        }catch(Exception ex){
            JOptionPane.showMessageDialog(this,ex.getMessage(),"Lỗi xóa",JOptionPane.ERROR_MESSAGE);
        }
    }

    private void searchProducts() {
        String keyword = txtSearch.getText().trim().toLowerCase();

        List<Vehicles> products = controller.getAllProducts().stream()
                .filter(p -> keyword.isEmpty()
                        || (p.getSku() != null && p.getSku().toLowerCase().contains(keyword))
                        || (p.getProductName() != null && p.getProductName().toLowerCase().contains(keyword))
                )
                .toList();

        renderTable(products);
    }

    private void fillFormFromSelectedRow(){
        int row = tblProducts.getSelectedRow();
        if(row==-1) return;
        selectedProductId = Long.valueOf(tblProducts.getValueAt(row,0).toString());
        txtId.setText(tblProducts.getValueAt(row,0).toString());
        txtSku.setText(tblProducts.getValueAt(row,1).toString());
        txtProductName.setText(tblProducts.getValueAt(row,2).toString());

        String categoryStr = tblProducts.getValueAt(row,3) != null ? tblProducts.getValueAt(row,3).toString() : "";
        for(int i = 0; i < cboCategoryId.getItemCount(); i++) {
            if(cboCategoryId.getItemAt(i).toString().equals(categoryStr)) {
                cboCategoryId.setSelectedIndex(i);
                break;
            }
        }

        txtColor.setText(tblProducts.getValueAt(row,4)!=null?tblProducts.getValueAt(row,4).toString():"");
        txtPrice.setText(tblProducts.getValueAt(row,5)!=null?tblProducts.getValueAt(row,5).toString():"0");
        txtStockQty.setText(tblProducts.getValueAt(row,6)!=null?tblProducts.getValueAt(row,6).toString():"0");
        chkActive.setSelected(Boolean.parseBoolean(tblProducts.getValueAt(row,7).toString()));
    }

    private void clearForm(){
        selectedProductId=null;
        txtId.setText(""); txtSku.setText(""); txtProductName.setText("");

        if(cboCategoryId.getItemCount() > 0) cboCategoryId.setSelectedIndex(0);

        txtColor.setText(""); txtPrice.setText("");
        txtStockQty.setText(""); txtSearch.setText(""); chkActive.setSelected(true);
        tblProducts.clearSelection();
    }
}