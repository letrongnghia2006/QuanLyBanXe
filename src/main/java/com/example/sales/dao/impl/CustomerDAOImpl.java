package com.example.sales.dao.impl;

import com.example.sales.config.JpaUtil;
import com.example.sales.dao.CustomerDAO;
import com.example.sales.model.entity.Customer;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.util.List;
import java.util.Optional;

public class CustomerDAOImpl implements CustomerDAO {
    @Override
    public List<Customer> findAll() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Lấy toàn bộ Customer, có sắp xếp để đảm bảo thứ tự ổn định
            return em.createQuery("""
                SELECT c
                FROM Customer c
                ORDER BY c.id
                """, Customer.class).getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public Optional<Customer> findById(Long id) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Dùng Optional để xử lý trường hợp không tồn tại,
            // Optional trong Java là một class thuộc package java.util, dùng để tránh lỗi NullPointerException khi xử lý giá trị có thể null
            return Optional.ofNullable(em.find(Customer.class, id));
        } finally {
            em.close();
        }
    }

    @Override
    public Optional<Customer> findByCode(String customerCode) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // So sánh không phân biệt hoa thường để tránh lỗi nhập liệu
            // Dùng findFirst thay vì getSingleResult để tránh exception
            List<Customer> list = em.createQuery("""
                SELECT c
                FROM Customer c
                WHERE LOWER(c.customerCode) = LOWER(:customerCode)
                """, Customer.class)
                    .setParameter("customerCode", customerCode)
                    .getResultList();

            return list.stream().findFirst();
        } finally {
            em.close();
        }
    }

    @Override
    public List<Customer> searchByKeyword(String keyword) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            keyword = keyword.trim().toLowerCase();

            return em.createQuery("""
            SELECT c
            FROM Customer c
            WHERE LOWER(c.customerCode) LIKE :kw
               OR LOWER(c.fullName) LIKE :kw
               OR LOWER(COALESCE(c.phone, '')) LIKE :kw
            ORDER BY c.fullName
            """, Customer.class)
                    .setParameter("kw", "%" + keyword + "%")
                    .getResultList();

        } finally {
            em.close();
        }
    }

    @Override
    public Customer save(Customer customer) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();
            // persist dùng cho entity mới
            em.persist(customer);
            tx.commit();
            return customer;
        } catch (Exception e) {
            if (tx.isActive()) {
                tx.rollback(); // đảm bảo không lỗi dữ liệu
            }
            throw e;
        } finally {
            em.close();
        }
    }

    @Override
    public Customer update(Customer customer) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();
            // merge dùng cho entity đã tồn tại hoặc detached
            Customer merged = em.merge(customer);
            tx.commit();
            return merged;
        } catch (Exception e) {
            if (tx.isActive()) {
                tx.rollback();
            }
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
            Customer customer = em.find(Customer.class, id);
            if (customer != null) {
                em.remove(customer);
            }
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    @Override
    public boolean existsByCode(String trim) {
        // Chưa implement logic kiểm tra tồn tại theo mã
        return false;
    }


}
