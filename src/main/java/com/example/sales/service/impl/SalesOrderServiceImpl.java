package com.example.sales.service.impl;

import com.example.sales.dao.SalesOrderDAO;
import com.example.sales.dao.CustomerDAO;
import com.example.sales.dao.EmployeeDAO;
import com.example.sales.dao.impl.SalesOrderDAOImpl;
import com.example.sales.model.entity.SalesOrder;
import com.example.sales.model.entity.Customer;
import com.example.sales.model.entity.Employee;
import com.example.sales.service.SalesOrderService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class SalesOrderServiceImpl implements SalesOrderService {
    private final SalesOrderDAO salesOrderDAO;
    private final CustomerDAO customerDAO;
    private final EmployeeDAO employeeDAO;

    // Constructor: Inject DAO để thao tác dữ liệu
    public SalesOrderServiceImpl(SalesOrderDAO salesOrderDAO,
                                 CustomerDAO customerDAO,
                                 EmployeeDAO employeeDAO) {
        this.salesOrderDAO = salesOrderDAO;
        this.customerDAO = customerDAO;
        this.employeeDAO = employeeDAO;
    }

    @Override
// Lấy toàn bộ danh sách đơn bán
    public List<SalesOrder> getAllOrders() {
        return salesOrderDAO.findAll();
    }

    @Override
// Lấy thông tin đơn bán theo ID
    public SalesOrder getOrderById(Long id) {
        return salesOrderDAO.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đơn bán với id = " + id));
    }

    @Override
// Lấy danh sách đơn bán theo khách hàng
    public List<SalesOrder> getOrdersByCustomer(Long customerId) {
        // Kiểm tra khách hàng tồn tại
        customerDAO.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy khách hàng với id = " + customerId));

        return salesOrderDAO.findByCustomerId(customerId);
    }

    @Override
// Tạo mới đơn bán
    public SalesOrder createOrder(String orderCode,
                                  Long customerId,
                                  Long employeeId,
                                  LocalDate orderDate,
                                  Double totalAmount) {

        // Validate dữ liệu
        validate(orderCode, customerId, employeeId, orderDate, totalAmount);

        // Kiểm tra trùng mã đơn
        if (salesOrderDAO.existsByCode(orderCode.trim())) {
            throw new IllegalArgumentException("Mã đơn bán đã tồn tại: " + orderCode);
        }

        // Lấy khách hàng
        Customer customer = customerDAO.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy khách hàng với id = " + customerId));

        // Lấy nhân viên
        Employee employee = employeeDAO.findById(employeeId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy nhân viên với id = " + employeeId));

        // Tạo đơn bán
        SalesOrder order = new SalesOrder();
        order.setOrderCode(orderCode.trim());
        order.setCustomer(customer);
        order.setEmployee(employee);
        order.setOrderDate(orderDate);

        // Gán tổng tiền (hiện đang nhận từ ngoài)
        order.setTotalAmount(BigDecimal.valueOf(totalAmount));

        return salesOrderDAO.save(order);
    }

    @Override
// Cập nhật đơn bán
    public SalesOrder updateOrder(Long id,
                                  String orderCode,
                                  Long customerId,
                                  Long employeeId,
                                  LocalDate orderDate,
                                  Double totalAmount) {

        // Validate
        validate(orderCode, customerId, employeeId, orderDate, totalAmount);

        // Kiểm tra tồn tại
        SalesOrder existing = salesOrderDAO.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đơn bán với id = " + id));

        // Kiểm tra trùng mã (trừ chính nó)
        SalesOrder sameCode = salesOrderDAO.findByCode(orderCode.trim()).orElse(null);
        if (sameCode != null && !sameCode.getId().equals(id)) {
            throw new IllegalArgumentException("Mã đơn bán đã được dùng bởi đơn khác.");
        }

        // Lấy khách hàng
        Customer customer = customerDAO.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy khách hàng với id = " + customerId));

        // Lấy nhân viên
        Employee employee = employeeDAO.findById(employeeId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy nhân viên với id = " + employeeId));

        // Cập nhật thông tin
        existing.setOrderCode(orderCode.trim());
        existing.setCustomer(customer);
        existing.setEmployee(employee);
        existing.setOrderDate(orderDate);

        // Gán lại tổng tiền
        existing.setTotalAmount(BigDecimal.valueOf(totalAmount));

        return salesOrderDAO.update(existing);
    }

    @Override
// Xóa đơn bán
    public void deleteOrder(Long id) {
        getOrderById(id); // kiểm tra tồn tại trước khi xóa
        salesOrderDAO.deleteById(id);
    }

// ================= PRIVATE METHODS =================

    // Validate dữ liệu đầu vào
    private void validate(String orderCode,
                          Long customerId,
                          Long employeeId,
                          LocalDate orderDate,
                          Double totalAmount) {

        if (orderCode == null || orderCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Mã đơn bán không được để trống.");
        }

        if (customerId == null) {
            throw new IllegalArgumentException("Khách hàng không được để trống.");
        }

        if (employeeId == null) {
            throw new IllegalArgumentException("Nhân viên không được để trống.");
        }

        if (orderCode.trim().length() > 30) {
            throw new IllegalArgumentException("Mã đơn bán tối đa 30 ký tự.");
        }

        if (orderDate == null) {
            throw new IllegalArgumentException("Ngày đặt hàng không được để trống.");
        }

        if (totalAmount == null || totalAmount < 0) {
            throw new IllegalArgumentException("Tổng tiền phải >= 0.");
        }
    }
}
