package com.example.sales;

import com.example.sales.view.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.net.URL;

public class MainFrame extends JFrame {

    private JPanel mainContentPanel;
    private CardLayout cardLayout;

    private Color colorPrimary = new Color(45, 7, 182);

    public MainFrame(
            CategoryManagementPanel categoryPanel,
            CustomerManagementPanel customerPanel,
            EmployeeManagementPanel employeePanel,
            PurchaseOrderManagementPanel purchaseOrderPanel,
            PurchaseOrderDetailManagementPanel purchaseOrderDetailPanel,
            SalesOrderManagementPanel salesOrderPanel,
            SalesOrderDetailManagementPanel salesOrderDetailPanel,
            SupplierManagementPanel supplierPanel,
            WarrantyPanel warrantyPanel,
            VehiclesPanel vehiclesPanel,
            StatisticPanel statisticPanel) {

        setTitle("Hệ Thống Quản Lý Bán Hàng (MIS)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1350, 760);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // ================= HEADER =================
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(colorPrimary);
        headerPanel.setPreferredSize(new Dimension(0, 60));
        headerPanel.setBorder(new EmptyBorder(10, 20, 10, 20));

        JLabel lblLogo = new JLabel("HỆ THỐNG QUẢN LÝ CỬA HÀNG XE");
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblLogo.setForeground(Color.WHITE);

        JLabel lblUser = new JLabel("USER : ADMIN");
        lblUser.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblUser.setForeground(Color.WHITE);

        headerPanel.add(lblLogo, BorderLayout.WEST);
        headerPanel.add(lblUser, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        // ================= SIDEBAR =================
        JPanel sidebar = new GradientSidebar();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBorder(new EmptyBorder(20, 10, 20, 10));

        // ================= MAIN CONTENT =================
        cardLayout = new CardLayout();
        mainContentPanel = new JPanel(cardLayout);

        mainContentPanel.add(categoryPanel, "Category");
        mainContentPanel.add(vehiclesPanel, "Vehicles");
        mainContentPanel.add(customerPanel, "Customer");
        mainContentPanel.add(employeePanel, "Employee");
        mainContentPanel.add(supplierPanel, "Supplier");
        mainContentPanel.add(purchaseOrderPanel, "Purchase");
        mainContentPanel.add(purchaseOrderDetailPanel, "PurchaseDetail");
        mainContentPanel.add(salesOrderPanel, "Sales");
        mainContentPanel.add(salesOrderDetailPanel, "SalesDetail");
        mainContentPanel.add(warrantyPanel, "Warranty");
        mainContentPanel.add(statisticPanel, "Statistic");

        // ================= MENU =================
        addMenuLabel(sidebar, "DANH MỤC");
        addMenuButton(sidebar, "Danh mục xe", "category.png", "Category");
        addMenuButton(sidebar, "Phương tiện", "motorcycle.png", "Vehicles");
        addMenuButton(sidebar, "Khách hàng", "customer.png", "Customer");
        addMenuButton(sidebar, "Nhân viên", "employee.png", "Employee");
        addMenuButton(sidebar, "Nhà cung cấp", "supplier.png", "Supplier");

        sidebar.add(Box.createRigidArea(new Dimension(0, 15)));

        addMenuLabel(sidebar, "GIAO DỊCH");
        addMenuButton(sidebar, "Nhập hàng", "import.png", "Purchase");
        addMenuButton(sidebar, "Chi tiết nhập", "import_detail.png", "PurchaseDetail");
        addMenuButton(sidebar, "Bán hàng", "sale.png", "Sales");
        addMenuButton(sidebar, "Chi tiết bán", "sale_detail.png", "SalesDetail");
        addMenuButton(sidebar, "Bảo hành", "warranty.png", "Warranty");

        sidebar.add(Box.createRigidArea(new Dimension(0, 15)));

        addMenuLabel(sidebar, "BÁO CÁO");
        addMenuButton(sidebar, "Thống kê", "chart.png", "Statistic");

        add(sidebar, BorderLayout.WEST);
        add(mainContentPanel, BorderLayout.CENTER);

        cardLayout.show(mainContentPanel, "Category");
    }

    // ================= GRADIENT SIDEBAR =================
    class GradientSidebar extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;

            GradientPaint gp = new GradientPaint(
                    0, 0, new Color(45, 7, 182),
                    0, getHeight(), new Color(71, 212, 216)
            );

            g2.setPaint(gp);
            g2.fillRect(0, 0, getWidth(), getHeight());
        }
    }

    // ================= CUSTOM BUTTON (FIX LỖI UI) =================
    class SidebarButton extends JButton {

        private boolean hover = false;

        public SidebarButton(String text) {
            super("  " + text);
            setFont(new Font("Segoe UI", Font.PLAIN, 14));
            setForeground(Color.WHITE);
            setFocusPainted(false);
            setBorder(new EmptyBorder(12, 15, 12, 10));
            setHorizontalAlignment(SwingConstants.LEFT);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (hover) {
                g.setColor(new Color(255, 255, 255, 40));
                g.fillRect(0, 0, getWidth(), getHeight());
            }
            super.paintComponent(g);
        }
    }

    // ================= MENU LABEL =================
    private void addMenuLabel(JPanel sidebar, String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(new Color(255, 255, 255, 180));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(label);
        sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
    }

    // ================= MENU BUTTON =================
    private void addMenuButton(JPanel sidebar, String text, String iconFile, String panelKey) {

        SidebarButton btn = new SidebarButton(text);

        ImageIcon icon = loadIcon(iconFile, 20, 20);
        if (icon != null) btn.setIcon(icon);

        btn.addActionListener(e -> cardLayout.show(mainContentPanel, panelKey));

        sidebar.add(btn);
        sidebar.add(Box.createRigidArea(new Dimension(0, 5)));
    }

    // ================= LOAD ICON =================
    private ImageIcon loadIcon(String fileName, int w, int h) {
        try {
            URL url = getClass().getResource("/icons/" + fileName);
            if (url != null) {
                Image img = new ImageIcon(url).getImage();
                return new ImageIcon(img.getScaledInstance(w, h, Image.SCALE_SMOOTH));
            }
        } catch (Exception ignored) {}
        return null;
    }
}