package com.example.sales.dao.impl;

import com.example.sales.config.JpaUtil;
import com.example.sales.dao.SupplierDAO;
import com.example.sales.model.entity.Supplier;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.util.List;
import java.util.Optional;

public class SupplierDAOImpl implements SupplierDAO {
    @Override
    public List<Supplier> findAll() {
        // Lấy danh sách tất cả nhà cung cấp
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Sắp xếp theo id để đảm bảo thứ tự ổn định
            return em.createQuery("""
                SELECT s
                FROM Supplier s
                ORDER BY s.id
                """, Supplier.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public Optional<Supplier> findById(Long id) {
        // Tìm nhà cung cấp theo id
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Dùng Optional để tránh null
            return Optional.ofNullable(em.find(Supplier.class, id));
        } finally {
            em.close();
        }
    }

    @Override
    public Optional<Supplier> findByCode(String supplierCode) {
        // Tìm nhà cung cấp theo mã
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // So sánh không phân biệt hoa thường, tránh lỗi nhập liệu
            // Dùng findFirst để tránh exception khi không có kết quả
            List<Supplier> list = em.createQuery("""
                SELECT s
                FROM Supplier s
                WHERE LOWER(s.supplierCode) = LOWER(:code)
                """, Supplier.class)
                    .setParameter("code", supplierCode)
                    .getResultList();

            return list.stream().findFirst();
        } finally {
            em.close();
        }
    }

    @Override
    public List<Supplier> searchByKeyword(String keyword) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            keyword = keyword.trim().toLowerCase();

            return em.createQuery("""
            SELECT s
            FROM Supplier s
            WHERE LOWER(s.supplierCode) LIKE :kw
               OR LOWER(s.supplierName) LIKE :kw
               OR LOWER(COALESCE(s.phone, '')) LIKE :kw
               OR LOWER(COALESCE(s.email, '')) LIKE :kw
            ORDER BY s.supplierName
            """, Supplier.class)
                    .setParameter("kw", "%" + keyword + "%")
                    .getResultList();

        } finally {
            em.close();
        }
    }

    @Override
    public Supplier save(Supplier supplier) {
        // Thêm mới nhà cung cấp
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();
            // persist dùng cho entity mới
            em.persist(supplier);
            tx.commit();
            return supplier;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback(); // rollback nếu lỗi
            throw e;
        } finally {
            em.close();
        }
    }

    @Override
    public Supplier update(Supplier supplier) {
        // Cập nhật thông tin nhà cung cấp
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();
            // merge dùng cho entity đã tồn tại hoặc detached
            Supplier merged = em.merge(supplier);
            tx.commit();
            return merged;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    @Override
    public void deleteById(Long id) {
        // Xóa nhà cung cấp theo id
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();
            // Kiểm tra tồn tại trước khi xóa
            Supplier supplier = em.find(Supplier.class, id);
            if (supplier != null) {
                em.remove(supplier);
            }
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    @Override
    public boolean existsByCode(String supplierCode) {
        // Kiểm tra nhà cung cấp có tồn tại theo mã
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Dùng COUNT để kiểm tra nhanh và tối ưu
            Long count = em.createQuery("""
                SELECT COUNT(s)
                FROM Supplier s
                WHERE LOWER(s.supplierCode) = LOWER(:code)
                """, Long.class)
                    .setParameter("code", supplierCode)
                    .getSingleResult();

            return count != null && count > 0;
        } finally {
            em.close();
        }
    }
}