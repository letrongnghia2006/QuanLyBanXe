package com.example.sales.service.impl;

import com.example.sales.dao.StatisticDAO;
import com.example.sales.model.dto.TransactionDTO;
import com.example.sales.service.StatisticService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StatisticServiceImpl implements StatisticService {

    private final StatisticDAO statisticDAO;

    // Constructor Injection (Truyền DAO vào Service)
    public StatisticServiceImpl(StatisticDAO statisticDAO) {
        this.statisticDAO = statisticDAO;
    }

    @Override
    public Map<String, BigDecimal> getOverviewStats(LocalDate startDate, LocalDate endDate) {
        // 1. Kiểm tra tính hợp lệ của ngày tháng
        validateDates(startDate, endDate);

        // 2. Gọi DAO lấy số liệu
        BigDecimal totalSales = statisticDAO.getTotalSales(startDate, endDate);
        BigDecimal totalPurchase = statisticDAO.getTotalPurchase(startDate, endDate);

        // Đảm bảo không bị lỗi NullPointer nếu DB không có dữ liệu
        if (totalSales == null) totalSales = BigDecimal.ZERO;
        if (totalPurchase == null) totalPurchase = BigDecimal.ZERO;

        // 3. Nghiệp vụ tính toán: Lợi nhuận = Doanh thu - Tiền nhập
        BigDecimal profit = totalSales.subtract(totalPurchase);

        // 4. Đóng gói kết quả vào Map để trả về cho Controller/View
        Map<String, BigDecimal> stats = new HashMap<>();
        stats.put("REVENUE", totalSales);      // Gắn nhãn Doanh thu
        stats.put("EXPENSE", totalPurchase);   // Gắn nhãn Tiền nhập
        stats.put("PROFIT", profit);           // Gắn nhãn Lợi nhuận

        return stats;
    }

    @Override
    public List<TransactionDTO> getTransactionHistory(LocalDate startDate, LocalDate endDate) {
        // 1. Kiểm tra ngày tháng
        validateDates(startDate, endDate);

        List<TransactionDTO> allTransactions = new ArrayList<>();

        // 2. Lấy 2 danh sách rời rạc từ Database
        List<TransactionDTO> sales = statisticDAO.getSalesTransactions(startDate, endDate);
        List<TransactionDTO> purchases = statisticDAO.getPurchaseTransactions(startDate, endDate);

        // 3. Gộp chung vào 1 danh sách
        if (sales != null) allTransactions.addAll(sales);
        if (purchases != null) allTransactions.addAll(purchases);

        // 4. Nghiệp vụ sắp xếp: Sắp xếp theo ngày giảm dần (Giao dịch mới nhất hiển thị trên cùng)
        allTransactions.sort(Comparator.comparing(TransactionDTO::getDate).reversed());

        return allTransactions;
    }

    /**
     * Hàm phụ trợ (Private): Dùng để validate dữ liệu đầu vào.
     * Ném ra lỗi để tầng Giao diện (View) bắt được và hiển thị JOptionPane cho người dùng.
     */
    private void validateDates(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("Vui lòng chọn đầy đủ 'Từ ngày' và 'Đến ngày'.");
        }
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Ngày bắt đầu không được lớn hơn ngày kết thúc.");
        }
    }
}