package com.example.sales.model.entity;
import jakarta.persistence.*;

import java.math.BigDecimal;
// Entity đại diện cho chi tiết đơn nhập hàng
@Entity
@Table(name = "purchase_order_details")
public class PurchaseOrderDetail {

    // Khóa chính (tự tăng)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Đơn nhập hàng (n-1)
    @ManyToOne
    @JoinColumn(name = "purchase_order_id")
    private PurchaseOrder order;

    // Sản phẩm/xe nhập (n-1)
    @ManyToOne
    @JoinColumn(name = "vehicle_id")
    private Vehicles vehicles;

    // Số lượng
    @Column(nullable = false)
    private Integer quantity;

    // Giá đơn vị
    @Column(name = "unit_price", nullable = false, precision = 12, scale = 2)
    private java.math.BigDecimal unitPrice;

    // Thành tiền (quantity * unitPrice)
    @Column(name = "lineTotal",insertable = false, updatable = false, precision = 12, scale = 2)
    private BigDecimal lineTotal;

    // Constructor rỗng
    public PurchaseOrderDetail() {}

    // Constructor khởi tạo số lượng và giá đơn vị
    public PurchaseOrderDetail(Integer quantity, java.math.BigDecimal unitPrice) {
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public Long getId() { return id; }
    public Integer getQuantity() { return quantity; }
    public java.math.BigDecimal getUnitPrice() { return unitPrice; }
    public PurchaseOrder getOrder() { return order; }

    // Lấy sản phẩm
    public Vehicles getProduct() { return vehicles; }

    public void setId(Long id) { this.id = id; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public void setUnitPrice(java.math.BigDecimal unitPrice) { this.unitPrice = unitPrice; }
    public void setOrder(PurchaseOrder order) { this.order = order; }

    // Gán sản phẩm
    public void setProduct(Vehicles vehicles) { this.vehicles = vehicles; }

    // Hiển thị dạng ImportDetail#ID
    @Override
    public String toString() {
        return "ImportDetail#" + id;
    }

    // So sánh theo ID
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PurchaseOrderDetail that)) return false;
        return id != null && id.equals(that.id);
    }

    // HashCode theo class
    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    // Getter/Setter bổ sung
    public void setPurchaseOrder(PurchaseOrder order) { this.order = order; }
    public PurchaseOrder getPurchaseOrder() { return this.order; }

    public void setLineTotal(BigDecimal lineTotal) { this.lineTotal = lineTotal; }
    public BigDecimal getLineTotal() { return this.lineTotal; }
}