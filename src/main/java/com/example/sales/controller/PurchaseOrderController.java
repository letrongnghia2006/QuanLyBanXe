package com.example.sales.controller;

import com.example.sales.model.entity.PurchaseOrder;
import com.example.sales.service.PurchaseOrderService;

import java.time.LocalDate;
import java.util.List;

public class PurchaseOrderController {
    private final PurchaseOrderService service;

    // Constructor: Inject PurchaseOrderService để xử lý logic liên quan đến đơn nhập hàng
    public PurchaseOrderController(PurchaseOrderService service) {
        this.service = service;
    }

    // Lấy toàn bộ danh sách đơn nhập hàng (Purchase Orders)
    public List<PurchaseOrder> getAllOrders() {
        return service.getAllOrders();
    }

    // Lấy thông tin một đơn nhập hàng theo ID
    public PurchaseOrder getById(Long id) {
        return service.getOrderById(id);
    }

    // Lấy danh sách đơn nhập theo nhà cung cấp (Supplier)
    public List<PurchaseOrder> getBySupplier(Long supplierId) {
        return service.getOrdersBySupplier(supplierId);
    }

    // Tạo mới một đơn nhập hàng
// code: mã đơn nhập
// supplierId: ID nhà cung cấp
// empId: ID nhân viên tạo đơn
// date: ngày tạo đơn
// total: tổng tiền đơn hàng
    public PurchaseOrder create(String code, Long supplierId, Long empId,
                                LocalDate date, Double total) {
        return service.createOrder(code, supplierId, empId, date, total);
    }

    // Cập nhật thông tin đơn nhập hàng theo ID
    public PurchaseOrder update(Long id, String code, Long supplierId,
                                Long empId, LocalDate date, Double total) {
        return service.updateOrder(id, code, supplierId, empId, date, total);
    }

    // Xóa đơn nhập hàng theo ID
    public void delete(Long id) {
        service.deleteOrder(id);
    }
}
