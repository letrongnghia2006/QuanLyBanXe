package com.example.sales.dao;


import com.example.sales.model.entity.Employee;

import java.util.List;
import java.util.Optional;

public interface EmployeeDAO {
    // Lấy tất cả nhân viên
    List<Employee> findAll();

    // Tìm nhân viên theo ID
    Optional<Employee> findById(Long id);

    // Tìm nhân viên theo mã
    Optional<Employee> findByCode(String employeeCode);

    // Tìm kiếm nhân viên theo từ khóa
    List<Employee> searchByKeyword(String keyword);

    // Thêm mới nhân viên
    Employee save(Employee employee);

    // Cập nhật nhân viên
    Employee update(Employee employee);

    // Xóa nhân viên theo ID
    void deleteById(Long id);

    // Kiểm tra mã nhân viên đã tồn tại chưa
    boolean existsByCode(String employeeCode);
}