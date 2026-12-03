package com.example.sales.dao;

import com.example.sales.model.dto.TransactionDTO;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface StatisticDAO {

    /**
     * Lấy tổng số tiền thu được từ việc bán hàng (Doanh thu)
     */
    BigDecimal getTotalSales(LocalDate startDate, LocalDate endDate);

    /**
     * Lấy tổng số tiền đã chi ra để nhập hàng (Chi phí)
     */
    BigDecimal getTotalPurchase(LocalDate startDate, LocalDate endDate);

    /**
     * Lấy danh sách chi tiết các hóa đơn BÁN hàng
     */
    List<TransactionDTO> getSalesTransactions(LocalDate startDate, LocalDate endDate);

    /**
     * Lấy danh sách chi tiết các hóa đơn NHẬP hàng
     */
    List<TransactionDTO> getPurchaseTransactions(LocalDate startDate, LocalDate endDate);

    // Nếu bạn có làm thêm phần Thống kê lợi nhuận theo ngày ở các tin nhắn trước,
    // bạn có thể bỏ comment dòng dưới đây:
//     List<DailyProfitDTO> getDailyProfitReport(LocalDate startDate, LocalDate endDate);
}