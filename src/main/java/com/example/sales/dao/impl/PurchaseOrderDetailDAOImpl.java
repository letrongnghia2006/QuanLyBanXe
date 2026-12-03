package com.example.sales.dao.impl;

import com.example.sales.config.JpaUtil;
import com.example.sales.dao.PurchaseOrderDetailDAO;
import com.example.sales.model.entity.PurchaseOrderDetail;
import jakarta.persistence.*;

import java.util.List;
import java.util.Optional;

public class PurchaseOrderDetailDAOImpl implements PurchaseOrderDetailDAO {
    @Override
    public List<PurchaseOrderDetail> findAll() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Lấy toàn bộ chi tiết đơn nhập
            return em.createQuery("SELECT d FROM PurchaseOrderDetail d", PurchaseOrderDetail.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public Optional<PurchaseOrderDetail> findById(Long id) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Dùng Optional để tránh null khi không tìm thấy
            return Optional.ofNullable(em.find(PurchaseOrderDetail.class, id));
        } finally {
            em.close();
        }
    }

    @Override
    public List<PurchaseOrderDetail> findByOrderId(Long orderId) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Lấy danh sách chi tiết theo id của đơn nhập (quan hệ ManyToOne)
            return em.createQuery("""
                SELECT d FROM PurchaseOrderDetail d
                WHERE d.order.id = :orderId
                """, PurchaseOrderDetail.class)
                    .setParameter("orderId", orderId)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public PurchaseOrderDetail save(PurchaseOrderDetail entity) {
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
    public PurchaseOrderDetail update(PurchaseOrderDetail entity) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            // merge dùng cho entity đã tồn tại hoặc detached
            PurchaseOrderDetail merged = em.merge(entity);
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
            PurchaseOrderDetail d = em.find(PurchaseOrderDetail.class, id);
            if (d != null) em.remove(d);
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }
}