package com.example.sales.view;

import com.example.sales.controller.WarrantyController;
import com.example.sales.model.entity.Warranty;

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

public class WarrantyPanel extends JPanel {

    private final WarrantyController controller;

    private JTextField txtId;
    private JTextField txtProductId;
    private JTextField txtOrderId;
    private JTextField txtSerialNumber;
    private JTextField txtDuration;
    private JTextField txtActivatedDate;
    private JTextField txtSearch;

    private JTable tblWarranties;
    private DefaultTableModel tableModel;
    private Long selectedWarrantyId;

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

    public WarrantyPanel(WarrantyController controller){
        this.controller = controller;
        initComponents();
        loadTable();
    }

    private void initComponents(){
        setLayout(new BorderLayout(10,10));
        setBackground(COLOR_BG);
        setBorder(new EmptyBorder(20,30,20,30));

        JLabel lblHeader = new JLabel("QUẢN LÝ BẢO HÀNH");
        lblHeader.setFont(new Font("Segoe UI",Font.BOLD,18));
        lblHeader.setForeground(new Color(15,24,36));
        lblHeader.setBorder(new EmptyBorder(0,0,20,0));
        add(lblHeader, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0,20));
        center.setBackground(COLOR_BG);
        add(center, BorderLayout.CENTER);

        center.add(buildFormPanel(), BorderLayout.NORTH);
        center.add(buildTablePanel(), BorderLayout.CENTER);
    }

    private JPanel buildFormPanel(){
        JPanel panel = new JPanel(new BorderLayout(10,10));
        panel.setBackground(COLOR_BG);

        JPanel form = new JPanel(new GridLayout(4,2,10,10));
        form.setBackground(COLOR_BG);

        txtId = createField(false);
        txtId.setBackground(new Color(233,236,239));
        txtProductId = createField(true);
        txtOrderId = createField(true);
        txtSerialNumber = createField(true);
        txtDuration = createField(true);
        txtActivatedDate = createField(true);
        txtSearch = createField(true);

        form.add(createLabel("ID")); form.add(txtId);
        form.add(createLabel("Product ID")); form.add(txtProductId);
        form.add(createLabel("Order ID")); form.add(txtOrderId);
        form.add(createLabel("Serial Number")); form.add(txtSerialNumber);
        form.add(createLabel("Duration (months)")); form.add(txtDuration);
        form.add(createLabel("Activated Date")); form.add(txtActivatedDate);
        form.add(createLabel("Tìm kiếm")); form.add(txtSearch);

        panel.add(form, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT,10,5));
        buttonPanel.setBackground(COLOR_BG);

        JButton btnAdd = createButton("Thêm", BTN_BLUE_BG, Color.WHITE, BTN_BLUE_BG);
        JButton btnUpdate = createButton("Cập nhật", BTN_GRAY_BG, new Color(40,70,110), COLOR_BORDER);
        JButton btnDelete = createButton("Xóa", BTN_RED_BG, BTN_RED_TEXT, BTN_RED_BORDER);
        JButton btnSearch = createButton("Tìm", BTN_BLUE_BG, Color.WHITE, BTN_BLUE_BG);
        JButton btnRefresh = createButton("Làm mới", BTN_GRAY_BG, new Color(40,70,110), COLOR_BORDER);

        btnAdd.addActionListener(e->addWarranty());
        btnUpdate.addActionListener(e->updateWarranty());
        btnDelete.addActionListener(e->deleteWarranty());
        btnSearch.addActionListener(e->searchWarranty());
        btnRefresh.addActionListener(e->{ clearForm(); loadTable(); });

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnSearch);
        buttonPanel.add(txtSearch);

        buttonPanel.add(btnRefresh);

        panel.add(buttonPanel, BorderLayout.SOUTH);
        return panel;
    }

    private JScrollPane buildTablePanel(){
        String[] columns = {"ID","Product ID","Order ID","Serial","Duration","Activated Date"};

        tableModel = new DefaultTableModel(columns,0){
            @Override public boolean isCellEditable(int row,int col){ return false; }
        };

        tblWarranties = new JTable(tableModel);
        tblWarranties.setRowHeight(40);
        tblWarranties.setFont(new Font("Segoe UI",Font.PLAIN,13));
        tblWarranties.setShowGrid(false);

        JTableHeader header = tblWarranties.getTableHeader();
        header.setFont(new Font("Segoe UI",Font.BOLD,13));
        header.setBackground(TABLE_HEADER_BG);
        header.setBorder(BorderFactory.createMatteBorder(1,0,1,0,COLOR_BORDER));

        tblWarranties.setDefaultRenderer(Object.class,new DefaultTableCellRenderer(){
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

        tblWarranties.getSelectionModel().addListSelectionListener(e->{
            if(!e.getValueIsAdjusting() && tblWarranties.getSelectedRow()!=-1){
                fillFormFromSelectedRow();
            }
        });

        JScrollPane sp = new JScrollPane(tblWarranties);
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
        List<Warranty> warranties = controller.getAllWarranties();
        renderTable(warranties);
    }

    private void renderTable(List<Warranty> warranties){
        tableModel.setRowCount(0);
        for(Warranty w:warranties){
            tableModel.addRow(new Object[]{
                    w.getId(), w.getProduct(), w.getOrder(),
                    w.getSerialNumber(), w.getDuration(), w.getActivatedDate()
            });
        }
    }

    private void addWarranty(){
        try{
            controller.create(
                    Long.parseLong(txtProductId.getText()),
                    Long.parseLong(txtOrderId.getText()),
                    txtSerialNumber.getText(),
                    Integer.parseInt(txtDuration.getText()),
                    LocalDate.parse(txtActivatedDate.getText())
            );
            JOptionPane.showMessageDialog(this,"Thêm bảo hành thành công!");
            clearForm(); loadTable();
        }catch(Exception ex){
            JOptionPane.showMessageDialog(this,ex.getMessage(),"Lỗi thêm",JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateWarranty(){
        try{
            if(selectedWarrantyId==null){
                JOptionPane.showMessageDialog(this,"Chọn bảo hành để cập nhật.");
                return;
            }
            controller.update(
                    selectedWarrantyId,
                    txtSerialNumber.getText(),
                    Integer.parseInt(txtDuration.getText()),
                    LocalDate.parse(txtActivatedDate.getText())
            );
            JOptionPane.showMessageDialog(this,"Cập nhật thành công!");
            clearForm(); loadTable();
        }catch(Exception ex){
            JOptionPane.showMessageDialog(this,ex.getMessage(),"Lỗi cập nhật",JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteWarranty(){
        try{
            if(selectedWarrantyId==null){
                JOptionPane.showMessageDialog(this,"Chọn bảo hành để xóa.");
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(this,"Bạn có chắc xóa bảo hành?","Xác nhận",JOptionPane.YES_NO_OPTION);
            if(confirm==JOptionPane.YES_OPTION){
                controller.delete(selectedWarrantyId);
                JOptionPane.showMessageDialog(this,"Xóa thành công!");
                clearForm(); loadTable();
            }
        }catch(Exception ex){
            JOptionPane.showMessageDialog(this,ex.getMessage(),"Lỗi xóa",JOptionPane.ERROR_MESSAGE);
        }
    }

    private void searchWarranty() {
        String keyword = txtSearch.getText().trim().toLowerCase();

        List<Warranty> warranties = controller.getAllWarranties().stream()
                .filter(w -> keyword.isEmpty()
                        || (w.getSerialNumber() != null
                        && w.getSerialNumber().toLowerCase().contains(keyword))
                )
                .toList();

        renderTable(warranties);
    }

    private void fillFormFromSelectedRow(){
        int row = tblWarranties.getSelectedRow();
        if(row==-1) return;
        selectedWarrantyId = Long.valueOf(tblWarranties.getValueAt(row,0).toString());
        txtId.setText(tblWarranties.getValueAt(row,0).toString());
        txtProductId.setText(tblWarranties.getValueAt(row,1).toString());
        txtOrderId.setText(tblWarranties.getValueAt(row,2).toString());
        txtSerialNumber.setText(tblWarranties.getValueAt(row,3).toString());
        txtDuration.setText(tblWarranties.getValueAt(row,4).toString());
        txtActivatedDate.setText(tblWarranties.getValueAt(row,5).toString());
    }

    private void clearForm(){
        selectedWarrantyId=null;
        txtId.setText(""); txtProductId.setText(""); txtOrderId.setText("");
        txtSerialNumber.setText(""); txtDuration.setText(""); txtActivatedDate.setText("");
        txtSearch.setText("");
        tblWarranties.clearSelection();
    }
}