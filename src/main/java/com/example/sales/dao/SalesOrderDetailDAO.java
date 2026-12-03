package com.example.sales.dao;

import com.example.sales.model.entity.SalesOrderDetail;

import java.util.List;
import java.util.Optional;

public interface SalesOrderDetailDAO {
    // Lấy tất cả chi tiết đơn bán
    List<SalesOrderDetail> findAll();

    // Tìm chi tiết đơn bán theo ID
    Optional<SalesOrderDetail> findById(Long id);

    // Lấy danh sách chi tiết theo mã đơn bán
    List<SalesOrderDetail> findByOrderId(Long orderId);

    // Thêm mới chi tiết đơn bán
    SalesOrderDetail save(SalesOrderDetail detail);

    // Cập nhật chi tiết đơn bán
    SalesOrderDetail update(SalesOrderDetail detail);

    // Xóa chi tiết đơn bán theo ID
    void deleteById(Long id);
}