package com.example.sales.model.dto;

import java.math.BigDecimal;
import java.time.LocalDate; // Hoặc java.util.Date tùy cấu hình Entity của bạn

public class TransactionDTO {
    private String type;      // "BÁN" hoặc "NHẬP"
    private Long id;          // Mã hóa đơn
    private LocalDate date;   // Ngày giao dịch
    private BigDecimal amount; // Tổng tiền

    // BẮT BUỘC PHẢI CÓ CONSTRUCTOR NÀY CHO JPQL
    public TransactionDTO(String type, Long id, LocalDate date, BigDecimal amount) {
        this.type = type;
        this.id = id;
        this.date = date;
        this.amount = amount;
    }

    // Getters và Setters...
    public String getType() { return type; }
    public Long getId() { return id; }
    public LocalDate getDate() { return date; }
    public BigDecimal getAmount() { return amount; }
}
