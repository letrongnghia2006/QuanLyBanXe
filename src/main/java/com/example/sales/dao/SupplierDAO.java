package com.example.sales.dao;

import com.example.sales.model.entity.Supplier;

import java.util.List;
import java.util.Optional;

public interface SupplierDAO {
    // Lấy tất cả nhà cung cấp
    List<Supplier> findAll();

    // Tìm nhà cung cấp theo ID
    Optional<Supplier> findById(Long id);

    // Tìm nhà cung cấp theo mã
    Optional<Supplier> findByCode(String supplierCode);

    // Tìm kiếm nhà cung cấp theo từ khóa
    List<Supplier> searchByKeyword(String keyword);

    // Thêm mới nhà cung cấp
    Supplier save(Supplier supplier);

    // Cập nhật nhà cung cấp
    Supplier update(Supplier supplier);

    // Xóa nhà cung cấp theo ID
    void deleteById(Long id);

    // Kiểm tra mã nhà cung cấp đã tồn tại chưa
    boolean existsByCode(String supplierCode);
}