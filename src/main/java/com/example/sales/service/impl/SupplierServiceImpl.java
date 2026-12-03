package com.example.sales.service.impl;

import com.example.sales.dao.SupplierDAO;
import com.example.sales.model.entity.Supplier;
import com.example.sales.service.SupplierService;

import java.util.List;

public class SupplierServiceImpl implements SupplierService {
    private final SupplierDAO supplierDAO;

    // Constructor: Inject DAO để thao tác dữ liệu
    public SupplierServiceImpl(SupplierDAO supplierDAO) {
        this.supplierDAO = supplierDAO;
    }

    @Override
// Lấy toàn bộ danh sách nhà cung cấp
    public List<Supplier> getAllSuppliers() {
        return supplierDAO.findAll();
    }

    @Override
// Tìm kiếm nhà cung cấp theo từ khóa
// Nếu keyword rỗng thì trả về toàn bộ danh sách
    public List<Supplier> searchSuppliers(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return supplierDAO.findAll();
        }
        return supplierDAO.searchByKeyword(keyword.trim());
    }

    @Override
// Lấy thông tin nhà cung cấp theo ID
    public Supplier getSupplierById(Long id) {
        return supplierDAO.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy nhà cung cấp với id = " + id));
    }

    @Override
// Tạo mới nhà cung cấp
    public Supplier createSupplier(String supplierCode,
                                   String supplierName,
                                   String phone,
                                   String address,
                                   Boolean active) {

        // Validate dữ liệu đầu vào
        validate(supplierCode, supplierName, phone, address);

        // Kiểm tra trùng mã
        if (supplierDAO.existsByCode(supplierCode.trim())) {
            throw new IllegalArgumentException("Mã nhà cung cấp đã tồn tại: " + supplierCode);
        }

        // Tạo object nhà cung cấp
        Supplier supplier = new Supplier();
        supplier.setSupplierCode(supplierCode.trim());
        supplier.setSupplierName(supplierName.trim());
        supplier.setPhone(normalize(phone));
        supplier.setAddress(normalize(address));
        // supplier.setActive(active != null ? active : Boolean.TRUE);

        // Lưu DB
        return supplierDAO.save(supplier);
    }

    @Override
// Cập nhật nhà cung cấp
    public Supplier updateSupplier(Long id,
                                   String supplierCode,
                                   String supplierName,
                                   String phone,
                                   String address,
                                   Boolean active) {

        // Validate
        validate(supplierCode, supplierName, phone, address);

        // Kiểm tra tồn tại
        Supplier existing = supplierDAO.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy nhà cung cấp với id = " + id));

        // Kiểm tra trùng mã (trừ chính nó)
        Supplier sameCode = supplierDAO.findByCode(supplierCode.trim()).orElse(null);
        if (sameCode != null && !sameCode.getId().equals(id)) {
            throw new IllegalArgumentException("Mã nhà cung cấp đã được dùng bởi nhà cung cấp khác.");
        }

        // Cập nhật thông tin
        existing.setSupplierCode(supplierCode.trim());
        existing.setSupplierName(supplierName.trim());
        existing.setPhone(normalize(phone));
        existing.setAddress(normalize(address));
        // existing.setActive(active != null ? active : Boolean.TRUE);

        return supplierDAO.update(existing);
    }

    @Override
// Xóa nhà cung cấp
    public void deleteSupplier(Long id) {
        getSupplierById(id); // kiểm tra tồn tại trước khi xóa
        supplierDAO.deleteById(id);
    }

// ================= PRIVATE METHODS =================

    // Validate dữ liệu đầu vào
    private void validate(String supplierCode,
                          String supplierName,
                          String phone,
                          String address) {

        if (supplierCode == null || supplierCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Mã nhà cung cấp không được để trống.");
        }

        if (supplierName == null || supplierName.trim().isEmpty()) {
            throw new IllegalArgumentException("Tên nhà cung cấp không được để trống.");
        }

        if (supplierCode.trim().length() > 20) {
            throw new IllegalArgumentException("Mã nhà cung cấp tối đa 20 ký tự.");
        }

        if (supplierName.trim().length() > 150) {
            throw new IllegalArgumentException("Tên nhà cung cấp tối đa 150 ký tự.");
        }

        if (phone != null && phone.trim().length() > 20) {
            throw new IllegalArgumentException("Số điện thoại tối đa 20 ký tự.");
        }

        if (address != null && address.trim().length() > 255) {
            throw new IllegalArgumentException("Địa chỉ tối đa 255 ký tự.");
        }
    }

    // Chuẩn hóa dữ liệu: trim, nếu rỗng thì trả về null
    private String normalize(String value) {
        return (value == null || value.trim().isEmpty()) ? null : value.trim();
    }
}