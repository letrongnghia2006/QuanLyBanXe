package com.example.sales.model.entity;
import jakarta.persistence.*;

import java.math.BigDecimal;
// Entity đại diện cho chi tiết đơn bán hàng
@Entity
@Table(name = "sales_order_details")
public class SalesOrderDetail {

    // Khóa chính (tự tăng)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Đơn bán (n-1)
    @ManyToOne
    @JoinColumn(name = "sales_order_id")
    private SalesOrder order;

    // Sản phẩm/xe bán (n-1)
    @ManyToOne
    @JoinColumn(name = "vehicle_id")
    private Vehicles vehicles;

    // Số lượng sản phẩm
    @Column(nullable = false)
    private Integer quantity;

    // Giá đơn vị
    @Column(name = "unit_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;

    // Thành tiền (quantity * unitPrice)
    @Column(name = "lineTotal",insertable = false, updatable = false, precision = 12, scale = 2)
    private BigDecimal lineTotal;

    // Constructor rỗng
    public SalesOrderDetail() {}

    // Constructor với số lượng và giá đơn vị, tự tính lineTotal
    public SalesOrderDetail(Integer quantity, BigDecimal unitPrice) {
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        calculateLineTotal();
    }

    // ===== GETTER =====
    public Long getId() { return id; }
    public Integer getQuantity() { return quantity; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public SalesOrder getOrder() { return order; }
    public Vehicles getVehicles() { return vehicles; }
    public BigDecimal getLineTotal() { return lineTotal; }

    // ===== SETTER =====
    public void setId(Long id) { this.id = id; }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
        calculateLineTotal(); // tự động tính lineTotal
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
        calculateLineTotal(); // tự động tính lineTotal
    }

    public void setOrder(SalesOrder order) { this.order = order; }
    public void setVehicles(Vehicles vehicles) { this.vehicles = vehicles; }
    public void setLineTotal(BigDecimal lineTotal) { this.lineTotal = lineTotal; }

    // ===== BUSINESS LOGIC =====
    // Tính thành tiền = unitPrice * quantity
    public void calculateLineTotal() {
        if (unitPrice != null && quantity != null) {
            this.lineTotal = unitPrice.multiply(BigDecimal.valueOf(quantity));
        }
    }

    // ===== OVERRIDE =====
    @Override
    public String toString() {
        return "Detail#" + id;
    }

    // So sánh theo ID
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SalesOrderDetail that)) return false;
        return id != null && id.equals(that.id);
    }

    // HashCode theo class
    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    // Getter/Setter bổ sung cho tên khác
    public SalesOrder getSalesOrder() { return this.order; }
    public void setSalesOrder(SalesOrder order) { this.order = order; }
}
