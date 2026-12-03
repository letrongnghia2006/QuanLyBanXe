package com.example.sales.service.impl;

import com.example.sales.dao.SalesOrderDAO;
import com.example.sales.dao.SalesOrderDetailDAO;
import com.example.sales.dao.ProductDAO;
import com.example.sales.dao.impl.SalesOrderDetailDAOImpl;
import com.example.sales.model.entity.SalesOrder;
import com.example.sales.model.entity.SalesOrderDetail;
import com.example.sales.model.entity.Vehicles;
import com.example.sales.service.SalesOrderDetailService;

import java.math.BigDecimal;
import java.util.List;

public class SalesOrderDetailServiceImpl implements SalesOrderDetailService {
    private final SalesOrderDetailDAO detailDAO;
    private final SalesOrderDAO orderDAO;
    private final ProductDAO productDAO;

    // Constructor: Inject DAO để thao tác dữ liệu
    public SalesOrderDetailServiceImpl(SalesOrderDetailDAO detailDAO,
                                       SalesOrderDAO orderDAO,
                                       ProductDAO productDAO) {
        this.detailDAO = detailDAO;
        this.orderDAO = orderDAO;
        this.productDAO = productDAO;
    }

    @Override
// Lấy toàn bộ chi tiết đơn bán
    public List<SalesOrderDetail> getAllDetails() {
        return detailDAO.findAll();
    }

    @Override
// Lấy danh sách chi tiết theo đơn bán
    public List<SalesOrderDetail> getDetailsByOrder(Long orderId) {
        orderDAO.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đơn bán với id = " + orderId));

        return detailDAO.findByOrderId(orderId);
    }

    @Override
// Lấy một chi tiết theo ID
    public SalesOrderDetail getDetailById(Long id) {
        return detailDAO.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy chi tiết với id = " + id));
    }

    @Override
// Thêm chi tiết đơn bán
    public SalesOrderDetail addDetail(Long orderId,
                                      Long productId,
                                      Integer quantity,
                                      BigDecimal unitPrice) {

        validate(quantity, unitPrice);

        SalesOrder order = orderDAO.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đơn bán với id = " + orderId));

        Vehicles product = productDAO.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sản phẩm với id = " + productId));

        // Kiểm tra tồn kho
        if (product.getStockQty() < quantity) {
            throw new IllegalArgumentException("Không đủ tồn kho. Hiện còn: " + product.getStockQty());
        }

        int currentStock = product.getStockQty() != null ? product.getStockQty() : 0;

        // 2. KIỂM TRA TỒN KHO TRƯỚC KHI BÁN
        if (currentStock < quantity) {
            throw new IllegalArgumentException("Không đủ tồn kho. Hiện còn: " + currentStock + " chiếc.");
        }

        product.setStockQty(currentStock - quantity);
        productDAO.update(product);


        BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(quantity));

        SalesOrderDetail detail = new SalesOrderDetail();
        detail.setSalesOrder(order);
        detail.setVehicles(product);
        detail.setQuantity(quantity);
        detail.setUnitPrice(unitPrice);
        detail.setLineTotal(lineTotal);

        SalesOrderDetail saved = detailDAO.save(detail);

        // Trừ tồn kho
        product.setStockQty(product.getStockQty() - quantity);
        productDAO.update(product);

        // Cập nhật tổng tiền đơn
        updateOrderTotal(orderId);

        return saved;
    }

    @Override
// Cập nhật chi tiết đơn bán
    public SalesOrderDetail updateDetail(Long id,
                                         Integer quantity,
                                         BigDecimal unitPrice) {

        validate(quantity, unitPrice);

        SalesOrderDetail existing = detailDAO.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy chi tiết với id = " + id));

        Vehicles product = existing.getVehicles();

        int oldQty = existing.getQuantity();
        int diff = quantity - oldQty;

        // Kiểm tra tồn kho nếu tăng số lượng
        if (diff > 0 && product.getStockQty() < diff) {
            throw new IllegalArgumentException("Không đủ tồn kho để tăng thêm " + diff);
        }

        // Lấy tồn kho hiện tại an toàn
        int currentStock = product.getStockQty() != null ? product.getStockQty() : 0;

        // Kiểm tra tồn kho nếu khách hàng muốn mua tăng thêm số lượng
        if (diff > 0 && currentStock < diff) {
            throw new IllegalArgumentException("Không đủ tồn kho để tăng thêm " + diff + " chiếc. Hiện chỉ còn: " + currentStock);
        }

        // CẬP NHẬT LẠI TỒN KHO (Trừ đi phần chênh lệch)
        // Nếu diff > 0 (mua thêm) -> currentStock - diff (trừ bớt kho)
        // Nếu diff < 0 (giảm bớt) -> currentStock - (-diff) = cộng ngược lại vào kho
        product.setStockQty(currentStock - diff);
        productDAO.update(product);

        BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(quantity));

        existing.setQuantity(quantity);
        existing.setUnitPrice(unitPrice);
        existing.setLineTotal(lineTotal);

        SalesOrderDetail updated = detailDAO.update(existing);

        // Cập nhật tổng tiền
        updateOrderTotal(existing.getSalesOrder().getId());

        return updated;
    }

    @Override
// Xóa chi tiết đơn bán
    public void deleteDetail(Long id) {
        SalesOrderDetail existing = getDetailById(id);

        Long orderId = existing.getSalesOrder().getId();
        Vehicles product = existing.getVehicles();
        // Lấy tồn kho hiện tại an toàn
        int currentStock = product.getStockQty() != null ? product.getStockQty() : 0;

        // HOÀN LẠI TỒN KHO (Vì hủy chi tiết đơn bán nên phải cộng trả lại xe vào kho)
        product.setStockQty(currentStock + existing.getQuantity());
        productDAO.update(product);

        detailDAO.deleteById(id);

        // Cập nhật tổng tiền
        updateOrderTotal(orderId);
    }

// ================= PRIVATE METHODS =================

    // Validate dữ liệu đầu vào
    private void validate(Integer quantity, BigDecimal unitPrice) {

        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("Số lượng phải > 0.");
        }

        if (unitPrice == null || unitPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Đơn giá phải >= 0.");
        }
    }

    // Tính lại tổng tiền đơn bán
    private void updateOrderTotal(Long orderId) {
        List<SalesOrderDetail> details = detailDAO.findByOrderId(orderId);

        BigDecimal total = BigDecimal.ZERO;

        for (SalesOrderDetail d : details) {
            if (d.getLineTotal() != null) {
                total = total.add(d.getLineTotal());
            }
        }

        SalesOrder order = orderDAO.findById(orderId).get();
        order.setTotalAmount(total);

        orderDAO.update(order);
    }
}