package com.example.sales.model.dto;

public record SalesOrderDTO(
        String maHDB,
        java.time.LocalDate ngayBan,
        String tenKH,
        String tenNV,
        java.math.BigDecimal tongTien
) {}