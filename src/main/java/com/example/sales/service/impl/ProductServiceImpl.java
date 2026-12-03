package com.example.sales.service.impl;

import com.example.sales.dao.ProductDAO;
import com.example.sales.dao.CategoryDAO;
import com.example.sales.model.entity.Vehicles;
import com.example.sales.model.entity.Category;
import com.example.sales.service.ProductService;

import java.math.BigDecimal;
import java.util.List;

public class ProductServiceImpl implements ProductService {
    private final ProductDAO productDAO;
    private final CategoryDAO categoryDAO;

    // Constructor: Inject ProductDAO và CategoryDAO để thao tác với database
    public ProductServiceImpl(ProductDAO productDAO, CategoryDAO categoryDAO) {
        this.productDAO = productDAO;
        this.categoryDAO = categoryDAO;
    }

    @Override
// Lấy toàn bộ danh sách sản phẩm (Vehicles)
    public List<Vehicles> getAllProducts() {
        return productDAO.findAll();
    }

    @Override
// Tìm kiếm sản phẩm theo từ khóa
// Nếu keyword rỗng/null → trả về toàn bộ danh sách
    public List<Vehicles> searchProducts(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return productDAO.findAll();
        }
        return productDAO.searchByKeyword(keyword.trim());
    }

    @Override
// Lấy thông tin sản phẩm theo ID
// Nếu không tồn tại → ném exception
    public Vehicles getProductById(Long id) {
        return productDAO.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sản phẩm với id = " + id));
    }

    @Override
// Lấy danh sách sản phẩm theo danh mục
    public List<Vehicles> getProductsByCategory(Long categoryId) {
        // Kiểm tra danh mục tồn tại trước
        categoryDAO.findById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy danh mục với id = " + categoryId));

        // Trả về danh sách sản phẩm thuộc danh mục
        return productDAO.findByCategoryId(categoryId);
    }

    @Override
// Tạo mới sản phẩm
    public Vehicles createProduct(String sku,
                                  String productName,
                                  Long categoryId,
                                  String color,
                                  BigDecimal price,
                                  Integer stockQty,
                                  Boolean active) {

        // Validate dữ liệu đầu vào
        validate(sku, productName, categoryId, price, stockQty);

        // Kiểm tra trùng SKU
        if (productDAO.existsBySku(sku.trim())) {
            throw new IllegalArgumentException("SKU đã tồn tại: " + sku);
        }

        // Lấy Category (đảm bảo tồn tại)
        Category category = categoryDAO.findById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy danh mục với id = " + categoryId));

        // Tạo object sản phẩm mới
        Vehicles product = new Vehicles();
        product.setSku(sku.trim());
        product.setProductName(productName.trim());
        product.setCategory(category);

        // Chuẩn hóa dữ liệu
        product.setColor(normalize(color));
        product.setPrice(price);
        product.setStockQty(stockQty);

        // Nếu active null → mặc định true
        product.setActive(active != null ? active : Boolean.TRUE);

        // Lưu vào database
        return productDAO.save(product);
    }

    @Override
// Cập nhật thông tin sản phẩm theo ID
    public Vehicles updateProduct(Long id,
                                  String sku,
                                  String productName,
                                  Long categoryId,
                                  String color,
                                  BigDecimal price,
                                  Integer stockQty,
                                  Boolean active) {

        // Validate dữ liệu đầu vào
        validate(sku, productName, categoryId, price, stockQty);

        // Kiểm tra sản phẩm tồn tại
        Vehicles existing = productDAO.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sản phẩm với id = " + id));

        // Kiểm tra trùng SKU (trừ chính nó)
        Vehicles sameSku = productDAO.findBySku(sku.trim()).orElse(null);
        if (sameSku != null && !sameSku.getId().equals(id)) {
            throw new IllegalArgumentException("SKU đã được dùng bởi sản phẩm khác.");
        }

        // Lấy Category mới
        Category category = categoryDAO.findById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy danh mục với id = " + categoryId));

        // Cập nhật thông tin
        existing.setSku(sku.trim());
        existing.setProductName(productName.trim());
        existing.setCategory(category);
        existing.setColor(normalize(color));
        existing.setPrice(price);
        existing.setStockQty(stockQty);
        existing.setActive(active != null ? active : Boolean.TRUE);

        // Lưu cập nhật
        return productDAO.update(existing);
    }

    @Override
// Xóa sản phẩm theo ID
    public void deleteProduct(Long id) {
        getProductById(id); // kiểm tra tồn tại trước khi xóa
        productDAO.deleteById(id);
    }

// ================= PRIVATE METHODS =================

    // Validate dữ liệu đầu vào
    private void validate(String sku,
                          String productName,
                          Long categoryId,
                          BigDecimal price,
                          Integer stockQty) {

        // Kiểm tra SKU
        if (sku == null || sku.trim().isEmpty()) {
            throw new IllegalArgumentException("SKU không được để trống.");
        }

        // Kiểm tra tên sản phẩm
        if (productName == null || productName.trim().isEmpty()) {
            throw new IllegalArgumentException("Tên sản phẩm không được để trống.");
        }

        // Kiểm tra danh mục
        if (categoryId == null) {
            throw new IllegalArgumentException("Danh mục không được để trống.");
        }

        // Giới hạn độ dài SKU
        if (sku.trim().length() > 30) {
            throw new IllegalArgumentException("SKU tối đa 30 ký tự.");
        }

        // Giới hạn độ dài tên
        if (productName.trim().length() > 150) {
            throw new IllegalArgumentException("Tên sản phẩm tối đa 150 ký tự.");
        }

        // Kiểm tra giá (>= 0)
        if (price == null || price.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Giá phải >= 0.");
        }

        // Kiểm tra số lượng tồn (>= 0)
        if (stockQty == null || stockQty < 0) {
            throw new IllegalArgumentException("Số lượng tồn phải >= 0.");
        }
    }

    // Chuẩn hóa dữ liệu (trim, nếu rỗng → null)
    private String normalize(String value) {
        return (value == null || value.trim().isEmpty()) ? null : value.trim();
    }
}