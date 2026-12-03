package com.example.sales.dao.impl;

import com.example.sales.config.JpaUtil;
import com.example.sales.dao.CategoryDAO;
import com.example.sales.model.entity.Category;
import jakarta.persistence.*;

import java.util.List;
import java.util.Optional;

public class CategoryDAOImpl implements CategoryDAO {
    @Override
    public List<Category> findAll() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Query toàn bộ Category, có sắp xếp để đảm bảo thứ tự ổn định
            return em.createQuery("SELECT c FROM Category c ORDER BY c.id", Category.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public Optional<Category> findById(Long id) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Dùng Optional để tránh null khi không tìm thấy
            return Optional.ofNullable(em.find(Category.class, id));
        } finally {
            em.close();
        }
    }

    @Override
    public Optional<Category> findByCode(String code) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return em.createQuery("SELECT c FROM Category c WHERE c.categoryCode = :code", Category.class)
                    .setParameter("code", code)
                    .getResultStream()
                    .findFirst();
        } finally {
            em.close();
        }
    }

    @Override
    public List<Category> searchByKeyword(String keyword) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            keyword = keyword.trim().toLowerCase();

            return em.createQuery("""
            SELECT c FROM Category c
            WHERE LOWER(c.categoryCode) LIKE :kw
               OR LOWER(c.categoryName) LIKE :kw
               OR LOWER(COALESCE(c.manufacturer,'')) LIKE :kw
            ORDER BY c.categoryName
            """, Category.class)
                    .setParameter("kw", "%" + keyword + "%")
                    .getResultList();

        } finally {
            em.close();
        }
    }

    @Override
    public Category save(Category entity) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            // persist chỉ dùng cho entity mới
            em.persist(entity); //Đây là lệnh trong JPA dùng để lưu (INSERT) một object vào database
            tx.commit();
            return entity;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback(); // đảm bảo không lỗi dữ liệu
            throw e;
        } finally {
            em.close();
        }
    }

    @Override
    public Category update(Category entity) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction(); //Các thao tác với database (INSERT, UPDATE, DELETE) được thực hiện an toàn, toàn vẹn, và có thể rollback nếu lỗi.
        try {
            tx.begin();
            // merge dùng cho entity đã tồn tại hoặc detached
            Category merged = em.merge(entity);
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
            // Chỉ xóa khi tồn tại để tránh exception
            Category c = em.find(Category.class, id);
            if (c != null) em.remove(c);
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    @Override
    public boolean existsByCode(String code) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Dùng COUNT để kiểm tra tồn tại thay vì query object
            Long count = em.createQuery("""
                SELECT COUNT(c) FROM Category c
                WHERE LOWER(c.categoryCode) = LOWER(:code)
                """, Long.class)
                    .setParameter("code", code)
                    .getSingleResult();
            return count > 0;
        } finally {
            em.close();
        }
    }
}
