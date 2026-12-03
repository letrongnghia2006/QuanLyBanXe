package com.example.sales.controller;

import com.example.sales.model.entity.PurchaseOrderDetail;
import com.example.sales.service.PurchaseOrderDetailService;

import java.math.BigDecimal;
import java.util.List;

public class PurchaseOrderDetailController {

    private final PurchaseOrderDetailService service;

    // Constructor: Inject PurchaseOrderDetailService để xử lý logic chi tiết đơn nhập hàng
    public PurchaseOrderDetailController(PurchaseOrderDetailService service) {
        this.service = service;
    }

    // Lấy danh sách chi tiết theo đơn nhập hàng (orderId)
    public List<PurchaseOrderDetail> getByOrder(Long orderId) {
        return service.getDetailsByOrder(orderId);
    }

    // Lấy thông tin một chi tiết đơn nhập theo ID
    public PurchaseOrderDetail getById(Long id) {
        return service.getDetailById(id);
    }

    // Thêm mới một dòng chi tiết đơn nhập
// orderId: ID đơn nhập
// productId: ID sản phẩm
// qty: số lượng nhập
// price: giá nhập
    public PurchaseOrderDetail add(Long orderId, Long productId, Integer qty, BigDecimal price) {
        return service.addDetail(orderId, productId, qty, price);
    }

    // Cập nhật thông tin chi tiết đơn nhập theo ID
// qty: số lượng mới
// price: giá mới
    public PurchaseOrderDetail update(Long id, Integer qty, BigDecimal price) {
        return service.updateDetail(id, qty, price);
    }

    // Xóa một chi tiết đơn nhập theo ID
    public void delete(Long id) {
        service.deleteDetail(id);
    }

    // Lấy toàn bộ danh sách chi tiết đơn nhập hàng
    public List<PurchaseOrderDetail> getAllDetails() {
        return service.getAllDetails();
    }
}
