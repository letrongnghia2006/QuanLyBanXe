package com.example.sales.service;

import com.example.sales.model.entity.Warranty;

import java.util.List;

public interface WarrantyService {


    // Lấy tất cả thông tin bảo hành
    List<Warranty> getAllWarranties();

    // Lấy thông tin bảo hành theo ID
    Warranty getWarrantyById(Long id);

    // Lấy thông tin bảo hành theo số serial
    Warranty getBySerialNumber(String serialNumber);

    // Tạo mới bảo hành cho sản phẩm
    Warranty createWarranty(Long productId,
                            Long orderId,
                            String serialNumber,
                            Integer duration,
                            java.time.LocalDate activatedDate);

    // Cập nhật thông tin bảo hành theo ID
    Warranty updateWarranty(Long id,
                            String serialNumber,
                            Integer duration,
                            java.time.LocalDate activatedDate);

    // Xóa bảo hành theo ID
    void deleteWarranty(Long id);
}