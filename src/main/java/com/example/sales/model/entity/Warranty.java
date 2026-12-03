package com.example.sales.model.entity;
import jakarta.persistence.*;


// Đánh dấu đây là một Entity (bảng trong cơ sở dữ liệu)
@Entity
// Liên kết Entity này với bảng "warranties" trong cơ sở dữ liệu
@Table(name = "warranties")
public class Warranty {

    // Khóa chính của bảng, tự động tăng giá trị (IDENTITY)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Số khung (chassis number) của xe, duy nhất, không được null, tối đa 100 ký tự
    @Column(name = "chassis_number", nullable = false, unique = true, length = 100)
    private String serialNumber;

    // Thời gian bảo hành (số tháng), không được null
    // Lưu ý: unique = true thường không cần với duration, nếu muốn nhiều xe cùng thời gian bảo hành
    @Column(name = "warranty_months", nullable = false, unique = true, length = 100)
    private Integer duration;

    // Ngày kích hoạt bảo hành (có thể null nếu chưa kích hoạt)
    @Column(name = "activation_date")
    private java.time.LocalDate activatedDate;

    // Mối quan hệ nhiều-sang-một với SalesOrder (một đơn hàng có thể có nhiều bảo hành)
    @ManyToOne
    @JoinColumn(name = "sales_order_id")
    private SalesOrder order;

    // Mối quan hệ nhiều-sang-một với Vehicles (một xe có thể có nhiều bảo hành?)
    @ManyToOne
    @JoinColumn(name = "vehicle_id")
    private Vehicles vehicles;

    // Constructor mặc định (cần cho JPA)
    public Warranty() {}

    // Constructor tiện lợi với serialNumber
    public Warranty(String serialNumber) {
        this.serialNumber = serialNumber;
    }

    // --- GETTERS ---
    public Long getId() { return id; }
    public String getSerialNumber() { return serialNumber; }
    public Integer getDuration() { return duration; }
    public java.time.LocalDate getActivatedDate() { return activatedDate; }
    public SalesOrder getOrder() { return order; }
    public Vehicles getProduct() { return vehicles; }

    // --- SETTERS ---
    public void setId(Long id) { this.id = id; }
    public void setSerialNumber(String serialNumber) { this.serialNumber = serialNumber; }
    public void setDuration(Integer duration) { this.duration = duration; }
    public void setActivatedDate(java.time.LocalDate activatedDate) { this.activatedDate = activatedDate; }
    public void setOrder(SalesOrder order) { this.order = order; }
    public void setProduct(Vehicles vehicles) { this.vehicles = vehicles; }
    public void setSalesOrder(SalesOrder order) { this.order = order; }

    // --- PHƯƠNG THỨC TIỆN ÍCH ---
    // Trả về số khung (serial number) làm thông tin cơ bản của bảo hành
    @Override
    public String toString() {
        return serialNumber;
    }

    // So sánh hai đối tượng Warranty dựa trên ID
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Warranty that)) return false;
        return id != null && id.equals(that.id);
    }

    // Hash code dựa trên class, đảm bảo tính nhất quán với equals
    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}