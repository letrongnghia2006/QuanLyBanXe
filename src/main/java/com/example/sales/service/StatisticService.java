package com.example.sales.service;

import com.example.sales.model.dto.TransactionDTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface StatisticService {

    /**
     * Lấy các chỉ số tổng quan: Tổng doanh thu, Tổng tiền nhập, Lợi nhuận
     * Trả về dưới dạng Map (Key-Value) để giao diện dễ dàng lấy ra hiển thị
     */
    Map<String, BigDecimal> getOverviewStats(LocalDate startDate, LocalDate endDate);

    /**
     * Lấy danh sách lịch sử giao dịch (Đã gộp cả Bán và Nhập, sắp xếp mới nhất lên đầu)
     */
    List<TransactionDTO> getTransactionHistory(LocalDate startDate, LocalDate endDate);
}