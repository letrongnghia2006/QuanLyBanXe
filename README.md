# QuanLyBanXe — Hệ Thống Quản Lý Cửa Hàng Bán Xe (MIS)

Ứng dụng quản lý cửa hàng kinh doanh xe máy viết bằng **Java Swing**, áp dụng kiến trúc phân tầng **MVC – Service – DAO**, kết hợp **Hibernate ORM (Jakarta Persistence)** và **MySQL** để quản lý danh mục, tồn kho, nhập/bán hàng, bảo hành, xuất hóa đơn PDF và thống kê doanh thu.

---

## Mục lục

- [Tính năng chính](#tính-năng-chính)
- [Công nghệ sử dụng](#công-nghệ-sử-dụng)
- [Kiến trúc & cấu trúc thư mục](#kiến-trúc--cấu-trúc-thư-mục)
- [Cơ sở dữ liệu](#cơ-sở-dữ-lệu)
- [Hướng dẫn cài đặt & chạy dự án](#hướng-dẫn-cài-đặt--chạy-dự-án)
- [Thông tin đăng nhập mặc định](#thông-tin-đăng-nhập-mặc-định)

---

## Tính năng chính

1. **Đăng nhập hệ thống (`LoginDialog`)**
   - Xác thực tài khoản quản trị trước khi khởi tạo giao diện chính `MainFrame`.

2. **Quản lý danh mục & đối tác (`DANH MỤC`)**
   - **Danh mục xe (`CategoryManagementPanel`)**: Quản lý loại xe và hãng sản xuất.
   - **Phương tiện (`VehiclesPanel`)**: Quản lý thông tin xe (SKU, tên xe, loại xe, màu sắc, đơn giá, tồn kho, trạng thái hoạt động) và tìm kiếm theo từ khóa/SKU.
   - **Khách hàng (`CustomerManagementPanel`)**: Quản lý thông tin khách hàng, số điện thoại, địa chỉ, CCCD.
   - **Nhân viên (`EmployeeManagementPanel`)**: Quản lý thông tin nhân viên và chức vụ.
   - **Nhà cung cấp (`SupplierManagementPanel`)**: Quản lý danh sách nhà cung cấp.

3. **Quản lý nhập hàng, bán hàng & tồn kho (`GIAO DỊCH`)**
   - **Nhập hàng & Chi tiết nhập (`PurchaseOrderManagementPanel`, `PurchaseOrderDetailManagementPanel`)**: Tạo đơn nhập từ nhà cung cấp, thêm/sửa/xóa chi tiết nhập; tự động cộng/điều chỉnh số lượng tồn kho (`stock_qty`) và tính lại tổng tiền đơn nhập.
   - **Bán hàng & Chi tiết bán (`SalesOrderManagementPanel`, `SalesOrderDetailManagementPanel`)**: Lập hóa đơn bán xe cho khách hàng; kiểm tra tồn kho trước khi bán, tự động trừ/hoàn tồn kho và cập nhật tổng tiền đơn bán.
   - **Bảo hành (`WarrantyPanel`)**: Quản lý thông tin bảo hành gắn với đơn bán, phương tiện, số khung/serial duy nhất, thời hạn và ngày kích hoạt.

4. **Xuất hóa đơn PDF (`SalesInvoicePdfExporter`)**
   - Hỗ trợ xuất hóa đơn bán xe khổ A4 bằng **iTextPDF** (hỗ trợ tiếng Việt UTF-8, bảng chi tiết sản phẩm, tổng tiền và chữ ký) ngay từ nút **Xuất PDF** trong màn hình **Chi tiết bán**.
   - File hóa đơn được lưu tại `invoices/HD-<mã_đơn>.pdf` và tự động mở sau khi xuất.

5. **Thống kê kinh doanh (`StatisticPanel`)**
   - Lọc giao dịch bán/nhập theo khoảng ngày (`yyyy-MM-dd`).
   - Tổng hợp **Tổng doanh thu (Bán)**, **Tổng tiền nhập (Mua)**, **Lợi nhuận gộp** và bảng lịch sử giao dịch chi tiết.

---

## Công nghệ sử dụng

| Thành phần | Công nghệ / Thư viện | Phiên bản |
|---|---|---|
| Ngôn ngữ | Java (JDK) | 17 |
| Giao diện Desktop | Java Swing (`CardLayout`, custom Sidebar) | Built-in |
| Quản lý Build & Dependency | Apache Maven | - |
| ORM & Persistence | Hibernate ORM / Jakarta Persistence API | 7.3.0.Final / 3.2.0 |
| Cơ sở dữ liệu | MySQL (`mysql-connector-j`) | 8.3.0 |
| Xuất hóa đơn PDF | iTextPDF | 5.5.13.3 |
| Logging | SLF4J Simple | 2.0.17 |
| Look & Feel (dependency) | FlatLaf | 3.2 |

---

## Kiến trúc & cấu trúc thư mục

Dự án được tổ chức theo mô hình phân tầng rõ ràng:

```text
View (Swing Panels) ──▶ Controller ──▶ Service ──▶ DAO (JPA/JPQL) ──▶ MySQL
```

```text
sale/
├── Database/
│   └── QuanLyBanXe.sql                 # Script tạo CSDL `sales` (10 bảng + dữ liệu mẫu)
├── pom.xml                             # Cấu hình Maven & dependencies
└── src/main/
    ├── java/com/example/sales/
    │   ├── MainApp.java                # Điểm khởi chạy ứng dụng, khởi tạo DI thủ công
    │   ├── MainFrame.java              # Cửa sổ chính với Sidebar & CardLayout
    │   ├── LoginDialog.java            # Hộp thoại đăng nhập
    │   ├── SalesInvoicePdfExporter.java# Bộ xuất hóa đơn bán hàng PDF (iTextPDF)
    │   ├── config/
    │   │   └── JpaUtil.java            # Quản lý EntityManagerFactory (`salesPU`)
    │   ├── controller/                 # 11 Controller điều phối giữa View và Service
    │   ├── dao/ & dao/impl/            # 11 DAO thực thi truy vấn JPA / JPQL
    │   ├── service/ & service/impl/    # 11 Service xử lý nghiệp vụ, validate, tồn kho
    │   ├── model/
    │   │   ├── entity/                 # 10 JPA Entities ánh xạ bảng MySQL
    │   │   └── dto/                    # DTO phục vụ thống kê & báo cáo
    │   └── view/                       # 11 JPanel quản lý chức năng & thống kê
    └── resources/
        ├── Icons/                      # Bộ icon cho thanh điều hướng
        └── META-INF/
            └── persistence.xml         # Cấu hình kết nối Hibernate & MySQL
```

---

## Cơ sở dữ liệu

File [`Database/QuanLyBanXe.sql`](Database/QuanLyBanXe.sql) khởi tạo cơ sở dữ liệu `sales` (charset `utf8mb4`) gồm **10 bảng** có đầy đủ khóa ngoại, ràng buộc `UNIQUE`, `CHECK` và cột tính toán tự động (`lineTotal`):

- `employees` — Nhân viên
- `suppliers` — Nhà cung cấp
- `categories` — Danh mục / loại xe
- `vehicles` — Phương tiện (SKU, đơn giá, tồn kho)
- `customers` — Khách hàng
- `purchase_orders` & `purchase_order_details` — Đơn nhập hàng & chi tiết đơn nhập
- `sales_orders` & `sales_order_details` — Đơn bán hàng & chi tiết đơn bán
- `warranties` — Bảo hành xe theo đơn bán và số khung

---

## Hướng dẫn cài đặt & chạy dự án

### Yêu cầu môi trường
- **JDK 17** trở lên
- **MySQL Server** (đang chạy trên cổng `3306`)
- **Apache Maven** (hoặc dùng Maven tích hợp trong IntelliJ IDEA)
- *Lưu ý xuất PDF*: `SalesInvoicePdfExporter` đang dùng font hệ thống `c:/windows/fonts/arial.ttf` trên Windows; nếu chạy trên macOS/Linux cần cập nhật lại đường dẫn font tương ứng.

### Các bước thực hiện

1. **Clone repository**
   ```bash
   git clone https://github.com/letrongnghia2006/QuanLyBanXe.git
   cd QuanLyBanXe
   ```

2. **Khởi tạo cơ sở dữ liệu MySQL**
   - Mở MySQL Workbench / CLI và chạy toàn bộ script:
     ```sql
     source Database/QuanLyBanXe.sql;
     ```

3. **Cấu hình kết nối Database**
   - Kiểm tra và cập nhật `user` / `password` MySQL trong [`src/main/resources/META-INF/persistence.xml`](src/main/resources/META-INF/persistence.xml):
     ```xml
     <property name="jakarta.persistence.jdbc.url"
               value="jdbc:mysql://localhost:3306/sales?useSSL=false&amp;serverTimezone=Asia/Ho_Chi_Minh&amp;allowPublicKeyRetrieval=true"/>
     <property name="jakarta.persistence.jdbc.user" value="root"/>
     <property name="jakarta.persistence.jdbc.password" value="your_password"/>
     ```

4. **Build và chạy ứng dụng**
   - Qua IDE (IntelliJ IDEA): Mở project Maven và chạy hàm `main` trong `com.example.sales.MainApp`.
   - Hoặc qua Maven CLI:
     ```bash
     mvn compile
     mvn exec:java -Dexec.mainClass="com.example.sales.MainApp"
     ```

---

## Thông tin đăng nhập mặc định

- **Tên đăng nhập:** `admin`
- **Mật khẩu:** `123`
