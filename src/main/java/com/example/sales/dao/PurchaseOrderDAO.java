package com.example.sales.dao;

import com.example.sales.model.entity.PurchaseOrder;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface PurchaseOrderDAO {
    // Lấy tất cả đơn nhập hàng
    List<PurchaseOrder> findAll();

    // Tìm đơn nhập theo ID
    Optional<PurchaseOrder> findById(Long id);

    // Tìm đơn nhập theo mã đơn
    Optional<PurchaseOrder> findByCode(String orderCode);

    // Lấy danh sách đơn nhập theo nhà cung cấp
    List<PurchaseOrder> findBySupplierId(Long supplierId);

    // Lấy danh sách đơn nhập theo khoảng thời gian
    List<PurchaseOrder> findByDateRange(LocalDate from, LocalDate to);

    // Thêm mới đơn nhập
    PurchaseOrder save(PurchaseOrder order);

    // Cập nhật đơn nhập
    PurchaseOrder update(PurchaseOrder order);

    // Xóa đơn nhập theo ID
    void deleteById(Long id);

    // Kiểm tra mã đơn đã tồn tại chưa
    boolean existsByCode(String trim);
}