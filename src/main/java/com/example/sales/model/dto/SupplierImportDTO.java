package com.example.sales.model.dto;

public record SupplierImportDTO(
        String maNCC,
        String tenNCC,
        java.math.BigDecimal tongTienNhap
) {}