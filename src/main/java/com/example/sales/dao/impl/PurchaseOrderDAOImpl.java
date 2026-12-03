package com.example.sales.dao.impl;

import com.example.sales.config.JpaUtil;
import com.example.sales.dao.PurchaseOrderDAO;
import com.example.sales.model.entity.PurchaseOrder;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class PurchaseOrderDAOImpl implements PurchaseOrderDAO {
    @Override
    public List<PurchaseOrder> findAll() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Lấy toàn bộ PurchaseOrder, sắp xếp theo id để đảm bảo thứ tự ổn định
            return em.createQuery("SELECT p FROM PurchaseOrder p ORDER BY p.id", PurchaseOrder.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public Optional<PurchaseOrder> findById(Long id) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Dùng Optional để tránh null khi không tìm thấy
            return Optional.ofNullable(em.find(PurchaseOrder.class, id));
        } finally {
            em.close();
        }
    }

    @Override
    public Optional<PurchaseOrder> findByCode(String code) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // So sánh không phân biệt hoa thường để tránh lỗi nhập liệu
            return em.createQuery("""
                SELECT p FROM PurchaseOrder p
                WHERE LOWER(p.orderCode) = LOWER(:code)
                """, PurchaseOrder.class)
                    .setParameter("code", code)
                    .getResultList().stream().findFirst();
        } finally {
            em.close();
        }
    }

    @Override
    public List<PurchaseOrder> findBySupplierId(Long supplierId) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Lọc đơn nhập theo supplier (quan hệ ManyToOne)
            return em.createQuery("""
            SELECT p FROM PurchaseOrder p
            WHERE p.supplier.id = :supplierId
            """, PurchaseOrder.class)
                    .setParameter("supplierId", supplierId)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public List<PurchaseOrder> findByDateRange(LocalDate from, LocalDate to) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Lọc theo khoảng thời gian (BETWEEN bao gồm cả from và to)
            return em.createQuery("""
                SELECT p FROM PurchaseOrder p
                WHERE p.orderDate BETWEEN :from AND :to
                """, PurchaseOrder.class)
                    .setParameter("from", from)
                    .setParameter("to", to)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public PurchaseOrder save(PurchaseOrder entity) {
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
    public PurchaseOrder update(PurchaseOrder entity) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            // merge dùng cho entity đã tồn tại hoặc detached
            PurchaseOrder merged = em.merge(entity);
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
            PurchaseOrder p = em.find(PurchaseOrder.class, id);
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
    public boolean existsByCode(String trim) {
        // Chưa implement logic kiểm tra tồn tại theo mã đơn
        return false;
    }
}