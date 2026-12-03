package com.example.sales.service;

import com.example.sales.model.entity.SalesOrderDetail;

import java.util.List;

public interface SalesOrderDetailService {
    // Lấy tất cả chi tiết đơn bán hàng
    List<SalesOrderDetail> getAllDetails();

    // Lấy danh sách chi tiết theo ID đơn bán hàng
    List<SalesOrderDetail> getDetailsByOrder(Long orderId);

    // Lấy thông tin chi tiết đơn bán hàng theo ID
    SalesOrderDetail getDetailById(Long id);

    // Thêm chi tiết mới vào đơn bán hàng
    SalesOrderDetail addDetail(Long orderId,
                               Long productId,
                               Integer quantity,
                               java.math.BigDecimal unitPrice);

    // Cập nhật chi tiết đơn bán hàng theo ID
    SalesOrderDetail updateDetail(Long id,
                                  Integer quantity,
                                  java.math.BigDecimal unitPrice);

    // Xóa chi tiết đơn bán hàng theo ID
    void deleteDetail(Long id);
}