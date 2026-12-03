package com.example.sales.service.impl;

import com.example.sales.dao.PurchaseOrderDAO;
import com.example.sales.dao.PurchaseOrderDetailDAO;
import com.example.sales.dao.ProductDAO;
import com.example.sales.dao.impl.PurchaseOrderDetailDAOImpl;
import com.example.sales.model.entity.PurchaseOrder;
import com.example.sales.model.entity.PurchaseOrderDetail;
import com.example.sales.model.entity.Vehicles;
import com.example.sales.service.PurchaseOrderDetailService;

import java.math.BigDecimal;
import java.util.List;

public class PurchaseOrderDetailServiceImpl implements PurchaseOrderDetailService {
    private final PurchaseOrderDetailDAO detailDAO;
    private final PurchaseOrderDAO orderDAO;
    private final ProductDAO productDAO;

    // Constructor: Inject các DAO để thao tác dữ liệu
    public PurchaseOrderDetailServiceImpl(PurchaseOrderDetailDAO detailDAO,
                                          PurchaseOrderDAO orderDAO,
                                          ProductDAO productDAO) {
        this.detailDAO = detailDAO;
        this.orderDAO = orderDAO;
        this.productDAO = productDAO;
    }

    @Override
// Lấy toàn bộ danh sách chi tiết đơn nhập
    public List<PurchaseOrderDetail> getAllDetails() {
        return detailDAO.findAll();
    }

    @Override
// Lấy danh sách chi tiết theo đơn nhập (orderId)
    public List<PurchaseOrderDetail> getDetailsByOrder(Long orderId) {
        // Kiểm tra đơn nhập tồn tại
        orderDAO.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đơn nhập với id = " + orderId));

        return detailDAO.findByOrderId(orderId);
    }

    @Override
// Lấy thông tin 1 dòng chi tiết theo ID
    public PurchaseOrderDetail getDetailById(Long id) {
        return detailDAO.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy chi tiết với id = " + id));
    }

    @Override
// Thêm mới chi tiết đơn nhập
    public PurchaseOrderDetail addDetail(Long orderId,
                                         Long productId,
                                         Integer quantity,
                                         BigDecimal unitPrice) {

        // Validate dữ liệu
        validate(quantity, unitPrice);

        // Lấy đơn nhập
        PurchaseOrder order = orderDAO.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đơn nhập với id = " + orderId));

        // Lấy sản phẩm
        Vehicles product = productDAO.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sản phẩm với id = " + productId));

        // Tính thành tiền dòng = giá * số lượng
        BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(quantity));

        // Tạo object chi tiết
        PurchaseOrderDetail detail = new PurchaseOrderDetail();
        detail.setPurchaseOrder(order);
        detail.setProduct(product);
        detail.setQuantity(quantity);
        detail.setUnitPrice(unitPrice);
        detail.setLineTotal(lineTotal);

        int currentStock = product.getStockQty() != null ? product.getStockQty() : 0;
        product.setStockQty(currentStock + quantity);
        productDAO.update(product); // Lưu số lượng mới vào DB

        PurchaseOrderDetail saved = detailDAO.save(detail);
        updateOrderTotal(orderId);
        return saved;

    }

    @Override
// Cập nhật chi tiết đơn nhập
    public PurchaseOrderDetail updateDetail(Long id,
                                            Integer quantity,
                                            BigDecimal unitPrice) {

        // Validate
        validate(quantity, unitPrice);

        // Lấy chi tiết tồn tại
        PurchaseOrderDetail existing = detailDAO.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy chi tiết với id = " + id));

        int oldQuantity = existing.getQuantity();
        int quantityDifference = quantity - oldQuantity; // Chênh lệch (Mới - Cũ)

        Vehicles product = existing.getProduct();
        int currentStock = product.getStockQty() != null ? product.getStockQty() : 0;
        product.setStockQty(currentStock + quantityDifference);
        productDAO.update(product);

        // Tính lại thành tiền
        BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(quantity));

        // Cập nhật
        existing.setQuantity(quantity);
        existing.setUnitPrice(unitPrice);
        existing.setLineTotal(lineTotal);

        // Lưu DB
        PurchaseOrderDetail updated = detailDAO.update(existing);

        //  Cập nhật lại tổng đơn
        updateOrderTotal(existing.getPurchaseOrder().getId());

        return updated;
    }

    @Override
// Xóa chi tiết đơn nhập
    public void deleteDetail(Long id) {
        PurchaseOrderDetail existing = getDetailById(id);

        Long orderId = existing.getPurchaseOrder().getId();

        Vehicles product = existing.getProduct();
        int quantityToRemove = existing.getQuantity();

        int currentStock = product.getStockQty() != null ? product.getStockQty() : 0;
        // Trừ đi số lượng đã nhập trong dòng này
        product.setStockQty(currentStock - quantityToRemove);

        productDAO.update(product);
        // Xóa
        detailDAO.deleteById(id);

        // Cập nhật lại tổng tiền sau khi xóa
        updateOrderTotal(orderId);
    }


    // Validate dữ liệu đầu vào
    private void validate(Integer quantity, BigDecimal unitPrice) {

        // Số lượng phải > 0
        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("Số lượng phải > 0.");
        }

        // Giá phải >= 0
        if (unitPrice == null || unitPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Đơn giá phải >= 0.");
        }
    }

    // Tính lại tổng tiền của đơn nhập
    private void updateOrderTotal(Long orderId) {
        List<PurchaseOrderDetail> details = detailDAO.findByOrderId(orderId);

        BigDecimal total = BigDecimal.ZERO;

        // Cộng tất cả lineTotal
        for (PurchaseOrderDetail d : details) {
            if (d.getLineTotal() != null) {
                total = total.add(d.getLineTotal());
            }
        }

        // Lấy đơn hàng
        PurchaseOrder order = orderDAO.findById(orderId).get();

        //  Convert BigDecimal → Double → BigDecimal (chưa tối ưu)
        order.setTotalAmount(BigDecimal.valueOf(total.doubleValue()));

        // Cập nhật DB
        orderDAO.update(order);
    }
}