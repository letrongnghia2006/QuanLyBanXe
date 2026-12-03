package com.example.sales.service;

import com.example.sales.model.entity.SalesOrder;

import java.util.List;

public interface SalesOrderService {
    // Lấy tất cả đơn bán hàng
    List<SalesOrder> getAllOrders();

    // Lấy thông tin đơn bán hàng theo ID
    SalesOrder getOrderById(Long id);

    // Lấy danh sách đơn bán hàng của một khách hàng
    List<SalesOrder> getOrdersByCustomer(Long customerId);

    // Tạo đơn bán hàng mới với thông tin cơ bản
    SalesOrder createOrder(String orderCode,
                           Long customerId,
                           Long employeeId,
                           java.time.LocalDate orderDate,
                           Double totalAmount);

    // Cập nhật thông tin đơn bán hàng theo ID
    SalesOrder updateOrder(Long id,
                           String orderCode,
                           Long customerId,
                           Long employeeId,
                           java.time.LocalDate orderDate,
                           Double totalAmount);

    // Xóa đơn bán hàng theo ID
    void deleteOrder(Long id);
}