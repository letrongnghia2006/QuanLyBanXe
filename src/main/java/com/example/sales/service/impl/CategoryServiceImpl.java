package com.example.sales.service.impl;

import com.example.sales.dao.CategoryDAO;
import com.example.sales.model.entity.Category;
import com.example.sales.service.CategoryService;

import java.util.List;

public class CategoryServiceImpl implements CategoryService {
    private final CategoryDAO categoryDAO;

    // Constructor: Inject CategoryDAO để thao tác với database
    public CategoryServiceImpl(CategoryDAO categoryDAO) {
        this.categoryDAO = categoryDAO;
    }

    @Override
// Lấy toàn bộ danh sách danh mục
    public List<Category> getAllCategories() {
        return categoryDAO.findAll();
    }

    @Override
// Tìm kiếm danh mục theo từ khóa
// Nếu keyword rỗng hoặc null → trả về toàn bộ danh sách
    public List<Category> searchCategories(String keyword) {
        keyword = normalize(keyword);

        if (keyword == null) {
            return categoryDAO.findAll();
        }

        return categoryDAO.searchByKeyword(keyword);
    }

    @Override
// Lấy danh mục theo ID
// Nếu không tồn tại → ném exception
    public Category getCategoryById(Long id) {
        return categoryDAO.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy danh mục với id = " + id));
    }

    @Override
// Tạo mới danh mục
    public Category createCategory(String categoryCode,
                                   String categoryName,
                                   String manufacturer,
                                   Boolean active) {

        // Validate dữ liệu đầu vào
        validate(categoryCode, categoryName, manufacturer);

        // Kiểm tra trùng mã danh mục
        if (categoryDAO.existsByCode(categoryCode.trim())) {
            throw new IllegalArgumentException("Mã danh mục đã tồn tại: " + categoryCode);
        }

        // Tạo object Category mới
        Category category = new Category();
        category.setCategoryCode(categoryCode.trim());
        category.setCategoryName(categoryName.trim());
        category.setManufacturer(normalize(manufacturer));

        // Nếu active null → mặc định là true
        category.setActive(active != null ? active : Boolean.TRUE);

        // Lưu vào database
        return categoryDAO.save(category);
    }

    @Override
// Cập nhật danh mục theo ID
    public Category updateCategory(Long id,
                                   String categoryCode,
                                   String categoryName,
                                   String manufacturer,
                                   Boolean active) {

        // Validate dữ liệu đầu vào
        validate(categoryCode, categoryName, manufacturer);

        // Kiểm tra danh mục tồn tại
        Category existing = categoryDAO.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy danh mục với id = " + id));

        // Kiểm tra trùng mã (trừ chính nó)
        Category sameCode = categoryDAO.findByCode(categoryCode.trim()).orElse(null);
        if (sameCode != null && !sameCode.getId().equals(id)) {
            throw new IllegalArgumentException("Mã danh mục đã được dùng bởi danh mục khác.");
        }

        // Cập nhật thông tin
        existing.setCategoryCode(categoryCode.trim());
        existing.setCategoryName(categoryName.trim());
        existing.setManufacturer(normalize(manufacturer));
        existing.setActive(active != null ? active : Boolean.TRUE);

        // Lưu cập nhật
        return categoryDAO.update(existing);
    }

    @Override
// Xóa danh mục theo ID
    public void deleteCategory(Long id) {
        // Kiểm tra tồn tại trước khi xóa
        getCategoryById(id);
        categoryDAO.deleteById(id);
    }

// ================= PRIVATE METHODS =================

    // Validate dữ liệu đầu vào
    private void validate(String categoryCode,
                          String categoryName,
                          String manufacturer) {

        // Kiểm tra mã danh mục
        if (categoryCode == null || categoryCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Mã danh mục không được để trống.");
        }

        // Kiểm tra tên danh mục
        if (categoryName == null || categoryName.trim().isEmpty()) {
            throw new IllegalArgumentException("Tên danh mục không được để trống.");
        }

        // Giới hạn độ dài mã
        if (categoryCode.trim().length() > 20) {
            throw new IllegalArgumentException("Mã danh mục tối đa 20 ký tự.");
        }

        // Giới hạn độ dài tên
        if (categoryName.trim().length() > 150) {
            throw new IllegalArgumentException("Tên danh mục tối đa 150 ký tự.");
        }

        // Giới hạn độ dài nhà sản xuất (nếu có)
        if (manufacturer != null && manufacturer.trim().length() > 150) {
            throw new IllegalArgumentException("Nhà sản xuất tối đa 150 ký tự.");
        }
    }

    // Chuẩn hóa dữ liệu (trim, null nếu rỗng)
    private String normalize(String value) {
        return (value == null || value.trim().isEmpty()) ? null : value.trim();
    }
}