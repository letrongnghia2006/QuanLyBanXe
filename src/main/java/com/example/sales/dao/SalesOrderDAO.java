package com.example.sales.dao;


import com.example.sales.model.entity.SalesOrder;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface SalesOrderDAO {
    // Lấy tất cả đơn bán hàng
    List<SalesOrder> findAll();

    // Tìm đơn bán theo ID
    Optional<SalesOrder> findById(Long id);

    // Tìm đơn bán theo mã đơn
    Optional<SalesOrder> findByCode(String orderCode);

    // Lấy danh sách đơn bán theo khách hàng
    List<SalesOrder> findByCustomerId(Long customerId);

    // Lấy danh sách đơn bán theo khoảng thời gian
    List<SalesOrder> findByDateRange(LocalDate from, LocalDate to);

    // Thêm mới đơn bán
    SalesOrder save(SalesOrder order);

    // Cập nhật đơn bán
    SalesOrder update(SalesOrder order);

    // Xóa đơn bán theo ID
    void deleteById(Long id);

    // Kiểm tra mã đơn đã tồn tại chưa
    boolean existsByCode(String trim);
}