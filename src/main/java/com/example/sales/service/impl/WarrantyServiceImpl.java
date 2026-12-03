package com.example.sales.service.impl;

import com.example.sales.dao.WarrantyDAO;
import com.example.sales.dao.ProductDAO;
import com.example.sales.dao.SalesOrderDAO;
import com.example.sales.dao.impl.WarrantyDAOImpl;
import com.example.sales.model.entity.Warranty;
import com.example.sales.model.entity.Vehicles;
import com.example.sales.model.entity.SalesOrder;
import com.example.sales.service.WarrantyService;

import java.time.LocalDate;
import java.util.List;

public class WarrantyServiceImpl implements WarrantyService {
    private final WarrantyDAO warrantyDAO;
    private final ProductDAO productDAO;
    private final SalesOrderDAO orderDAO;

    // Constructor: Inject DAO để thao tác dữ liệu
    public WarrantyServiceImpl(WarrantyDAO warrantyDAO,
                               ProductDAO productDAO,
                               SalesOrderDAO orderDAO) {
        this.warrantyDAO = warrantyDAO;
        this.productDAO = productDAO;
        this.orderDAO = orderDAO;
    }

    @Override
// Lấy toàn bộ danh sách bảo hành
    public List<Warranty> getAllWarranties() {
        return warrantyDAO.findAll();
    }

    @Override
// Lấy thông tin bảo hành theo ID
    public Warranty getWarrantyById(Long id) {
        return warrantyDAO.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy bảo hành với id = " + id));
    }

    @Override
// Tìm bảo hành theo serial number
    public Warranty getBySerialNumber(String serialNumber) {
        if (serialNumber == null || serialNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Serial không được để trống.");
        }

        return warrantyDAO.findBySerialNumber(serialNumber.trim())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy bảo hành với serial = " + serialNumber));
    }

    @Override
// Tạo mới bảo hành
    public Warranty createWarranty(Long productId,
                                   Long orderId,
                                   String serialNumber,
                                   Integer duration,
                                   LocalDate activatedDate) {

        // Validate dữ liệu
        validate(productId, orderId, serialNumber, duration, activatedDate);

        // Kiểm tra trùng serial
        if (warrantyDAO.existsBySerialNumber(serialNumber.trim())) {
            throw new IllegalArgumentException("Serial đã tồn tại: " + serialNumber);
        }

        // Lấy sản phẩm
        Vehicles product = productDAO.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sản phẩm với id = " + productId));

        // Lấy đơn bán
        SalesOrder order = orderDAO.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đơn bán với id = " + orderId));

        // Tạo object bảo hành
        Warranty warranty = new Warranty();
        warranty.setProduct(product);
        warranty.setSalesOrder(order);
        warranty.setSerialNumber(serialNumber.trim());
        warranty.setDuration(duration);
        warranty.setActivatedDate(activatedDate);

        return warrantyDAO.save(warranty);
    }

    @Override
// Cập nhật bảo hành
    public Warranty updateWarranty(Long id,
                                   String serialNumber,
                                   Integer duration,
                                   LocalDate activatedDate) {

        // Validate dữ liệu cập nhật
        validateUpdate(serialNumber, duration, activatedDate);

        // Kiểm tra tồn tại
        Warranty existing = warrantyDAO.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy bảo hành với id = " + id));

        // Kiểm tra trùng serial (trừ chính nó)
        Warranty same = warrantyDAO.findBySerialNumber(serialNumber.trim()).orElse(null);
        if (same != null && !same.getId().equals(id)) {
            throw new IllegalArgumentException("Serial đã được dùng bởi bảo hành khác.");
        }

        // Cập nhật thông tin
        existing.setSerialNumber(serialNumber.trim());
        existing.setDuration(duration);
        existing.setActivatedDate(activatedDate);

        return warrantyDAO.update(existing);
    }

    @Override
// Xóa bảo hành
    public void deleteWarranty(Long id) {
        getWarrantyById(id); // kiểm tra tồn tại
        warrantyDAO.deleteById(id);
    }

// ================= PRIVATE METHODS =================

    // Validate khi tạo mới
    private void validate(Long productId,
                          Long orderId,
                          String serialNumber,
                          Integer duration,
                          LocalDate activatedDate) {

        if (productId == null) {
            throw new IllegalArgumentException("Sản phẩm không được để trống.");
        }

        if (orderId == null) {
            throw new IllegalArgumentException("Đơn bán không được để trống.");
        }

        validateUpdate(serialNumber, duration, activatedDate);
    }

    // Validate khi update
    private void validateUpdate(String serialNumber,
                                Integer duration,
                                LocalDate activatedDate) {

        if (serialNumber == null || serialNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Serial không được để trống.");
        }

        if (serialNumber.trim().length() > 50) {
            throw new IllegalArgumentException("Serial tối đa 50 ký tự.");
        }

        if (duration == null || duration <= 0) {
            throw new IllegalArgumentException("Thời gian bảo hành phải > 0.");
        }

        if (activatedDate == null) {
            throw new IllegalArgumentException("Ngày kích hoạt không được để trống.");
        }
    }
}