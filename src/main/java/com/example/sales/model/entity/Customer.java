package com.example.sales.model.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

// Entity đại diện cho bảng khách hàng
@Entity
@Table(name = "customers")
public class Customer {

    // Khóa chính (tự tăng)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Mã khách hàng (duy nhất)
    @Column(name = "customer_code", nullable = false, unique = true, length = 20)
    private String customerCode;

    // Tên khách hàng
    @Column(name = "customer_name", nullable = false, length = 150)
    private String fullName;

    // Số điện thoại
    @Column(length = 20)
    private String phone;

    // Địa chỉ
    @Column(length = 255)
    private String address;

    // Trạng thái hoạt động (mặc định true)
    @Column(nullable = false)
    private Boolean active = true;

    // Quan hệ 1-n: một khách hàng có nhiều đơn hàng
    @OneToMany(mappedBy = "customer", fetch = FetchType.LAZY)
    private List<SalesOrder> orders = new ArrayList<>();

    // ===== CONSTRUCTOR =====
    public Customer() {}

    // Constructor khởi tạo mã và tên
    public Customer(String customerCode, String fullName) {
        this.customerCode = customerCode;
        this.fullName = fullName;
    }

    // ===== GETTER =====
    public Long getId() { return id; }
    public String getCustomerCode() { return customerCode; }
    public String getFullName() { return fullName; }
    public String getPhone() { return phone; }
    public String getAddress() { return address; }
    public Boolean getActive() { return active; }

    // Lấy danh sách đơn hàng của khách
    public List<SalesOrder> getOrders() { return orders; }

    // ===== SETTER =====
    public void setId(Long id) { this.id = id; }
    public void setCustomerCode(String customerCode) { this.customerCode = customerCode; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setAddress(String address) { this.address = address; }
    public void setActive(Boolean active) { this.active = active; }

    // Gán danh sách đơn hàng
    public void setOrders(List<SalesOrder> orders) { this.orders = orders; }

    // Hiển thị dạng: mã - tên
    @Override
    public String toString() {
        return customerCode + " - " + fullName;
    }

    // So sánh theo ID
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Customer that)) return false;
        return id != null && Objects.equals(id, that.id);
    }

    // HashCode theo class
    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

}