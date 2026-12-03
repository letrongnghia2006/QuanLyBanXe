package com.example.sales.view;

import com.example.sales.controller.StatisticController;
import com.example.sales.model.dto.TransactionDTO;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;

public class StatisticPanel extends JPanel {

    private final StatisticController controller;

    // Các thành phần chọn ngày
    private JTextField txtStartDate;
    private JTextField txtEndDate;

    // Các Label hiển thị số tổng
    private JLabel lblRevenue;
    private JLabel lblExpense;
    private JLabel lblProfit;

    // Bảng dữ liệu
    private JTable tblTransactions;
    private DefaultTableModel tableModel;

    // Định dạng tiền tệ VNĐ
    private final DecimalFormat currencyFormat = new DecimalFormat("#,### VNĐ");
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public StatisticPanel(StatisticController controller) {
        this.controller = controller;
        initComponents();

        // Mặc định khi mở tab này lên, sẽ lấy từ đầu tháng đến ngày hiện tại
        txtStartDate.setText(LocalDate.now().withDayOfMonth(1).format(dateFormatter));
        txtEndDate.setText(LocalDate.now().format(dateFormatter));

        // Gọi hàm thống kê luôn cho dữ liệu mặc định
        loadStatistics();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Tieu de chinh
        JLabel lblHeader = new JLabel("THỐNG KÊ KINH DOANH", JLabel.CENTER);
        lblHeader.setFont(new Font("Arial", Font.BOLD, 24));
        lblHeader.setForeground(new Color(41, 128, 185)); // Màu xanh Blue
        add(lblHeader, BorderLayout.NORTH);

        // Phần nội dung chính (Center)
        JPanel centerPanel = new JPanel(new BorderLayout(10, 15));

        // 1. Thanh công cụ lọc ngày
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        filterPanel.setBorder(BorderFactory.createTitledBorder("Lọc theo thời gian (yyyy-MM-dd)"));

        txtStartDate = new JTextField(10);
        txtEndDate = new JTextField(10);
        JButton btnFilter = new JButton("Xem Thống Kê");
        btnFilter.setFont(new Font("Arial", Font.BOLD, 14));
        btnFilter.setBackground(new Color(46, 204, 113)); // Màu xanh lá
        btnFilter.setForeground(Color.DARK_GRAY);
        btnFilter.addActionListener(e -> loadStatistics());

        filterPanel.add(new JLabel("Từ ngày:"));
        filterPanel.add(txtStartDate);
        filterPanel.add(new JLabel("Đến ngày:"));
        filterPanel.add(txtEndDate);
        filterPanel.add(btnFilter);

        // 2. Thẻ số tổng (Dashboard Cards)
        JPanel cardsPanel = new JPanel(new GridLayout(1, 3, 20, 0));

        lblRevenue = createCardLabel();
        lblExpense = createCardLabel();
        lblProfit = createCardLabel();

        cardsPanel.add(buildCard("Tổng Doanh Thu (Bán)", lblRevenue, new Color(41, 128, 185))); // Xanh lam
        cardsPanel.add(buildCard("Tổng Tiền Nhập (Mua)", lblExpense, new Color(231, 76, 60)));  // Đỏ
        cardsPanel.add(buildCard("Lợi Nhuận Gộp", lblProfit, new Color(39, 174, 96)));         // Xanh lục

        // Gộp Filter và Cards vào phần Top của Center
        JPanel topCenterPanel = new JPanel(new BorderLayout(0, 15));
        topCenterPanel.add(filterPanel, BorderLayout.NORTH);
        topCenterPanel.add(cardsPanel, BorderLayout.CENTER);

        centerPanel.add(topCenterPanel, BorderLayout.NORTH);

        // 3. Bảng lịch sử giao dịch
        String[] columns = {"Loại Giao Dịch", "Mã Hóa Đơn", "Ngày Giao Dịch", "Tổng Tiền"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Không cho phép sửa dữ liệu trên bảng
            }
        };
        tblTransactions = new JTable(tableModel);
        tblTransactions.setRowHeight(25);
        tblTransactions.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));

        JScrollPane scrollPane = new JScrollPane(tblTransactions);
        scrollPane.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.GRAY),
                "Lịch sử Giao dịch chi tiết",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Arial", Font.BOLD, 14)
        ));

        centerPanel.add(scrollPane, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);
    }

    // Hàm phụ trợ tạo Label hiển thị số tiền cho thẻ
    private JLabel createCardLabel() {
        JLabel label = new JLabel("0 VNĐ", JLabel.CENTER);
        label.setFont(new Font("Arial", Font.BOLD, 22));
        label.setForeground(Color.WHITE);
        return label;
    }

    // Hàm phụ trợ tạo giao diện cho từng Thẻ (Card)
    private JPanel buildCard(String title, JLabel valueLabel, Color bgColor) {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBackground(bgColor);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));

        JLabel lblTitle = new JLabel(title, JLabel.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 14));
        lblTitle.setForeground(Color.WHITE);

        panel.add(lblTitle, BorderLayout.NORTH);
        panel.add(valueLabel, BorderLayout.CENTER);
        return panel;
    }

    // --- LOGIC GỌI XUỐNG CONTROLLER VÀ CẬP NHẬT GIAO DIỆN ---
    private void loadStatistics() {
        try {
            // 1. Lấy ngày từ ô nhập liệu
            LocalDate start = LocalDate.parse(txtStartDate.getText().trim(), dateFormatter);
            LocalDate end = LocalDate.parse(txtEndDate.getText().trim(), dateFormatter);

            // 2. Gọi Controller lấy số tổng
            Map<String, BigDecimal> stats = controller.getOverview(start, end);

            // Format số tiền và gắn lên giao diện
            lblRevenue.setText(currencyFormat.format(stats.get("REVENUE")));
            lblExpense.setText(currencyFormat.format(stats.get("EXPENSE")));
            lblProfit.setText(currencyFormat.format(stats.get("PROFIT")));

            // 3. Gọi Controller lấy danh sách giao dịch
            List<TransactionDTO> history = controller.getHistory(start, end);

            // Xóa dữ liệu cũ trong bảng
            tableModel.setRowCount(0);

            // Đổ dữ liệu mới vào bảng
            for (TransactionDTO dto : history) {
                tableModel.addRow(new Object[]{
                        dto.getType(),
                        "HD-" + String.format("%04d", dto.getId()), // Format mã cho đẹp, VD: HD-0012
                        dto.getDate().format(dateFormatter),
                        currencyFormat.format(dto.getAmount())
                });
            }

        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this,
                    "Vui lòng nhập ngày đúng định dạng yyyy-MM-dd.\nVí dụ: 2026-03-01",
                    "Lỗi định dạng ngày", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi dữ liệu", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Lỗi hệ thống: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }
}