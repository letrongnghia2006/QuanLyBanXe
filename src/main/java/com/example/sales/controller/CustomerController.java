package com.example.sales.controller;

import com.example.sales.model.entity.Customer;
import com.example.sales.service.CustomerService;

import java.util.List;

public class CustomerController {
    private final CustomerService customerService;

    // Constructor: Inject CustomerService để sử dụng các logic xử lý dữ liệu khách hàng
    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    // Lấy toàn bộ danh sách khách hàng
    public List<Customer> getAllCustomers() {
        return customerService.getAllCustomers();
    }

    // Tìm kiếm khách hàng theo từ khóa (có thể theo tên, mã, số điện thoại,...)
    public List<Customer> searchCustomers(String keyword) {
        return customerService.searchCustomers(keyword);
    }

    // Lấy thông tin một khách hàng theo ID
    public Customer getCustomerById(Long id) {
        return customerService.getCustomerById(id);
    }

    // Tạo mới một khách hàng
// customerCode: mã khách hàng
// fullName: họ tên khách hàng
// phone: số điện thoại
// address: địa chỉ
    public Customer createCustomer(String customerCode,
                                   String fullName,
                                   String phone,
                                   String address) {

        return customerService.createCustomer(
                customerCode,
                fullName,
                phone,
                address
        );
    }

    // Cập nhật thông tin khách hàng theo ID
    public Customer updateCustomer(Long id,
                                   String customerCode,
                                   String fullName,
                                   String phone,
                                   String address) {

        return customerService.updateCustomer(
                id,
                customerCode,
                fullName,
                phone,
                address
        );
    }

    // Xóa khách hàng theo ID
    public void deleteCustomer(Long id) {
        customerService.deleteCustomer(id);
    }
}