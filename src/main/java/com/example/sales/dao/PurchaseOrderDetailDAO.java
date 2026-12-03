package com.example.sales.dao;


import com.example.sales.model.entity.PurchaseOrderDetail;

import java.util.List;
import java.util.Optional;

public interface PurchaseOrderDetailDAO {
    // Lấy tất cả chi tiết đơn nhập
    List<PurchaseOrderDetail> findAll();

    // Tìm chi tiết đơn nhập theo ID
    Optional<PurchaseOrderDetail> findById(Long id);

    // Lấy danh sách chi tiết theo mã đơn nhập
    List<PurchaseOrderDetail> findByOrderId(Long orderId);

    // Thêm mới chi tiết đơn nhập
    PurchaseOrderDetail save(PurchaseOrderDetail detail);

    // Cập nhật chi tiết đơn nhập
    PurchaseOrderDetail update(PurchaseOrderDetail detail);

    // Xóa chi tiết đơn nhập theo ID
    void deleteById(Long id);
}