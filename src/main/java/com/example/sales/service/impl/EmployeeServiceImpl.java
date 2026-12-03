package com.example.sales.service.impl;

import com.example.sales.dao.EmployeeDAO;
import com.example.sales.model.entity.Employee;
import com.example.sales.service.EmployeeService;

import java.util.List;

public class EmployeeServiceImpl implements EmployeeService {
    private final EmployeeDAO employeeDAO;

    // Constructor: Inject EmployeeDAO để thao tác với database
    public EmployeeServiceImpl(EmployeeDAO employeeDAO) {
        this.employeeDAO = employeeDAO;
    }

    @Override
// Lấy toàn bộ danh sách nhân viên
    public List<Employee> getAllEmployees() {
        return employeeDAO.findAll();
    }

    @Override
// Tìm kiếm nhân viên theo từ khóa
// Nếu keyword rỗng/null → trả về toàn bộ danh sách
    public List<Employee> searchEmployees(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return employeeDAO.findAll();
        }
        return employeeDAO.searchByKeyword(keyword.trim());
    }

    @Override
// Lấy thông tin nhân viên theo ID
// Nếu không tồn tại → ném exception
    public Employee getEmployeeById(Long id) {
        return employeeDAO.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy nhân viên với id = " + id));
    }

    @Override
// Tạo mới nhân viên
    public Employee createEmployee(String employeeCode,
                                   String fullName,
                                   String phone,
                                   String position,
                                   Boolean active) {

        // Validate dữ liệu đầu vào
        validate(employeeCode, fullName, phone, position);

        // Kiểm tra trùng mã nhân viên
        if (employeeDAO.existsByCode(employeeCode.trim())) {
            throw new IllegalArgumentException("Mã nhân viên đã tồn tại: " + employeeCode);
        }

        // Tạo object Employee mới
        Employee employee = new Employee();
        employee.setEmployeeCode(employeeCode.trim());
        employee.setFullName(fullName.trim());

        // Chuẩn hóa dữ liệu
        employee.setPhone(normalize(phone));
        employee.setPosition(normalize(position));

        // ⚠️ Đang bị comment → nên bật lại nếu có field active
        // employee.setActive(active != null ? active : Boolean.TRUE);

        // Lưu vào database
        return employeeDAO.save(employee);
    }

    @Override
    // Cập nhật thông tin nhân viên theo ID
    public Employee updateEmployee(Long id,
                                   String employeeCode,
                                   String fullName,
                                   String phone,
                                   String position,
                                   Boolean active) {

        // Validate dữ liệu đầu vào
        validate(employeeCode, fullName, phone, position);

        // Kiểm tra tồn tại
        Employee existing = employeeDAO.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy nhân viên với id = " + id));

        // Kiểm tra trùng mã (trừ chính nó)
        Employee sameCode = employeeDAO.findByCode(employeeCode.trim()).orElse(null);
        if (sameCode != null && !sameCode.getId().equals(id)) {
            throw new IllegalArgumentException("Mã nhân viên đã được dùng bởi nhân viên khác.");
        }

        // Cập nhật thông tin
        existing.setEmployeeCode(employeeCode.trim());
        existing.setFullName(fullName.trim());
        existing.setPhone(normalize(phone));
        existing.setPosition(normalize(position));

        // ⚠️ Đang bị comment → nên bật lại nếu có field active
        // existing.setActive(active != null ? active : Boolean.TRUE);

        // Lưu cập nhật
        return employeeDAO.update(existing);
    }

    @Override
// Xóa nhân viên theo ID
    public void deleteEmployee(Long id) {
        getEmployeeById(id); // kiểm tra tồn tại trước khi xóa
        employeeDAO.deleteById(id);
    }

// ================= PRIVATE METHODS =================

    // Validate dữ liệu đầu vào
    private void validate(String employeeCode,
                          String fullName,
                          String phone,
                          String position) {

        // Kiểm tra mã nhân viên
        if (employeeCode == null || employeeCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Mã nhân viên không được để trống.");
        }

        // Kiểm tra tên nhân viên
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Tên nhân viên không được để trống.");
        }

        // Giới hạn độ dài mã
        if (employeeCode.trim().length() > 20) {
            throw new IllegalArgumentException("Mã nhân viên tối đa 20 ký tự.");
        }

        // Giới hạn độ dài tên
        if (fullName.trim().length() > 150) {
            throw new IllegalArgumentException("Tên nhân viên tối đa 150 ký tự.");
        }

        // Giới hạn số điện thoại
        if (phone != null && phone.trim().length() > 20) {
            throw new IllegalArgumentException("Số điện thoại tối đa 20 ký tự.");
        }

        // Giới hạn chức vụ
        if (position != null && position.trim().length() > 100) {
            throw new IllegalArgumentException("Chức vụ tối đa 100 ký tự.");
        }
    }

    // Chuẩn hóa dữ liệu (trim, nếu rỗng → null)
    private String normalize(String value) {
        return (value == null || value.trim().isEmpty()) ? null : value.trim();
    }
}
