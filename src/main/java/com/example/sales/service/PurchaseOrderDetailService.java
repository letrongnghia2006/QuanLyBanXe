package com.example.sales.service;

import com.example.sales.model.entity.PurchaseOrderDetail;

import java.util.List;

public interface PurchaseOrderDetailService {
    // Lấy tất cả chi tiết đơn hàng
    List<PurchaseOrderDetail> getAllDetails();

    // Lấy danh sách chi tiết theo ID đơn hàng
    List<PurchaseOrderDetail> getDetailsByOrder(Long orderId);

    // Lấy thông tin chi tiết đơn hàng theo ID
    PurchaseOrderDetail getDetailById(Long id);

    // Thêm chi tiết mới vào đơn hàng
    PurchaseOrderDetail addDetail(Long orderId,
                                  Long productId,
                                  Integer quantity,
                                  java.math.BigDecimal unitPrice);

    // Cập nhật chi tiết đơn hàng theo ID
    PurchaseOrderDetail updateDetail(Long id,
                                     Integer quantity,
                                     java.math.BigDecimal unitPrice);

    // Xóa chi tiết đơn hàng theo ID
    void deleteDetail(Long id);
}