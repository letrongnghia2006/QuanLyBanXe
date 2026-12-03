package com.example.sales.dao.impl;

import com.example.sales.config.JpaUtil;
import com.example.sales.dao.ProductDAO;
import com.example.sales.model.entity.Vehicles;
import jakarta.persistence.*;

import java.util.List;
import java.util.Optional;

public class ProductDAOImpl implements ProductDAO {
    @Override
    public List<Vehicles> findAll() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Lấy toàn bộ Vehicles, sắp xếp theo id để đảm bảo thứ tự ổn định
            return em.createQuery("SELECT p FROM Vehicles p ORDER BY p.id", Vehicles.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public Optional<Vehicles> findById(Long id) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Dùng Optional để tránh null khi không tìm thấy
            return Optional.ofNullable(em.find(Vehicles.class, id));
        } finally {
            em.close();
        }
    }

    @Override
    public Optional<Vehicles> findBySku(String sku) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // So sánh SKU không phân biệt hoa thường để tránh lỗi nhập liệu
            // Dùng findFirst để tránh exception khi không có kết quả
            return em.createQuery("""
                SELECT p FROM Vehicles p
                WHERE LOWER(p.sku) = LOWER(:sku)
                """, Vehicles.class)
                    .setParameter("sku", sku)
                    .getResultList().stream().findFirst();
        } finally {
            em.close();
        }
    }

    @Override
    public List<Vehicles> searchByKeyword(String keyword) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            keyword = keyword.trim().toLowerCase();

            return em.createQuery("""
            SELECT p FROM Vehicles p
            WHERE LOWER(p.productName) LIKE :kw
               OR LOWER(p.sku) LIKE :kw
            """, Vehicles.class)
                    .setParameter("kw", "%" + keyword + "%")
                    .getResultList();

        } finally {
            em.close();
        }
    }

    @Override
    public List<Vehicles> findByCategoryId(Long categoryId) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Lọc Vehicles theo categoryId (quan hệ ManyToOne)
            return em.createQuery("""
            SELECT p
            FROM Vehicles p
            WHERE p.category.id = :categoryId
            ORDER BY p.id
            """, Vehicles.class)
                    .setParameter("categoryId", categoryId)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public Vehicles save(Vehicles entity) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            // persist dùng cho entity mới
            em.persist(entity);
            tx.commit();
            return entity;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback(); // đảm bảo an toàn dữ liệu
            throw e;
        } finally {
            em.close();
        }
    }

    @Override
    public Vehicles update(Vehicles entity) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            // merge dùng cho entity đã tồn tại hoặc detached
            Vehicles merged = em.merge(entity);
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
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            // Kiểm tra tồn tại trước khi xóa để tránh lỗi
            Vehicles p = em.find(Vehicles.class, id);
            if (p != null) em.remove(p);
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    @Override
    public boolean existsBySku(String sku) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Dùng COUNT để kiểm tra tồn tại SKU (tránh query object)
            Long count = em.createQuery("""
                SELECT COUNT(p) FROM Vehicles p
                WHERE LOWER(p.sku) = LOWER(:sku)
                """, Long.class)
                    .setParameter("sku", sku)
                    .getSingleResult();
            return count > 0;
        } finally {
            em.close();
        }
    }
}