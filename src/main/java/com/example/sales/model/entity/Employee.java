package com.example.sales.model.entity;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;
// Entity đại diện cho bảng nhân viên
@Entity
@Table(name = "employees")
public class Employee {

    // Khóa chính (tự tăng)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Mã nhân viên (duy nhất)
    @Column(name = "employee_code", nullable = false, unique = true, length = 20)
    private String employeeCode;

    // Tên nhân viên
    @Column(name = "employee_name", nullable = false, length = 150)
    private String fullName;

    // Chức vụ
    @Column(length = 100)
    private String position;

    // Số điện thoại
    @Column(length = 20)
    private String phone;

    // Trạng thái hoạt động
    @Column(length = 100)
    private Boolean active;

    // Quan hệ 1-n: nhân viên bán hàng → nhiều đơn bán
    @OneToMany(mappedBy = "employee", fetch = FetchType.LAZY)
    private List<SalesOrder> salesOrders = new ArrayList<>();

    // Quan hệ 1-n: nhân viên nhập hàng → nhiều đơn nhập
    @OneToMany(mappedBy = "employee", fetch = FetchType.LAZY)
    private List<PurchaseOrder> purchaseOrders = new ArrayList<>();

    // Constructor rỗng
    public Employee() {}

    // Constructor khởi tạo mã và tên
    public Employee(String employeeCode, String fullName) {
        this.employeeCode = employeeCode;
        this.fullName = fullName;
    }

    public Long getId() { return id; }
    public String getEmployeeCode() { return employeeCode; }
    public String getFullName() { return fullName; }
    public String getPosition() { return position; }
    public String getPhone() { return phone; }

    // Lấy danh sách đơn bán
    public List<SalesOrder> getSalesOrders() { return salesOrders; }

    // Lấy danh sách đơn nhập
    public List<PurchaseOrder> getPurchaseOrders() { return purchaseOrders; }

    // Lấy trạng thái hoạt động
    public Boolean getActive() {
        return this.active;
    }

    public void setId(Long id) { this.id = id; }
    public void setEmployeeCode(String employeeCode) { this.employeeCode = employeeCode; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public void setPosition(String position) { this.position = position; }
    public void setPhone(String phone) { this.phone = phone; }

    // Gán danh sách đơn bán
    public void setSalesOrders(List<SalesOrder> salesOrders) { this.salesOrders = salesOrders; }

    // Gán danh sách đơn nhập
    public void setPurchaseOrders(List<PurchaseOrder> purchaseOrders) { this.purchaseOrders = purchaseOrders; }

    // Hiển thị dạng: mã - tên
    @Override
    public String toString() {
        return employeeCode + " - " + fullName;
    }

    // So sánh theo ID
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Employee that)) return false;
        return id != null && id.equals(that.id);
    }

    // HashCode theo class
    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
