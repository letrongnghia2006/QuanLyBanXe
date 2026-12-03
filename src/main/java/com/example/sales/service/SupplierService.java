package com.example.sales.service;

import com.example.sales.model.entity.Supplier;

import java.util.List;

public interface SupplierService {
    // Lấy tất cả nhà cung cấp
    List<Supplier> getAllSuppliers();

    // Tìm kiếm nhà cung cấp theo từ khóa (ví dụ: tên hoặc mã nhà cung cấp)
    List<Supplier> searchSuppliers(String keyword);

    // Lấy thông tin nhà cung cấp theo ID
    Supplier getSupplierById(Long id);

    // Tạo nhà cung cấp mới với thông tin cơ bản
    Supplier createSupplier(String supplierCode,
                            String supplierName,
                            String phone,
                            String address,
                            Boolean active);

    // Cập nhật thông tin nhà cung cấp theo ID
    Supplier updateSupplier(Long id,
                            String supplierCode,
                            String supplierName,
                            String phone,
                            String address,
                            Boolean active);

    // Xóa nhà cung cấp theo ID
    void deleteSupplier(Long id);
}