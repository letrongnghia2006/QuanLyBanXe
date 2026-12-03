package com.example.sales.model.entity;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;
//Entity dùng để ánh xạ (mapping) giữa object Java và bảng trong database
// Entity đại diện cho bảng danh mục sản phẩm
@Entity
@Table(name = "categories")
public class Category {

    // Khóa chính (tự tăng)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Mã danh mục (duy nhất)
    @Column(name = "category_code", unique = true)
    private String categoryCode;

    // Tên danh mục
    @Column(name = "category_name", nullable = false, length = 150)
    private String categoryName;

    // Hãng sản xuất
    @Column(name = "manufacturer", length = 150)
    private String manufacturer;

    // Trạng thái hoạt động
    @Column(name = "active", length = 150)
    private Boolean active;

    // Quan hệ 1-n: một danh mục có nhiều sản phẩm
    @OneToMany(mappedBy = "category", fetch = FetchType.LAZY)
    private List<Vehicles> vehicles = new ArrayList<>();

    // Constructor rỗng
    public Category() {}


    public Long getId() { return id; }
    public String getCategoryCode() { return categoryCode; }
    public String getCategoryName() { return categoryName; }
    public String getManufacturer() { return manufacturer; }

    // Lấy danh sách sản phẩm thuộc danh mục
    public List<Vehicles> getProducts() { return vehicles; }

    public void setId(Long id) { this.id = id; }
    public void setCategoryCode(String categoryCode) { this.categoryCode = categoryCode; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    public void setManufacturer(String manufacturer) { this.manufacturer = manufacturer; }

    // Gán danh sách sản phẩm cho danh mục
    public void setProducts(List<Vehicles> vehicles) { this.vehicles = vehicles; }

    // Hiển thị dạng: mã - tên
    @Override
    public String toString() {
        return categoryCode + " - " + categoryName;
    }

    // So sánh theo ID
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Category that)) return false;
        return id != null && id.equals(that.id);
    }

    // HashCode theo class
    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    // Setter trạng thái (hiện chưa gán giá trị)
    public void setActive(Boolean active) {
        this.active = active;
    }

    // Getter trạng thái
    public Boolean getActive() {
        return this.active;
    }
}

