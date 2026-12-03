package com.example.sales.model.entity;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;
// Entity đại diện cho bảng đơn bán hàng
@Entity
@Table(name = "sales_orders")
public class SalesOrder {

    // Khóa chính (tự tăng)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Mã đơn bán (duy nhất)
    @Column(name = "order_code", unique = true)
    private String orderCode;

    // Ngày lập đơn
    @Column(name = "order_date", nullable = false)
    private java.time.LocalDate orderDate;

    // Tổng tiền đơn (mặc định 0)
    @Column(name = "total_amount", nullable = false, precision = 14, scale = 2)
    private java.math.BigDecimal totalAmount = java.math.BigDecimal.ZERO;

    // Khách hàng (n-1)
    @ManyToOne
    @JoinColumn(name = "customer_id")
    private Customer customer;

    // Nhân viên thực hiện (n-1)
    @ManyToOne
    @JoinColumn(name = "employee_id")
    private Employee employee;

    // Danh sách chi tiết đơn bán (1-n)
    @OneToMany(mappedBy = "order", fetch = FetchType.LAZY)
    private List<SalesOrderDetail> details = new ArrayList<>();

    // Constructor rỗng
    public SalesOrder() {}

    // Constructor với mã đơn
    public SalesOrder(String orderCode) {
        this.orderCode = orderCode;
    }

    public Long getId() { return id; }
    public String getOrderCode() { return orderCode; }
    public java.time.LocalDate getOrderDate() { return orderDate; }
    public java.math.BigDecimal getTotalAmount() { return totalAmount; }
    public Customer getCustomer() { return customer; }
    public Employee getEmployee() { return employee; }

    // Lấy danh sách chi tiết đơn bán
    public List<SalesOrderDetail> getDetails() { return details; }

    public void setId(Long id) { this.id = id; }
    public void setOrderCode(String orderCode) { this.orderCode = orderCode; }
    public void setOrderDate(java.time.LocalDate orderDate) { this.orderDate = orderDate; }
    public void setTotalAmount(java.math.BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    public void setCustomer(Customer customer) { this.customer = customer; }
    public void setEmployee(Employee employee) { this.employee = employee; }

    // Gán danh sách chi tiết đơn bán
    public void setDetails(List<SalesOrderDetail> details) { this.details = details; }

    // Hiển thị mã đơn
    @Override
    public String toString() {
        return orderCode;
    }

    // So sánh theo ID
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SalesOrder that)) return false;
        return id != null && id.equals(that.id);
    }

    // HashCode theo class
    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}