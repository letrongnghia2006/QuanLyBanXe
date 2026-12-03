package com.example.sales.dao.impl;

import com.example.sales.config.JpaUtil;
import com.example.sales.dao.SalesOrderDetailDAO;
import com.example.sales.model.entity.SalesOrderDetail;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.util.List;
import java.util.Optional;

public class SalesOrderDetailDAOImpl implements SalesOrderDetailDAO {
    @Override
    public List<SalesOrderDetail> findAll() {
        // Lấy EntityManager để làm việc với database
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Tạo câu JPQL query:
            // SELECT d: lấy toàn bộ đối tượng SalesOrderDetail (alias là d)
            // FROM SalesOrderDetail d: từ bảng/entity SalesOrderDetail
            // ORDER BY d.id: sắp xếp theo id tăng dần
            return em.createQuery("""
                    SELECT d
                    FROM SalesOrderDetail d
                    ORDER BY d.id
                    """, SalesOrderDetail.class)
                    // Thực thi query và trả về danh sách kết quả
                    .getResultList();
        } finally {
            // Đóng EntityManager để tránh leak tài nguyên
            em.close();
        }
    }

    @Override
    public Optional<SalesOrderDetail> findById(Long id) {
        // Tạo EntityManager
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // em.find(): tìm entity theo primary key (id)
            // Optional.ofNullable: tránh null pointer, trả về Optional
            return Optional.ofNullable(em.find(SalesOrderDetail.class, id));
        } finally {
            // Đóng EntityManager
            em.close();
        }
    }

    @Override
    public List<SalesOrderDetail> findByOrderId(Long orderId) {
        // Tạo EntityManager
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // JPQL query:
            // Lấy danh sách chi tiết đơn hàng theo orderId
            return em.createQuery("""
                    SELECT d
                    FROM SalesOrderDetail d
                    WHERE d.order.id = :orderId
                    ORDER BY d.id
                    """, SalesOrderDetail.class)
                    // Gán giá trị cho parameter :orderId
                    .setParameter("orderId", orderId)
                    // Thực thi và trả về list
                    .getResultList();
        } finally {
            // Đóng EntityManager
            em.close();
        }
    }

    @Override
    public SalesOrderDetail save(SalesOrderDetail entity) {
        // Tạo EntityManager
        EntityManager em = JpaUtil.getEntityManager();
        // Lấy transaction để quản lý commit/rollback
        EntityTransaction tx = em.getTransaction();
        try {
            // Bắt đầu transaction
            tx.begin();

            // persist(): dùng để insert entity mới vào database
            em.persist(entity);

            // Commit dữ liệu xuống DB
            tx.commit();

            // Trả về entity vừa lưu
            return entity;
        } catch (Exception e) {
            // Nếu có lỗi và transaction đang hoạt động thì rollback
            if (tx.isActive()) tx.rollback();
            throw e; // ném lại exception
        } finally {
            // Đóng EntityManager
            em.close();
        }
    }

    @Override
    public SalesOrderDetail update(SalesOrderDetail entity) {
        // Tạo EntityManager
        EntityManager em = JpaUtil.getEntityManager();
        // Lấy transaction
        EntityTransaction tx = em.getTransaction();
        try {
            // Bắt đầu transaction
            tx.begin();

            // merge(): cập nhật entity (hoặc attach lại nếu detached)
            SalesOrderDetail merged = em.merge(entity);

            // Commit thay đổi
            tx.commit();

            // Trả về entity sau khi merge
            return merged;
        } catch (Exception e) {
            // Rollback nếu có lỗi
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            // Đóng EntityManager
            em.close();
        }
    }

    @Override
    public void deleteById(Long id) {
        // Tạo EntityManager
        EntityManager em = JpaUtil.getEntityManager();
        // Lấy transaction
        EntityTransaction tx = em.getTransaction();
        try {
            // Bắt đầu transaction
            tx.begin();

            // Tìm entity theo id
            SalesOrderDetail d = em.find(SalesOrderDetail.class, id);

            // Nếu tồn tại thì xóa
            if (d != null) {
                // remove(): xóa entity khỏi database
                em.remove(d);
            }

            // Commit thay đổi
            tx.commit();
        } catch (Exception e) {
            // Rollback nếu có lỗi
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            // Đóng EntityManager
            em.close();
        }
    }
}