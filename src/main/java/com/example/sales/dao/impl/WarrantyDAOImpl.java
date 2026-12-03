package com.example.sales.dao.impl;

import com.example.sales.config.JpaUtil;
import com.example.sales.dao.WarrantyDAO;
import com.example.sales.model.entity.Warranty;
import jakarta.persistence.*;

import java.util.List;
import java.util.Optional;

public class WarrantyDAOImpl implements WarrantyDAO {
    @Override
    public List<Warranty> findAll() {
        // Lấy danh sách tất cả bảo hành
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery("SELECT w FROM Warranty w", Warranty.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public Optional<Warranty> findById(Long id) {
        // Tìm bảo hành theo id
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Dùng Optional để tránh null
            return Optional.ofNullable(em.find(Warranty.class, id));
        } finally {
            em.close();
        }
    }

    @Override
    public Optional<Warranty> findBySerialNumber(String serial) {
        // Tìm bảo hành theo số serial
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // So sánh không phân biệt hoa thường để tránh lỗi nhập liệu
            // Dùng findFirst để tránh exception khi không có kết quả
            return em.createQuery("""
                SELECT w FROM Warranty w
                WHERE LOWER(w.serialNumber) = LOWER(:serial)
                """, Warranty.class)
                    .setParameter("serial", serial)
                    .getResultList().stream().findFirst();
        } finally {
            em.close();
        }
    }

    @Override
    public List<Warranty> findByProductId(Long productId) {
        // Lấy danh sách bảo hành theo sản phẩm
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Lọc theo quan hệ với Vehicles (ManyToOne)
            return em.createQuery("""
                SELECT w FROM Warranty w
                WHERE w.vehicles.id = :productId
                """, Warranty.class)
                    .setParameter("productId", productId)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public Warranty save(Warranty entity) {
        // Thêm mới bảo hành
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            // persist dùng cho entity mới
            em.persist(entity);
            tx.commit();
            return entity;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback(); // rollback nếu lỗi
            throw e;
        } finally {
            em.close();
        }
    }

    @Override
    public Warranty update(Warranty entity) {
        // Cập nhật thông tin bảo hành
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            // merge dùng cho entity đã tồn tại hoặc detached
            Warranty merged = em.merge(entity);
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
        // Xóa bảo hành theo id
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            // Kiểm tra tồn tại trước khi xóa
            Warranty w = em.find(Warranty.class, id);
            if (w != null) em.remove(w);
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    @Override
    public boolean existsBySerialNumber(String serial) {
        // Kiểm tra bảo hành có tồn tại theo serial
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Dùng COUNT để kiểm tra nhanh và tối ưu
            Long count = em.createQuery("""
                SELECT COUNT(w) FROM Warranty w
                WHERE LOWER(w.serialNumber) = LOWER(:serial)
                """, Long.class)
                    .setParameter("serial", serial)
                    .getSingleResult();
            return count > 0;
        } finally {
            em.close();
        }
    }
}