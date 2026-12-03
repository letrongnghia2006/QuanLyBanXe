package com.example.sales.dao;

import com.example.sales.model.entity.Warranty;

import java.util.List;
import java.util.Optional;

public interface WarrantyDAO {
    // Lấy tất cả bảo hành
    List<Warranty> findAll();

    // Tìm bảo hành theo ID
    Optional<Warranty> findById(Long id);

    // Tìm theo số serial
    Optional<Warranty> findBySerialNumber(String serialNumber);

    // Lấy bảo hành theo sản phẩm
    List<Warranty> findByProductId(Long productId);

    // Thêm mới bảo hành
    Warranty save(Warranty warranty);

    // Cập nhật bảo hành
    Warranty update(Warranty warranty);

    // Xóa bảo hành theo ID
    void deleteById(Long id);

    // Kiểm tra serial tồn tại
    boolean existsBySerialNumber(String serialNumber);
}