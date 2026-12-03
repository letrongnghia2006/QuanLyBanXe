package com.example.sales.controller;

import com.example.sales.model.entity.SalesOrderDetail;
import com.example.sales.service.SalesOrderDetailService;

import java.math.BigDecimal;
import java.util.List;

public class SalesOrderDetailController {
    private final SalesOrderDetailService service;

    // Constructor: Inject SalesOrderDetailService để xử lý logic chi tiết đơn bán hàng
    public SalesOrderDetailController(SalesOrderDetailService service) {
        this.service = service;
    }

    // Lấy danh sách chi tiết theo đơn bán hàng (orderId)
    public List<SalesOrderDetail> getByOrder(Long orderId) {
        return service.getDetailsByOrder(orderId);
    }

    // Lấy thông tin một chi tiết đơn bán theo ID
    public SalesOrderDetail getById(Long id) {
        return service.getDetailById(id);
    }

    // Thêm mới một dòng chi tiết đơn bán
// orderId: ID đơn bán
// productId: ID sản phẩm
// qty: số lượng bán
// price: giá bán
    public SalesOrderDetail add(Long orderId, Long productId, Integer qty, BigDecimal price) {
        return service.addDetail(orderId, productId, qty, price);
    }

    // Cập nhật thông tin chi tiết đơn bán theo ID
// qty: số lượng mới
// price: giá mới
    public SalesOrderDetail update(Long id, Integer qty, BigDecimal price) {
        return service.updateDetail(id, qty, price);
    }

    // Xóa một chi tiết đơn bán theo ID
    public void delete(Long id) {
        service.deleteDetail(id);
    }

    // Lấy toàn bộ danh sách chi tiết đơn bán hàng
    public List<SalesOrderDetail> getAll() {
        return service.getAllDetails();
    }
}