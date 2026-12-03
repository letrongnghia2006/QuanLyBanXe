package com.example.sales.dao;

import com.example.sales.model.entity.Customer;

import java.util.List;
import java.util.Optional;

public interface CustomerDAO {
    // Lấy tất cả khách hàng
    List<Customer> findAll();

    // Tìm khách hàng theo ID
    Optional<Customer> findById(Long id);

    // Tìm khách hàng theo mã
    Optional<Customer> findByCode(String customerCode);

    // Tìm kiếm khách hàng theo từ khóa
    List<Customer> searchByKeyword(String keyword);

    // Thêm mới khách hàng
    Customer save(Customer customer);

    // Cập nhật khách hàng
    Customer update(Customer customer);

    // Xóa khách hàng theo ID
    void deleteById(Long id);

    // Kiểm tra mã khách hàng đã tồn tại chưa
    boolean existsByCode(String trim);
}