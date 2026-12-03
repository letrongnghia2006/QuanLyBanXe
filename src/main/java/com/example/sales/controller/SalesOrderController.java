package com.example.sales.controller;

import com.example.sales.model.entity.SalesOrder;
import com.example.sales.service.SalesOrderService;

import java.time.LocalDate;
import java.util.List;

public class SalesOrderController {
    private final SalesOrderService service;

    // Constructor: Inject SalesOrderService để xử lý logic liên quan đến đơn bán hàng
    public SalesOrderController(SalesOrderService service) {
        this.service = service;
    }

    // Lấy toàn bộ danh sách đơn bán hàng (Sales Orders)
    public List<SalesOrder> getAll() {
        return service.getAllOrders();
    }

    // Lấy thông tin một đơn bán hàng theo ID
    public SalesOrder getById(Long id) {
        return service.getOrderById(id);
    }

    // Lấy danh sách đơn bán theo khách hàng (Customer)
    public List<SalesOrder> getByCustomer(Long customerId) {
        return service.getOrdersByCustomer(customerId);
    }

    // Tạo mới một đơn bán hàng
// code: mã đơn hàng
// cusId: ID khách hàng
// empId: ID nhân viên phụ trách
// date: ngày tạo đơn
// total: tổng tiền đơn hàng
    public SalesOrder create(String code, Long cusId, Long empId,
                             LocalDate date, Double total) {
        return service.createOrder(code, cusId, empId, date, total);
    }

    // Cập nhật thông tin đơn bán hàng theo ID
    public SalesOrder update(Long id, String code, Long cusId,
                             Long empId, LocalDate date, Double total) {
        return service.updateOrder(id, code, cusId, empId, date, total);
    }

    // Xóa đơn bán hàng theo ID
    public void delete(Long id) {
        service.deleteOrder(id);
    }
}