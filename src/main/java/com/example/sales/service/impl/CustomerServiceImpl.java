package com.example.sales.service.impl;

import com.example.sales.dao.CustomerDAO;
import com.example.sales.model.entity.Customer;
import com.example.sales.service.CustomerService;

import java.util.List;

public class CustomerServiceImpl implements CustomerService {
    private final CustomerDAO customerDAO;

    // Constructor: Inject CustomerDAO để thao tác với database
    public CustomerServiceImpl(CustomerDAO customerDAO) {
        this.customerDAO = customerDAO;
    }

    @Override
    // Lấy toàn bộ danh sách khách hàng
    public List<Customer> getAllCustomers() {
        return customerDAO.findAll();
    }

    @Override
    // Tìm kiếm khách hàng theo từ khóa
    // Nếu keyword rỗng/null → trả về toàn bộ danh sách
    public List<Customer> searchCustomers(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return customerDAO.findAll();
        }
        return customerDAO.searchByKeyword(keyword.trim());
    }

    @Override
    // Lấy thông tin khách hàng theo ID
    // Nếu không tồn tại → ném exception
    public Customer getCustomerById(Long id) {
        return customerDAO.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy khách hàng với id = " + id));
    }

    @Override
    // Tạo mới khách hàng
    public Customer createCustomer(String customerCode,
                                   String fullName,
                                   String phone,
                                   String address) {

        // Validate dữ liệu đầu vào
        validate(customerCode, fullName, phone, address);

        // Kiểm tra trùng mã khách hàng
        if (customerDAO.existsByCode(customerCode.trim())) {
            throw new IllegalArgumentException("Mã khách hàng đã tồn tại: " + customerCode);
        }

        // Tạo object Customer mới
        Customer customer = new Customer();
        customer.setCustomerCode(customerCode.trim());
        customer.setFullName(fullName.trim());

        // Chuẩn hóa dữ liệu (null nếu rỗng)
        customer.setPhone(normalize(phone));
        customer.setAddress(normalize(address));

        // Lưu vào database
        return customerDAO.save(customer);
    }

    @Override
// Cập nhật thông tin khách hàng theo ID
    public Customer updateCustomer(Long id,
                                   String customerCode,
                                   String fullName,
                                   String phone,
                                   String address) {

        // Validate dữ liệu đầu vào
        validate(customerCode, fullName, phone, address);

        // Kiểm tra khách hàng tồn tại
        Customer existing = customerDAO.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy khách hàng với id = " + id));

        // Kiểm tra trùng mã (trừ chính nó)
        Customer sameCode = customerDAO.findByCode(customerCode.trim()).orElse(null);
        if (sameCode != null && !sameCode.getId().equals(id)) {
            throw new IllegalArgumentException("Mã khách hàng đã được dùng bởi khách hàng khác.");
        }

        // Cập nhật thông tin
        existing.setCustomerCode(customerCode.trim());
        existing.setFullName(fullName.trim());
        existing.setPhone(normalize(phone));
        existing.setAddress(normalize(address));

        // Lưu cập nhật
        return customerDAO.update(existing);
    }

    @Override
// Xóa khách hàng theo ID
    public void deleteCustomer(Long id) {
        getCustomerById(id); // Kiểm tra tồn tại trước khi xóa
        customerDAO.deleteById(id);
    }

// ================= PRIVATE METHODS =================

    // Validate dữ liệu đầu vào
    private void validate(String customerCode,
                          String fullName,
                          String phone,
                          String address) {

        // Kiểm tra mã khách hàng
        if (customerCode == null || customerCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Mã khách hàng không được để trống.");
        }

        // Kiểm tra tên khách hàng
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Tên khách hàng không được để trống.");
        }

        // Giới hạn độ dài mã
        if (customerCode.trim().length() > 20) {
            throw new IllegalArgumentException("Mã khách hàng tối đa 20 ký tự.");
        }

        // Giới hạn độ dài tên
        if (fullName.trim().length() > 150) {
            throw new IllegalArgumentException("Tên khách hàng tối đa 150 ký tự.");
        }

        // Giới hạn số điện thoại (nếu có)
        if (phone != null && phone.trim().length() > 20) {
            throw new IllegalArgumentException("Số điện thoại tối đa 20 ký tự.");
        }

        // Giới hạn địa chỉ (nếu có)
        if (address != null && address.trim().length() > 255) {
            throw new IllegalArgumentException("Địa chỉ tối đa 255 ký tự.");
        }
    }

    // Chuẩn hóa dữ liệu (trim, nếu rỗng → null)
    private String normalize(String value) {
        return (value == null || value.trim().isEmpty()) ? null : value.trim();
    }
}