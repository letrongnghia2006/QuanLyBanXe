package com.example.sales.view;

import com.example.sales.controller.SupplierController;
import com.example.sales.model.entity.Supplier;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.List;

public class SupplierManagementPanel extends JPanel {

    private final SupplierController controller;

    private JTextField txtId, txtSupplierCode, txtSupplierName, txtPhone, txtAddress, txtSearch;
    private JCheckBox chkActive;
    private JTable tblSuppliers;
    private DefaultTableModel tableModel;
    private Long selectedSupplierId;

    // Định nghĩa màu sắc và hằng số giao diện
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

    /** Khởi tạo Panel: Gán controller, dựng giao diện và nạp danh sách nhà cung cấp */
    public SupplierManagementPanel(SupplierController controller) {
        this.controller = controller;
        initComponents();
        loadSupplierTable();
    }

    /** Thiết lập bố cục chính (BorderLayout) và phân bổ các Panel thành phần */
    private void initComponents() {
        setLayout(new BorderLayout(10,10));
        setBackground(COLOR_BG);
        setBorder(new EmptyBorder(20,30,20,30));

        JLabel lblHeader = new JLabel("QUẢN LÝ NHÀ CUNG CẤP");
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

    /** Xây dựng vùng nhập liệu (GridLayout) và thanh công cụ nút bấm */
    private JPanel buildFormPanel() {
        JPanel panel = new JPanel(new BorderLayout(10,10));
        panel.setBackground(COLOR_BG);

        JPanel form = new JPanel(new GridLayout(3,2,10,10));
        form.setBackground(COLOR_BG);

        txtId = createField(false);
        txtId.setBackground(new Color(233,236,239));
        txtSupplierCode = createField(true);
        txtSupplierName = createField(true);
        txtPhone = createField(true);
        txtAddress = createField(true);

        chkActive = new JCheckBox("Active");
        chkActive.setSelected(true);
        chkActive.setBackground(COLOR_BG);
        chkActive.setFocusPainted(false);

        form.add(createLabel("ID")); form.add(txtId);
        form.add(createLabel("Mã NCC")); form.add(txtSupplierCode);
        form.add(createLabel("Tên NCC")); form.add(txtSupplierName);
        form.add(createLabel("Điện thoại")); form.add(txtPhone);
        form.add(createLabel("Địa chỉ")); form.add(txtAddress);
        form.add(createLabel("Trạng thái")); form.add(chkActive);

        panel.add(form, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT,10,5));
        buttonPanel.setBackground(COLOR_BG);

        JButton btnAdd = createButton("Thêm", BTN_BLUE_BG, Color.WHITE, BTN_BLUE_BG);
        JButton btnUpdate = createButton("Cập nhật", BTN_GRAY_BG, new Color(40,70,110), COLOR_BORDER);
        JButton btnDelete = createButton("Xóa", BTN_RED_BG, BTN_RED_TEXT, BTN_RED_BORDER);

        txtSearch = createField(true);
        txtSearch.setPreferredSize(new Dimension(220,36));

        JButton btnSearch = createButton("Tìm", BTN_BLUE_BG, Color.WHITE, BTN_BLUE_BG);
        JButton btnRefresh = createButton("Làm mới", BTN_GRAY_BG, new Color(40,70,110), COLOR_BORDER);

        btnAdd.addActionListener(e -> addSupplier());
        btnUpdate.addActionListener(e -> updateSupplier());
        btnDelete.addActionListener(e -> deleteSupplier());
        btnSearch.addActionListener(e -> searchSuppliers());
        txtSearch.addActionListener(e -> searchSuppliers());
        btnRefresh.addActionListener(e -> { clearForm(); loadSupplierTable(); });

        buttonPanel.add(btnAdd); buttonPanel.add(btnUpdate); buttonPanel.add(btnDelete);
        buttonPanel.add(Box.createHorizontalStrut(20));
        buttonPanel.add(txtSearch); buttonPanel.add(btnSearch); buttonPanel.add(btnRefresh);

        panel.add(buttonPanel, BorderLayout.SOUTH);
        return panel;
    }

    /** Cấu hình bảng hiển thị dữ liệu: Renderer màu xen kẽ và lắng nghe chọn dòng */
    private JScrollPane buildTablePanel() {
        String[] columns = {"ID","Mã NCC","Tên NCC","Điện thoại","Địa chỉ","Active"};
        tableModel = new DefaultTableModel(columns,0){
            @Override public boolean isCellEditable(int row,int col){ return false; }
        };

        tblSuppliers = new JTable(tableModel);
        tblSuppliers.setRowHeight(40);
        tblSuppliers.setFont(new Font("Segoe UI",Font.PLAIN,13));
        tblSuppliers.setShowGrid(false);

        JTableHeader header = tblSuppliers.getTableHeader();
        header.setFont(new Font("Segoe UI",Font.BOLD,13));
        header.setBackground(TABLE_HEADER_BG);
        header.setBorder(BorderFactory.createMatteBorder(1,0,1,0,COLOR_BORDER));

        tblSuppliers.setDefaultRenderer(Object.class,new DefaultTableCellRenderer(){
            public Component getTableCellRendererComponent(JTable table,Object value,boolean isSelected,boolean hasFocus,int row,int col){
                Component c = super.getTableCellRendererComponent(table,value,isSelected,hasFocus,row,col);
                c.setBackground(isSelected ? new Color(0,120,215) : (row%2==0?COLOR_BG:TABLE_STRIPE_BG));
                c.setForeground(isSelected ? Color.WHITE : Color.BLACK);
                return c;
            }
        });

        tblSuppliers.getSelectionModel().addListSelectionListener(e -> {
            if(!e.getValueIsAdjusting() && tblSuppliers.getSelectedRow()!=-1) fillFormFromSelectedRow();
        });

        return new JScrollPane(tblSuppliers);
    }

    /** Tạo Label tiêu chuẩn cho giao diện */
    private JLabel createLabel(String t){
        JLabel lb = new JLabel(t);
        lb.setFont(new Font("Segoe UI",Font.PLAIN,13));
        lb.setForeground(COLOR_TEXT);
        return lb;
    }

    /** Tạo TextField hiện đại: Thiết kế bo góc và hiệu ứng thay đổi màu khi focus */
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

    /** Vẽ nút bấm tùy chỉnh: Sử dụng Graphics2D để bo góc và xử lý hiệu ứng Hover/Pressed */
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

    /** Gọi Controller lấy toàn bộ danh sách nhà cung cấp */
    private void loadSupplierTable(){
        renderTable(controller.getAllSuppliers());
    }

    /** Cập nhật nội dung bảng hiển thị từ danh sách Entity cung cấp */
    private void renderTable(List<Supplier> suppliers){
        tableModel.setRowCount(0);
        for(Supplier s: suppliers){
            tableModel.addRow(new Object[]{s.getId(), s.getSupplierCode(), s.getSupplierName(), s.getPhone(), s.getAddress(), s.getActive()});
        }
    }

    /** Thu thập dữ liệu từ Form và gọi Controller để thêm mới nhà cung cấp */
    private void addSupplier(){
        try{
            controller.createSupplier(txtSupplierCode.getText(), txtSupplierName.getText(), txtPhone.getText(), txtAddress.getText(), chkActive.isSelected());
            JOptionPane.showMessageDialog(this,"Thêm nhà cung cấp thành công!");
            clearForm(); loadSupplierTable();
        }catch(Exception ex){
            JOptionPane.showMessageDialog(this,ex.getMessage(),"Lỗi thêm",JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Cập nhật thông tin bản ghi nhà cung cấp đang được chọn */
    private void updateSupplier(){
        try{
            if(selectedSupplierId==null){
                JOptionPane.showMessageDialog(this,"Vui lòng chọn nhà cung cấp để cập nhật.");
                return;
            }
            controller.updateSupplier(selectedSupplierId, txtSupplierCode.getText(), txtSupplierName.getText(), txtPhone.getText(), txtAddress.getText(), chkActive.isSelected());
            JOptionPane.showMessageDialog(this,"Cập nhật thành công!");
            clearForm(); loadSupplierTable();
        }catch(Exception ex){
            JOptionPane.showMessageDialog(this,ex.getMessage(),"Lỗi cập nhật",JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Xóa nhà cung cấp đang chọn khỏi hệ thống sau khi xác nhận */
    private void deleteSupplier(){
        try{
            if(selectedSupplierId==null){
                JOptionPane.showMessageDialog(this,"Vui lòng chọn nhà cung cấp để xóa.");
                return;
            }
            if(JOptionPane.showConfirmDialog(this,"Bạn có chắc muốn xóa nhà cung cấp?","Xác nhận",JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION){
                controller.deleteSupplier(selectedSupplierId);
                JOptionPane.showMessageDialog(this,"Xóa thành công!");
                clearForm(); loadSupplierTable();
            }
        }catch(Exception ex){
            JOptionPane.showMessageDialog(this,ex.getMessage(),"Lỗi xóa",JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Tìm kiếm nhà cung cấp theo từ khóa thông qua Controller */
    private void searchSuppliers() {
        renderTable(controller.searchSuppliers(txtSearch.getText()));
    }

    /** Điền thông tin từ dòng bảng đang chọn ngược lại các ô nhập liệu của Form */
    private void fillFormFromSelectedRow(){
        int row = tblSuppliers.getSelectedRow();
        if(row==-1) return;
        selectedSupplierId = Long.valueOf(tblSuppliers.getValueAt(row,0).toString());
        txtId.setText(tblSuppliers.getValueAt(row,0).toString());
        txtSupplierCode.setText(tblSuppliers.getValueAt(row,1).toString());
        txtSupplierName.setText(tblSuppliers.getValueAt(row,2).toString());
        txtPhone.setText(tblSuppliers.getValueAt(row,3)!=null ? tblSuppliers.getValueAt(row,3).toString() : "");
        txtAddress.setText(tblSuppliers.getValueAt(row,4)!=null ? tblSuppliers.getValueAt(row,4).toString() : "");
        chkActive.setSelected(Boolean.parseBoolean(tblSuppliers.getValueAt(row,5).toString()));
    }

    /** Làm mới toàn bộ Form nhập liệu và hủy trạng thái chọn dòng trong bảng */
    private void clearForm(){
        selectedSupplierId=null;
        txtId.setText(""); txtSupplierCode.setText(""); txtSupplierName.setText("");
        txtPhone.setText(""); txtAddress.setText(""); txtSearch.setText("");
        chkActive.setSelected(true);
        tblSuppliers.clearSelection();
    }
}