package com.example.sales.view;

import com.example.sales.controller.CategoryController;
import com.example.sales.model.entity.Category;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class CategoryManagementPanel extends JPanel {

    private final CategoryController categoryController;

    private JTextField txtId;
    private JTextField txtCategoryCode;
    private JTextField txtCategoryName;
    private JTextField txtManufacturer;
    private JTextField txtSearch;

    private JCheckBox chkActive;

    private JTable tblCategories;
    private DefaultTableModel categoryTableModel;

    private Long selectedCategoryId;

    private static final Color COLOR_BG = Color.WHITE;
    private static final Color COLOR_TEXT = new Color(33, 33, 33);
    private static final Color COLOR_BORDER = new Color(200, 204, 209);

    private static final Color BTN_BLUE_BG = new Color(0, 102, 204);
    private static final Color BTN_GRAY_BG = new Color(235, 237, 240);
    private static final Color BTN_RED_BG = new Color(253, 236, 234);
    private static final Color BTN_RED_BORDER = new Color(220, 53, 69);
    private static final Color BTN_RED_TEXT = new Color(220, 53, 69);

    public CategoryManagementPanel(CategoryController categoryController) {
        this.categoryController = categoryController;
        initComponents();
        loadCategoryTable();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(COLOR_BG);
        setBorder(new EmptyBorder(20, 30, 20, 30));

        JLabel lblHeader = new JLabel("QUẢN LÝ DANH MỤC");
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblHeader.setForeground(new Color(15, 24, 36));
        lblHeader.setBorder(new EmptyBorder(0, 0, 20, 0));
        add(lblHeader, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(0, 20));
        centerPanel.setBackground(COLOR_BG);
        add(centerPanel, BorderLayout.CENTER);

        JPanel topContentPanel = new JPanel(new BorderLayout(0, 20));
        topContentPanel.setBackground(COLOR_BG);
        topContentPanel.add(buildFormPanel(), BorderLayout.NORTH);
        topContentPanel.add(buildActionPanel(), BorderLayout.CENTER);

        centerPanel.add(topContentPanel, BorderLayout.NORTH);

        JPanel tableContentPanel = new JPanel(new BorderLayout());
        tableContentPanel.setBackground(COLOR_BG);
        tableContentPanel.add(buildTablePanel(), BorderLayout.CENTER);

        centerPanel.add(tableContentPanel, BorderLayout.CENTER);
    }

    private JPanel buildFormPanel() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(COLOR_BG);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtId = createModernField(false);
        txtId.setBackground(new Color(233, 236, 239));
        txtCategoryCode = createModernField(true);
        txtCategoryName = createModernField(true);
        txtManufacturer = createModernField(true);

        chkActive = new JCheckBox("Kích hoạt");
        chkActive.setSelected(true);
        chkActive.setBackground(COLOR_BG);
        chkActive.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        chkActive.setFocusPainted(false);

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(createLabel("ID:"), gbc);
        gbc.gridx = 1;
        formPanel.add(txtId, gbc);

        gbc.gridx = 2;
        formPanel.add(createLabel("Mã danh mục:"), gbc);
        gbc.gridx = 3;
        formPanel.add(txtCategoryCode, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(createLabel("Tên danh mục:"), gbc);
        gbc.gridx = 1;
        formPanel.add(txtCategoryName, gbc);

        gbc.gridx = 2;
        formPanel.add(createLabel("Nhà sản xuất:"), gbc);
        gbc.gridx = 3;
        formPanel.add(txtManufacturer, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(createLabel("Trạng thái:"), gbc);
        gbc.gridx = 1;
        formPanel.add(chkActive, gbc);

        JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
        wrapper.setBackground(COLOR_BG);
        wrapper.add(formPanel);

        return wrapper;
    }

    private JPanel buildActionPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.X_AXIS));
        panel.setBackground(COLOR_BG);

        JButton btnAdd = createModernButton("+ Thêm", BTN_BLUE_BG, Color.WHITE, BTN_BLUE_BG);
        JButton btnUpdate = createModernButton("Cập nhật", BTN_GRAY_BG, Color.BLACK, COLOR_BORDER);
        JButton btnDelete = createModernButton("- Xóa", BTN_RED_BG, BTN_RED_TEXT, BTN_RED_BORDER);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        searchPanel.setBackground(COLOR_BG);

        txtSearch = createModernField(true);
        txtSearch.setPreferredSize(new Dimension(280, 36));

        JLabel icon = new JLabel("🔍");

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(COLOR_BG);
        wrapper.add(icon, BorderLayout.WEST);
        wrapper.add(txtSearch, BorderLayout.CENTER);
        wrapper.setBorder(new CompoundBorder(
                new LineBorder(COLOR_BORDER, 1, true),
                new EmptyBorder(0, 8, 0, 0)
        ));
        txtSearch.setBorder(new EmptyBorder(5,5,5,5));

        JButton btnSearch = createModernButton("Tìm", BTN_BLUE_BG, Color.WHITE, BTN_BLUE_BG);
        JButton btnRefresh = createModernButton("Làm mới", BTN_GRAY_BG, Color.BLACK, COLOR_BORDER);

        searchPanel.add(wrapper);
        searchPanel.add(btnSearch);
        searchPanel.add(btnRefresh);

        panel.add(btnAdd);
        panel.add(Box.createRigidArea(new Dimension(10,0)));
        panel.add(btnUpdate);
        panel.add(Box.createRigidArea(new Dimension(10,0)));
        panel.add(btnDelete);
        panel.add(Box.createHorizontalGlue());
        panel.add(searchPanel);

        btnAdd.addActionListener(e -> createCategory());
        btnUpdate.addActionListener(e -> updateCategory());
        btnDelete.addActionListener(e -> deleteCategory());
        btnSearch.addActionListener(e -> searchCategories());
        btnRefresh.addActionListener(e -> {
            clearForm();
            loadCategoryTable();
        });

        return panel;
    }

    private JScrollPane buildTablePanel() {
        String[] columns = {"ID", "Mã", "Tên", "Nhà SX", "Active"};

        categoryTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        tblCategories = new JTable(categoryTableModel);
        tblCategories.setRowHeight(40);
        tblCategories.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tblCategories.setShowGrid(false);
        tblCategories.setIntercellSpacing(new Dimension(0, 0));

        JTableHeader header = tblCategories.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(new Color(245, 247, 250));
        header.setForeground(new Color(80, 80, 80));
        header.setReorderingAllowed(false);
        header.setBorder(BorderFactory.createMatteBorder(1, 0, 1, 0, new Color(220, 225, 230)));

        tblCategories.setDefaultRenderer(Object.class, new DefaultTableCellRenderer(){
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int col){
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
                if(isSelected){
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

        // ĐĂNG KÝ SỰ KIỆN CLICK CHỌN DÒNG
        tblCategories.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                fillFormFromSelectedRow();
            }
        });

        JScrollPane sp = new JScrollPane(tblCategories);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(Color.WHITE);

        return sp;
    }

    private JLabel createLabel(String t){
        JLabel l = new JLabel(t);
        l.setFont(new Font("Segoe UI",Font.PLAIN,13));
        l.setForeground(COLOR_TEXT);
        return l;
    }

    private JTextField createModernField(boolean editable){
        JTextField f = new JTextField();
        f.setPreferredSize(new Dimension(250,38));
        f.setFont(new Font("Segoe UI",Font.PLAIN,14));
        f.setEditable(editable);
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

    private JButton createModernButton(String text, Color bg, Color fg, Color border){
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
        btn.setBorder(new EmptyBorder(10,18,10,18));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void loadCategoryTable() {
        renderCategoryTable(categoryController.getAllCategories());
    }

    private void renderCategoryTable(List<Category> list) {
        categoryTableModel.setRowCount(0);
        for (Category c : list) {
            categoryTableModel.addRow(new Object[]{
                    c.getId(),
                    c.getCategoryCode(),
                    c.getCategoryName(),
                    c.getManufacturer(),
                    c.getActive()
            });
        }
    }

    private void createCategory() {
        try {
            categoryController.createCategory(
                    txtCategoryCode.getText(),
                    txtCategoryName.getText(),
                    txtManufacturer.getText(),
                    chkActive.isSelected()
            );
            JOptionPane.showMessageDialog(this,"Thêm thành công");
            clearForm();
            loadCategoryTable();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,e.getMessage());
        }
    }

    private void updateCategory() {
        if(selectedCategoryId == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một danh mục để cập nhật!");
            return;
        }
        try {
            categoryController.updateCategory(
                    selectedCategoryId,
                    txtCategoryCode.getText(),
                    txtCategoryName.getText(),
                    txtManufacturer.getText(),
                    chkActive.isSelected()
            );
            JOptionPane.showMessageDialog(this, "Cập nhật thành công!");
            loadCategoryTable();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Lỗi: " + e.getMessage());
        }
    }

    private void deleteCategory() {
        if(selectedCategoryId == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn một danh mục để xóa!");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Bạn có chắc chắn muốn xóa?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if(confirm == JOptionPane.YES_OPTION) {
            categoryController.deleteCategory(selectedCategoryId);
            clearForm();
            loadCategoryTable();
        }
    }

    private void searchCategories() {
        renderCategoryTable(categoryController.searchCategories(txtSearch.getText()));
    }

    private void fillFormFromSelectedRow() {
        int row = tblCategories.getSelectedRow();
        if (row != -1) {
            selectedCategoryId = (Long) categoryTableModel.getValueAt(row, 0);
            txtId.setText(selectedCategoryId.toString());
            txtCategoryCode.setText(categoryTableModel.getValueAt(row, 1).toString());
            txtCategoryName.setText(categoryTableModel.getValueAt(row, 2).toString());
            txtManufacturer.setText(categoryTableModel.getValueAt(row, 3).toString());
            chkActive.setSelected((Boolean) categoryTableModel.getValueAt(row, 4));
        }
    }

    private void clearForm() {
        selectedCategoryId = null;
        txtId.setText("");
        txtCategoryCode.setText("");
        txtCategoryName.setText("");
        txtManufacturer.setText("");
        txtSearch.setText("");
        chkActive.setSelected(true);
        tblCategories.clearSelection();
    }
}