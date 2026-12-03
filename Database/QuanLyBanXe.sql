DROP DATABASE IF EXISTS sales;
CREATE DATABASE sales
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;
USE sales;

CREATE TABLE employees (
    id BIGINT NOT NULL AUTO_INCREMENT,
    employee_code VARCHAR(20) NOT NULL,
    employee_name VARCHAR(150) NOT NULL,
    position VARCHAR(100),
    phone VARCHAR(15),

    PRIMARY KEY (id),
    CONSTRAINT uk_employees_code UNIQUE (employee_code),
    CONSTRAINT uk_employees_phone UNIQUE (phone)
) ENGINE=InnoDB;
ALTER TABLE employees
ADD active BOOLEAN DEFAULT true;

CREATE TABLE suppliers (
    id BIGINT NOT NULL AUTO_INCREMENT,
    supplier_code VARCHAR(20) NOT NULL,
    supplier_name VARCHAR(150) NOT NULL,
    address VARCHAR(255),
    phone VARCHAR(15),

    PRIMARY KEY (id),
    CONSTRAINT uk_suppliers_code UNIQUE (supplier_code),
    CONSTRAINT uk_suppliers_phone UNIQUE (phone)
) ENGINE=InnoDB;
ALTER TABLE suppliers
ADD active BOOLEAN DEFAULT true;

CREATE TABLE categories (
    id BIGINT NOT NULL AUTO_INCREMENT,
    category_code VARCHAR(20) NOT NULL,
    category_name VARCHAR(150) NOT NULL,
    manufacturer VARCHAR(100),

    PRIMARY KEY (id),
    CONSTRAINT uk_categories_code UNIQUE (category_code)
) ENGINE=InnoDB;
ALTER TABLE categories
ADD active BOOLEAN DEFAULT true;

CREATE TABLE vehicles (
    id BIGINT NOT NULL AUTO_INCREMENT,
    sku VARCHAR(30) NOT NULL,
    vehicle_name VARCHAR(150) NOT NULL,
    category_id BIGINT NOT NULL,
    color VARCHAR(50),
    unit_price DECIMAL(12,2) NOT NULL DEFAULT 0,
    stock_qty INT NOT NULL DEFAULT 0,
    active BOOLEAN NOT NULL DEFAULT TRUE,

    PRIMARY KEY (id),
    CONSTRAINT uk_vehicles_sku UNIQUE (sku),
    CONSTRAINT fk_vehicles_category FOREIGN KEY (category_id)
        REFERENCES categories(id),

    CONSTRAINT ck_vehicle_price CHECK (unit_price >= 0),
    CONSTRAINT ck_vehicle_stock CHECK (stock_qty >= 0)
) ENGINE=InnoDB;

CREATE TABLE purchase_orders (
    id BIGINT NOT NULL AUTO_INCREMENT,
    order_code VARCHAR(30) NOT NULL,
    order_date DATE NOT NULL,
    employee_id BIGINT NOT NULL,
    supplier_id BIGINT NOT NULL,
    total_amount DECIMAL(14,2) NOT NULL DEFAULT 0,

    PRIMARY KEY (id),
    CONSTRAINT uk_purchase_orders_code UNIQUE (order_code),

    CONSTRAINT fk_po_employee FOREIGN KEY (employee_id)
        REFERENCES employees(id),

    CONSTRAINT fk_po_supplier FOREIGN KEY (supplier_id)
        REFERENCES suppliers(id),

    CONSTRAINT ck_po_total CHECK (total_amount >= 0)
) ENGINE=InnoDB;

CREATE TABLE purchase_order_details (
    id BIGINT NOT NULL AUTO_INCREMENT,
    purchase_order_id BIGINT NOT NULL,
    vehicle_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(12,2) NOT NULL,

    PRIMARY KEY (id),

    CONSTRAINT fk_pod_order FOREIGN KEY (purchase_order_id)
        REFERENCES purchase_orders(id),

    CONSTRAINT fk_pod_vehicle FOREIGN KEY (vehicle_id)
        REFERENCES vehicles(id),

    CONSTRAINT ck_pod_qty CHECK (quantity > 0),
    CONSTRAINT ck_pod_price CHECK (unit_price >= 0)
) ENGINE=InnoDB;
ALTER TABLE purchase_order_details
ADD lineTotal DECIMAL(18,2)
GENERATED ALWAYS AS (quantity * unit_price) VIRTUAL;

CREATE TABLE customers (
    id BIGINT NOT NULL AUTO_INCREMENT,
    customer_code VARCHAR(20) NOT NULL,
    customer_name VARCHAR(150) NOT NULL,
    phone VARCHAR(15),
    address VARCHAR(255),
    citizen_id VARCHAR(20),
    PRIMARY KEY (id),
    CONSTRAINT uk_customers_code UNIQUE (customer_code),
    CONSTRAINT uk_customers_phone UNIQUE (phone),
    CONSTRAINT uk_customers_cccd UNIQUE (citizen_id)
) ENGINE=InnoDB;
ALTER TABLE customers
ADD active BOOLEAN DEFAULT true;

CREATE TABLE sales_orders (
    id BIGINT NOT NULL AUTO_INCREMENT,
    order_code VARCHAR(30) NOT NULL,
    order_date DATE NOT NULL,
    employee_id BIGINT NOT NULL,
    customer_id BIGINT NOT NULL,
    total_amount DECIMAL(14,2) NOT NULL DEFAULT 0,

    PRIMARY KEY (id),
    CONSTRAINT uk_sales_orders_code UNIQUE (order_code),

    CONSTRAINT fk_so_employee FOREIGN KEY (employee_id)
        REFERENCES employees(id),

    CONSTRAINT fk_so_customer FOREIGN KEY (customer_id)
        REFERENCES customers(id),

    CONSTRAINT ck_so_total CHECK (total_amount >= 0)
) ENGINE=InnoDB;

CREATE TABLE sales_order_details (
    id BIGINT NOT NULL AUTO_INCREMENT,
    sales_order_id BIGINT NOT NULL,
    vehicle_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(12,2) NOT NULL,

    PRIMARY KEY (id),

    CONSTRAINT fk_sod_order FOREIGN KEY (sales_order_id)
        REFERENCES sales_orders(id),

    CONSTRAINT fk_sod_vehicle FOREIGN KEY (vehicle_id)
        REFERENCES vehicles(id),

    CONSTRAINT ck_sod_qty CHECK (quantity > 0),
    CONSTRAINT ck_sod_price CHECK (unit_price >= 0)
) ENGINE=InnoDB;
ALTER TABLE sales_order_details
ADD lineTotal DECIMAL(18,2)
GENERATED ALWAYS AS (quantity * unit_price) VIRTUAL;

CREATE TABLE warranties (
    id BIGINT NOT NULL AUTO_INCREMENT,
    warranty_code VARCHAR(30) NOT NULL,
    sales_order_id BIGINT NOT NULL,
    vehicle_id BIGINT NOT NULL,
    chassis_number VARCHAR(50) NOT NULL,
    warranty_months INT NOT NULL,
    activation_date DATE,

    PRIMARY KEY (id),

    CONSTRAINT uk_warranty_code UNIQUE (warranty_code),
    CONSTRAINT uk_chassis UNIQUE (chassis_number),

    CONSTRAINT fk_warranty_order FOREIGN KEY (sales_order_id)
        REFERENCES sales_orders(id),

    CONSTRAINT fk_warranty_vehicle FOREIGN KEY (vehicle_id)
        REFERENCES vehicles(id),

    CONSTRAINT ck_warranty_months CHECK (warranty_months > 0)
) ENGINE=InnoDB;

INSERT INTO employees (employee_code, employee_name, position, phone) VALUES
('NV001', 'Nguyen Van A', 'Sales', '0901000001'),
('NV002', 'Tran Thi B', 'Manager', '0901000002'),
('NV003', 'Le Van C', 'Warehouse', '0901000003'),
('NV004', 'Pha Van F', 'Sales', '0901000004'),
('NV005', 'Hoang Van G', 'Warehouse', '0901000005'),
('NV006', 'Nguyen Thi H', 'Sales', '0901000006'),
('NV007', 'Tran Van I', 'Manager', '0901000007'),
('NV008', 'Le Thi K', 'Sales', '0901000008'),
('NV009', 'Pham Thi L', 'Warehouse', '0901000009'),
('NV010', 'Nguyen Van M', 'Sales', '0901000010');

INSERT INTO suppliers (supplier_code, supplier_name, address, phone) VALUES
('NCC001', 'Honda Viet Nam', 'Ha Noi', '0911000001'),
('NCC002', 'Yamaha Viet Nam', 'TP HCM', '0911000002'),
('NCC003', 'Suzuki Viet Nam', 'Da Nang', '0911000003'),
('NCC004', 'VinFast', 'Hai Phong', '0911000004'),
('NCC005', 'SYM Viet Nam', 'Dong Nai', '0911000005');

INSERT INTO categories (category_code, category_name, manufacturer) VALUES
('LX001', 'Xe tay ga', 'Honda'),
('LX002', 'Xe số', 'Yamaha'),
('LX003', 'Xe tay con', 'Suzuki'),
('LX004', 'Xe dien', 'VinFast'),
('LX005', 'Xe so', 'SYM');

INSERT INTO vehicles (sku, vehicle_name, category_id, color, unit_price, stock_qty, active) VALUES
('XE001', 'Honda Vision', 1, 'Do', 35000000, 10, TRUE),
('XE002', 'Honda AirBlade', 1, 'Den', 45000000, 5, TRUE),
('XE003', 'Yamaha Sirius', 2, 'Trang', 21000000, 20, TRUE),
('XE004', 'Suzuki Raider', 3, 'Xanh', 50000000, 8, TRUE),
('XE005', 'VinFast Feliz', 4, 'Do', 30000000, 12, TRUE),
('XE006', 'SYM Elegant', 5, 'Trang', 18000000, 15, TRUE),
('XE007', 'Honda SH', 1, 'Den', 90000000, 3, TRUE),
('XE008', 'Yamaha Exciter', 2, 'Xanh', 52000000, 6, TRUE),
('XE009', 'VinFast Klara', 4, 'Trang', 35000000, 7, TRUE),
('XE010', 'Suzuki GD110', 3, 'Den', 28000000, 9, TRUE);

INSERT INTO purchase_orders (order_code, order_date, employee_id, supplier_id, total_amount) VALUES
('PN001', '2026-03-01', 1, 1, 350000000),
('PN002', '2026-03-05', 2, 2, 210000000),
('PN003', '2026-03-15', 3, 3, 400000000),
('PN004', '2026-03-18', 4, 4, 300000000),
('PN005', '2026-03-20', 5, 5, 200000000);

INSERT INTO purchase_order_details (purchase_order_id, vehicle_id, quantity, unit_price) VALUES
(1, 1, 10, 30000000),
(1, 2, 5, 40000000),
(2, 3, 10, 20000000),
(3, 4, 5, 48000000),
(3, 10, 5, 26000000),
(4, 5, 10, 28000000),
(4, 9, 5, 32000000),
(5, 6, 10, 17000000);

INSERT INTO customers (customer_code, customer_name, phone, address, citizen_id) VALUES
('KH001', 'Pham Van D', '0922000001', 'Ha Noi', '001234567890'),
('KH002', 'Hoang Thi E', '0922000002', 'TP HCM', '001234567891'),
('KH003', 'Nguyen Van N', '0922000003', 'Da Nang', '001234567892'),
('KH004', 'Tran Thi O', '0922000004', 'Hai Phong', '001234567893'),
('KH005', 'Le Van P', '0922000005', 'Hue', '001234567894'),
('KH006', 'Pham Thi Q', '0922000006', 'Can Tho', '001234567895'),
('KH007', 'Hoang Van R', '0922000007', 'Quang Ninh', '001234567896'),
('KH008', 'Nguyen Thi S', '0922000008', 'Hai Duong', '001234567897');

INSERT INTO sales_orders (order_code, order_date, employee_id, customer_id, total_amount) VALUES
('HD001', '2026-03-10', 1, 1, 70000000),
('HD002', '2026-03-12', 2, 2, 21000000),
('HD007', '2026-03-15', 3, 3, 100000000),
('HD008', '2026-03-16', 4, 4, 30000000),
('HD005', '2026-03-18', 5, 5, 18000000),
('HD006', '2026-03-20', 6, 6, 90000000);

INSERT INTO sales_order_details (sales_order_id, vehicle_id, quantity, unit_price) VALUES
((SELECT id FROM sales_orders WHERE order_code = 'HD001'), 1, 2, 35000000),
((SELECT id FROM sales_orders WHERE order_code = 'HD002'), 3, 1, 21000000),
((SELECT id FROM sales_orders WHERE order_code = 'HD007'), 4, 2, 50000000),
((SELECT id FROM sales_orders WHERE order_code = 'HD008'), 5, 1, 30000000),
((SELECT id FROM sales_orders WHERE order_code = 'HD005'), 6, 1, 18000000),
((SELECT id FROM sales_orders WHERE order_code = 'HD006'), 7, 1, 90000000);

INSERT INTO warranties (warranty_code, sales_order_id, vehicle_id, chassis_number, warranty_months, activation_date) VALUES
('BH001', 1, 1, 'SK123456789', 24, '2026-03-10'),
('BH002', 2, 3, 'SK987654321', 12, '2026-03-12');

