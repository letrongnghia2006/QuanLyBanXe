package com.example.sales.service;

import com.example.sales.model.entity.Customer;

import java.util.List;

public interface CustomerService {
    // Lấy tất cả khách hàng
    List<Customer> getAllCustomers();

    // Tìm khách hàng theo từ khóa (ví dụ: tên hoặc mã khách hàng)
    List<Customer> searchCustomers(String keyword);

    // Lấy thông tin khách hàng theo ID
    Customer getCustomerById(Long id);

    // Tạo khách hàng mới với thông tin cơ bản
    Customer createCustomer(String customerCode,
                            String fullName,
                            String phone,
                            String address);

    // Cập nhật thông tin khách hàng theo ID
    Customer updateCustomer(Long id,
                            String customerCode,
                            String fullName,
                            String phone,
                            String address);

    // Xóa khách hàng theo ID
    void deleteCustomer(Long id);
}
