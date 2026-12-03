package com.example.sales.controller;

import com.example.sales.model.entity.Employee;
import com.example.sales.service.EmployeeService;

import java.util.List;
public class EmployeeController {

    private final EmployeeService service;

    // Constructor: Inject EmployeeService để xử lý logic liên quan đến nhân viên
    public EmployeeController(EmployeeService service) {
        this.service = service;
    }

    // Lấy toàn bộ danh sách nhân viên
    public List<Employee> getAllEmployees() {
        return service.getAllEmployees();
    }

    // Tìm kiếm nhân viên theo từ khóa (có thể theo tên, mã, số điện thoại, chức vụ,...)
    public List<Employee> searchEmployees(String keyword) {
        return service.searchEmployees(keyword);
    }

    // Lấy thông tin một nhân viên theo ID
    public Employee getEmployeeById(Long id) {
        return service.getEmployeeById(id);
    }

    // Tạo mới một nhân viên
    // code: mã nhân viên
    // name: tên nhân viên
    // phone: số điện thoại
    // position: chức vụ
    // active: trạng thái làm việc (true: đang làm, false: đã nghỉ)
    public Employee createEmployee(String code, String name, String phone, String position, boolean active) {
        return service.createEmployee(code, name, phone, position, active);
    }

    // Cập nhật thông tin nhân viên theo ID
    public Employee updateEmployee(Long id, String code, String name, String phone, String position, boolean active) {
        return service.updateEmployee(id, code, name, phone, position, active);
    }

    // Xóa nhân viên theo ID
    public void deleteEmployee(Long id) {
        service.deleteEmployee(id);
    }
}
