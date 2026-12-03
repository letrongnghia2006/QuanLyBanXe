package com.example.sales.service;

import com.example.sales.model.entity.PurchaseOrder;

import java.util.List;

public interface PurchaseOrderService {
    // Lấy tất cả đơn hàng
    List<PurchaseOrder> getAllOrders();

    // Lấy thông tin đơn hàng theo ID
    PurchaseOrder getOrderById(Long id);

    // Lấy danh sách đơn hàng theo nhà cung cấp
    List<PurchaseOrder> getOrdersBySupplier(Long supplierId);

    // Tạo đơn hàng mới với thông tin cơ bản
    PurchaseOrder createOrder(String orderCode,
                              Long supplierId,
                              Long employeeId,
                              java.time.LocalDate orderDate,
                              Double totalAmount);

    // Cập nhật thông tin đơn hàng theo ID
    PurchaseOrder updateOrder(Long id,
                              String orderCode,
                              Long supplierId,
                              Long employeeId,
                              java.time.LocalDate orderDate,
                              Double totalAmount);

    // Xóa đơn hàng theo ID
    void deleteOrder(Long id);
}