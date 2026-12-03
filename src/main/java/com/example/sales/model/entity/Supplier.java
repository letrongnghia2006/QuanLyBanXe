package com.example.sales.model.entity;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

// Entity đại diện cho nhà cung cấp
@Entity
@Table(name = "suppliers")
public class Supplier {

    // Khóa chính (tự tăng)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Mã nhà cung cấp (duy nhất)
    @Column(name = "supplier_code", nullable = false, unique = true)
    private String supplierCode;

    // Tên nhà cung cấp
    @Column(name = "supplier_name", nullable = false, length = 150)
    private String supplierName;

    // Địa chỉ
    @Column(length = 255)
    private String address;

    // Số điện thoại
    @Column(length = 20)
    private String phone;

    // Trạng thái hoạt động
    @Column(length = 255)
    private Boolean active;

    // Danh sách đơn nhập từ nhà cung cấp (1-n)
    @OneToMany(mappedBy = "supplier", fetch = FetchType.LAZY)
    private List<PurchaseOrder> purchaseOrders = new ArrayList<>();

    // Constructor rỗng
    public Supplier() {}

    // Constructor với mã và tên nhà cung cấp
    public Supplier(String supplierCode, String supplierName) {
        this.supplierCode = supplierCode;
        this.supplierName = supplierName;
    }

    public Long getId() { return id; }
    public String getSupplierCode() { return supplierCode; }
    public String getSupplierName() { return supplierName; }
    public String getAddress() { return address; }
    public String getPhone() { return phone; }

    // Lấy danh sách đơn nhập
    public List<PurchaseOrder> getPurchaseOrders() { return purchaseOrders; }

    public void setId(Long id) { this.id = id; }
    public void setSupplierCode(String supplierCode) { this.supplierCode = supplierCode; }
    public void setSupplierName(String supplierName) { this.supplierName = supplierName; }
    public void setAddress(String address) { this.address = address; }
    public void setPhone(String phone) { this.phone = phone; }

    // Gán danh sách đơn nhập
    public void setPurchaseOrders(List<PurchaseOrder> purchaseOrders) { this.purchaseOrders = purchaseOrders; }

    // Hiển thị dạng: mã - tên
    @Override
    public String toString() {
        return supplierCode + " - " + supplierName;
    }

    // So sánh theo ID
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Supplier that)) return false;
        return id != null && id.equals(that.id);
    }

    // HashCode theo class
    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    // Lấy trạng thái hoạt động
    public Boolean getActive() {
        return this.active;
    }
}
