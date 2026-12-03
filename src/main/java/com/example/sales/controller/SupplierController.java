package com.example.sales.controller;

import com.example.sales.model.entity.Supplier;
import com.example.sales.service.SupplierService;

import java.util.List;

public class SupplierController {
    private final SupplierService service;

    // Constructor: Inject SupplierService để xử lý logic liên quan đến nhà cung cấp
    public SupplierController(SupplierService service) {
        this.service = service;
    }

    // Lấy toàn bộ danh sách nhà cung cấp
    public List<Supplier> getAllSuppliers() {
        return service.getAllSuppliers();
    }

    // Tìm kiếm nhà cung cấp theo từ khóa (có thể theo tên, mã, số điện thoại,...)
    public List<Supplier> searchSuppliers(String keyword) {
        return service.searchSuppliers(keyword);
    }

    // Lấy thông tin một nhà cung cấp theo ID
    public Supplier getSupplierById(Long id) {
        return service.getSupplierById(id);
    }

    // Tạo mới một nhà cung cấp
// code: mã nhà cung cấp
// name: tên nhà cung cấp
// phone: số điện thoại
// address: địa chỉ
// active: trạng thái hoạt động (true: còn hợp tác, false: ngừng)
    public Supplier createSupplier(String code, String name, String phone, String address, boolean active) {
        return service.createSupplier(code, name, phone, address, active);
    }

    // Cập nhật thông tin nhà cung cấp theo ID
    public Supplier updateSupplier(Long id, String code, String name, String phone, String address, boolean active) {
        return service.updateSupplier(id, code, name, phone, address, active);
    }

    // Xóa nhà cung cấp theo ID
    public void deleteSupplier(Long id) {
        service.deleteSupplier(id);
    }
}