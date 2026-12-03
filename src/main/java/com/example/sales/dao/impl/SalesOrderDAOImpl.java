package com.example.sales.dao.impl;

import com.example.sales.config.JpaUtil;
import com.example.sales.dao.SalesOrderDAO;
import com.example.sales.model.entity.SalesOrder;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class SalesOrderDAOImpl implements SalesOrderDAO {
    @Override
    public List<SalesOrder> findAll() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Lấy toàn bộ SalesOrder, sắp xếp theo id để đảm bảo thứ tự ổn định
            return em.createQuery("SELECT s FROM SalesOrder s ORDER BY s.id", SalesOrder.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public Optional<SalesOrder> findById(Long id) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Dùng Optional để tránh null khi không tìm thấy
            return Optional.ofNullable(em.find(SalesOrder.class, id));
        } finally {
            em.close();
        }
    }

    @Override
    public Optional<SalesOrder> findByCode(String code) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // So sánh không phân biệt hoa thường để tránh lỗi nhập liệu
            return em.createQuery("""
                SELECT s FROM SalesOrder s
                WHERE LOWER(s.orderCode) = LOWER(:code)
                """, SalesOrder.class)
                    .setParameter("code", code)
                    .getResultList().stream().findFirst();
        } finally {
            em.close();
        }
    }

    @Override
    public List<SalesOrder> findByCustomerId(Long customerId) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Lọc đơn bán theo customer (quan hệ ManyToOne)
            return em.createQuery("""
            SELECT s FROM SalesOrder s
            WHERE s.customer.id = :customerId
            """, SalesOrder.class)
                    .setParameter("customerId", customerId)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public List<SalesOrder> findByDateRange(LocalDate from, LocalDate to) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Lọc theo khoảng thời gian (BETWEEN bao gồm cả from và to)
            return em.createQuery("""
                SELECT s FROM SalesOrder s
                WHERE s.orderDate BETWEEN :from AND :to
                """, SalesOrder.class)
                    .setParameter("from", from)
                    .setParameter("to", to)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public SalesOrder save(SalesOrder entity) {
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
    public SalesOrder update(SalesOrder entity) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            // merge dùng cho entity đã tồn tại hoặc detached
            SalesOrder merged = em.merge(entity);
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
            SalesOrder s = em.find(SalesOrder.class, id);
            if (s != null) em.remove(s);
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