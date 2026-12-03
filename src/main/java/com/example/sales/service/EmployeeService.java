package com.example.sales.service;

import com.example.sales.model.entity.Employee;

import java.util.List;

public interface EmployeeService {

    // Lấy tất cả nhân viên
    List<Employee> getAllEmployees();

    // Tìm kiếm nhân viên theo từ khóa (ví dụ: tên hoặc mã nhân viên)
    List<Employee> searchEmployees(String keyword);

    // Lấy thông tin nhân viên theo ID
    Employee getEmployeeById(Long id);

    // Tạo nhân viên mới với thông tin cơ bản
    Employee createEmployee(String employeeCode,
                            String fullName,
                            String phone,
                            String position,
                            Boolean active);

    // Cập nhật thông tin nhân viên theo ID
    Employee updateEmployee(Long id,
                            String employeeCode,
                            String fullName,
                            String phone,
                            String position,
                            Boolean active);

    // Xóa nhân viên theo ID
    void deleteEmployee(Long id);
}