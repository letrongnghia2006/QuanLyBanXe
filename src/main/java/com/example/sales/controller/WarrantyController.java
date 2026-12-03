package com.example.sales.controller;

import com.example.sales.model.entity.Warranty;
import com.example.sales.service.WarrantyService;

import java.time.LocalDate;
import java.util.List;

public class WarrantyController {
    private final WarrantyService service;

    // Constructor: Inject WarrantyService để xử lý logic liên quan đến bảo hành
    public WarrantyController(WarrantyService service) {
        this.service = service;
    }

    // Lấy toàn bộ danh sách bảo hành
    public List<Warranty> getAll() {
        return service.getAllWarranties();
    }

    // Lấy thông tin bảo hành theo ID
    public Warranty getById(Long id) {
        return service.getWarrantyById(id);
    }

    // Lấy thông tin bảo hành theo số serial sản phẩm
    public Warranty getBySerial(String serial) {
        return service.getBySerialNumber(serial);
    }

    // Tạo mới một bản ghi bảo hành
// productId: ID sản phẩm
// orderId: ID đơn hàng (liên kết bán hàng)
// serial: số serial của sản phẩm
// duration: thời gian bảo hành (tháng)
// date: ngày bắt đầu bảo hành
    public Warranty create(Long productId, Long orderId, String serial,
                           Integer duration, LocalDate date) {
        return service.createWarranty(productId, orderId, serial, duration, date);
    }

    // Cập nhật thông tin bảo hành theo ID
// serial: số serial mới
// duration: thời gian bảo hành mới
// date: ngày bắt đầu mới
    public Warranty update(Long id, String serial, Integer duration, LocalDate date) {
        return service.updateWarranty(id, serial, duration, date);
    }

    // Xóa thông tin bảo hành theo ID
    public void delete(Long id) {
        service.deleteWarranty(id);
    }

    // Lấy toàn bộ danh sách bảo hành (trùng với getAll - có thể bỏ 1 trong 2)
    public List<Warranty> getAllWarranties() {
        return service.getAllWarranties();
    }
}