package com.example.sales.service.impl;

import com.example.sales.dao.PurchaseOrderDAO;
import com.example.sales.dao.SupplierDAO;
import com.example.sales.dao.EmployeeDAO;
import com.example.sales.dao.impl.PurchaseOrderDAOImpl;
import com.example.sales.model.entity.PurchaseOrder;
import com.example.sales.model.entity.Supplier;
import com.example.sales.model.entity.Employee;
import com.example.sales.service.PurchaseOrderService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class PurchaseOrderServiceImpl implements PurchaseOrderService {
    private final PurchaseOrderDAO purchaseOrderDAO;
    private final SupplierDAO supplierDAO;
    private final EmployeeDAO employeeDAO;

    // Constructor: Inject các DAO để thao tác dữ liệu
    public PurchaseOrderServiceImpl(PurchaseOrderDAO purchaseOrderDAO,
                                    SupplierDAO supplierDAO,
                                    EmployeeDAO employeeDAO) {
        this.purchaseOrderDAO = purchaseOrderDAO;
        this.supplierDAO = supplierDAO;
        this.employeeDAO = employeeDAO;
    }

    @Override
// Lấy toàn bộ danh sách đơn nhập
    public List<PurchaseOrder> getAllOrders() {
        return purchaseOrderDAO.findAll();
    }

    @Override
// Lấy thông tin đơn nhập theo ID
// Nếu không tồn tại → ném exception
    public PurchaseOrder getOrderById(Long id) {
        return purchaseOrderDAO.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đơn nhập với id = " + id));
    }

    @Override
// Lấy danh sách đơn nhập theo nhà cung cấp
    public List<PurchaseOrder> getOrdersBySupplier(Long supplierId) {
        // Kiểm tra nhà cung cấp tồn tại
        supplierDAO.findById(supplierId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy nhà cung cấp với id = " + supplierId));

        return purchaseOrderDAO.findBySupplierId(supplierId);
    }

    @Override
// Tạo mới đơn nhập
    public PurchaseOrder createOrder(String orderCode,
                                     Long supplierId,
                                     Long employeeId,
                                     LocalDate orderDate,
                                     Double totalAmount) {

        // Validate dữ liệu đầu vào
        validate(orderCode, supplierId, employeeId, orderDate, totalAmount);

        // Kiểm tra trùng mã đơn
        if (purchaseOrderDAO.existsByCode(orderCode.trim())) {
            throw new IllegalArgumentException("Mã đơn nhập đã tồn tại: " + orderCode);
        }

        // Lấy Supplier
        Supplier supplier = supplierDAO.findById(supplierId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy nhà cung cấp với id = " + supplierId));

        // Lấy Employee
        Employee employee = employeeDAO.findById(employeeId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy nhân viên với id = " + employeeId));

        // Tạo object đơn nhập
        PurchaseOrder order = new PurchaseOrder();
        order.setOrderCode(orderCode.trim());
        order.setSupplier(supplier);
        order.setEmployee(employee);
        order.setOrderDate(orderDate);

        // ⚠️ Convert Double → BigDecimal (chưa tối ưu)
        order.setTotalAmount(BigDecimal.valueOf(totalAmount));

        // Lưu DB
        return purchaseOrderDAO.save(order);
    }

    @Override
// Cập nhật đơn nhập
    public PurchaseOrder updateOrder(Long id,
                                     String orderCode,
                                     Long supplierId,
                                     Long employeeId,
                                     LocalDate orderDate,
                                     Double totalAmount) {

        // Validate
        validate(orderCode, supplierId, employeeId, orderDate, totalAmount);

        // Kiểm tra tồn tại
        PurchaseOrder existing = purchaseOrderDAO.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đơn nhập với id = " + id));

        // Kiểm tra trùng mã (trừ chính nó)
        PurchaseOrder sameCode = purchaseOrderDAO.findByCode(orderCode.trim()).orElse(null);
        if (sameCode != null && !sameCode.getId().equals(id)) {
            throw new IllegalArgumentException("Mã đơn nhập đã được dùng bởi đơn khác.");
        }

        // Lấy Supplier
        Supplier supplier = supplierDAO.findById(supplierId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy nhà cung cấp với id = " + supplierId));

        // Lấy Employee
        Employee employee = employeeDAO.findById(employeeId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy nhân viên với id = " + employeeId));

        // Cập nhật thông tin
        existing.setOrderCode(orderCode.trim());
        existing.setSupplier(supplier);
        existing.setEmployee(employee);
        existing.setOrderDate(orderDate);

        // ⚠️ Convert Double → BigDecimal
        existing.setTotalAmount(BigDecimal.valueOf(totalAmount));

        return purchaseOrderDAO.update(existing);
    }

    @Override
// Xóa đơn nhập theo ID
    public void deleteOrder(Long id) {
        getOrderById(id); // kiểm tra tồn tại trước khi xóa
        purchaseOrderDAO.deleteById(id);
    }

// ================= PRIVATE METHODS =================

    // Validate dữ liệu đầu vào
    private void validate(String orderCode,
                          Long supplierId,
                          Long employeeId,
                          LocalDate orderDate,
                          Double totalAmount) {

        // Kiểm tra mã đơn
        if (orderCode == null || orderCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Mã đơn nhập không được để trống.");
        }

        // Kiểm tra supplier
        if (supplierId == null) {
            throw new IllegalArgumentException("Nhà cung cấp không được để trống.");
        }

        // Kiểm tra employee
        if (employeeId == null) {
            throw new IllegalArgumentException("Nhân viên không được để trống.");
        }

        // Giới hạn độ dài mã
        if (orderCode.trim().length() > 30) {
            throw new IllegalArgumentException("Mã đơn nhập tối đa 30 ký tự.");
        }

        // Kiểm tra ngày
        if (orderDate == null) {
            throw new IllegalArgumentException("Ngày đặt hàng không được để trống.");
        }

        // Kiểm tra tổng tiền
        if (totalAmount == null || totalAmount < 0) {
            throw new IllegalArgumentException("Tổng tiền phải >= 0.");
        }
    }
}
