package com.example.sales.model.entity;
import jakarta.persistence.*;

// Đánh dấu đây là một Entity (bảng trong cơ sở dữ liệu)
@Entity
// Liên kết Entity này với bảng "vehicles" trong cơ sở dữ liệu
@Table(name = "vehicles")
public class Vehicles {

    // Khóa chính của bảng, tự động tăng giá trị (IDENTITY)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Mã sản phẩm (SKU), duy nhất, không được trùng
    @Column(name = "sku", unique = true)
    private String sku;

    // Tên sản phẩm, không được để trống, tối đa 150 ký tự
    @Column(name = "vehicle_name", nullable = false, length = 150)
    private String productName;

    // Màu sắc sản phẩm, tối đa 50 ký tự
    @Column(length = 50)
    private String color;

    // Giá sản phẩm, không được để trống, định dạng BigDecimal với 12 chữ số và 2 chữ số thập phân
    @Column(name = "unit_price" , nullable = false, precision = 12, scale = 2)
    private java.math.BigDecimal unit_price;

    // Số lượng tồn kho, không được để trống
    @Column(name = "stock_qty", nullable = false)
    private Integer stockQty;

    // Mối quan hệ nhiều-sang-một với bảng Category
    // Liên kết thông qua khóa ngoại "category_id"
    @ManyToOne
    @JoinColumn(name = "category_id")
    private Category category;

    // Trạng thái hoạt động của xe (true: hoạt động, false: ngưng bán)
    private Boolean active;

    // Constructor mặc định (cần cho JPA)
    public Vehicles() {}

    // Constructor tiện lợi chỉ với SKU và tên sản phẩm
    public Vehicles(String sku, String productName) {
        this.sku = sku;
        this.productName = productName;
    }

    // --- GETTERS ---
    public Long getId() { return id; }
    public String getSku() { return sku; }
    public String getProductName() { return productName; }
    public String getColor() { return color; }
    public java.math.BigDecimal getPrice() { return unit_price; }
    public Integer getStockQty() { return stockQty; }
    public Category getCategory() { return category; }
    public Object getActive() { return this.active; }

    // --- SETTERS ---
    public void setId(Long id) { this.id = id; }
    public void setSku(String sku) { this.sku = sku; }
    public void setProductName(String productName) { this.productName = productName; }
    public void setColor(String color) { this.color = color; }
    public void setPrice(java.math.BigDecimal price) { this.unit_price = price; }
    public void setStockQty(Integer stockQty) { this.stockQty = stockQty; }
    public void setCategory(Category category) { this.category = category; }
    public void setActive(Boolean active) { this.active = active; }

    // --- PHƯƠNG THỨC TIỆN ÍCH ---
    // Trả về thông tin cơ bản của sản phẩm (SKU - tên sản phẩm)
    @Override
    public String toString() {
        return sku + " - " + productName;
    }

    // So sánh hai đối tượng Vehicles dựa trên ID
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Vehicles that)) return false;
        return id != null && id.equals(that.id);
    }

    // Hash code dựa trên class, đảm bảo tính nhất quán với equals
    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}