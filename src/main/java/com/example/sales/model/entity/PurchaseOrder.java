package com.example.sales.model.entity;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;
// Entity đại diện cho bảng đơn nhập hàng
@Entity
@Table(name = "purchase_orders")
public class PurchaseOrder {

    // Khóa chính (tự tăng)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Mã đơn nhập (duy nhất)
    @Column(name = "order_code", unique = true)
    private String orderCode;

    // Ngày nhập hàng
    @Column(name = "order_date", nullable = false)
    private java.time.LocalDate orderDate;

    // Tổng tiền đơn nhập
    @Column(name = "total_amount", nullable = false, precision = 14, scale = 2)
    private java.math.BigDecimal totalAmount;

    // Nhà cung cấp (n-1)
    @ManyToOne
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    // Nhân viên thực hiện (n-1)
    @ManyToOne
    @JoinColumn(name = "employee_id")
    private Employee employee;

    // Danh sách chi tiết đơn nhập (1-n)
    @OneToMany(mappedBy = "order", fetch = FetchType.LAZY)
    private List<PurchaseOrderDetail> details = new ArrayList<>();

    // Constructor rỗng
    public PurchaseOrder() {}

    // Constructor với mã đơn
    public PurchaseOrder(String orderCode) {
        this.orderCode = orderCode;
    }

    public Long getId() { return id; }
    public String getOrderCode() { return orderCode; }
    public java.time.LocalDate getOrderDate() { return orderDate; }
    public java.math.BigDecimal getTotalAmount() { return totalAmount; }
    public Supplier getSupplier() { return supplier; }
    public Employee getEmployee() { return employee; }

    // Lấy danh sách chi tiết đơn nhập
    public List<PurchaseOrderDetail> getDetails() { return details; }

    public void setId(Long id) { this.id = id; }
    public void setOrderCode(String orderCode) { this.orderCode = orderCode; }
    public void setOrderDate(java.time.LocalDate orderDate) { this.orderDate = orderDate; }
    public void setTotalAmount(java.math.BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    public void setSupplier(Supplier supplier) { this.supplier = supplier; }
    public void setEmployee(Employee employee) { this.employee = employee; }

    // Gán danh sách chi tiết đơn nhập
    public void setDetails(List<PurchaseOrderDetail> details) { this.details = details; }

    // Hiển thị mã đơn
    @Override
    public String toString() {
        return orderCode;
    }

    // So sánh theo ID
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PurchaseOrder that)) return false;
        return id != null && id.equals(that.id);
    }

    // HashCode theo class
    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}