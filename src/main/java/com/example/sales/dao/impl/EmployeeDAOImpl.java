package com.example.sales.dao.impl;

import com.example.sales.config.JpaUtil;
import com.example.sales.dao.EmployeeDAO;
import com.example.sales.model.entity.Employee;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.util.List;
import java.util.Optional;

public class EmployeeDAOImpl implements EmployeeDAO {
    @Override
    public List<Employee> findAll() {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Lấy toàn bộ Employee, sắp xếp để đảm bảo thứ tự ổn định
            return em.createQuery("SELECT e FROM Employee e ORDER BY e.id", Employee.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public Optional<Employee> findById(Long id) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // Dùng Optional để tránh null khi không tìm thấy
            return Optional.ofNullable(em.find(Employee.class, id));
        } finally {
            em.close();
        }
    }

    @Override
    public Optional<Employee> findByCode(String code) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            // So sánh không phân biệt hoa thường để tránh lỗi nhập liệu
            // Dùng findFirst để tránh exception khi không có kết quả
            return em.createQuery("""
                SELECT e FROM Employee e
                WHERE LOWER(e.employeeCode) = LOWER(:code)
                """, Employee.class)
                    .setParameter("code", code)
                    .getResultList().stream().findFirst();
        } finally {
            em.close();
        }
    }

    @Override
    public List<Employee> searchByKeyword(String keyword) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            keyword = keyword.trim().toLowerCase();

            return em.createQuery("""
            SELECT e FROM Employee e
            WHERE LOWER(e.employeeCode) LIKE :kw
               OR LOWER(e.fullName) LIKE :kw
            """, Employee.class)
                    .setParameter("kw", "%" + keyword + "%")
                    .getResultList();

        } finally {
            em.close();
        }
    }

    @Override
    public Employee save(Employee entity) {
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
    public Employee update(Employee entity) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            // merge dùng cho entity đã tồn tại hoặc detached
            Employee merged = em.merge(entity);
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
            Employee e = em.find(Employee.class, id);
            if (e != null) em.remove(e);
            tx.commit();
        } catch (Exception ex) {
            if (tx.isActive()) tx.rollback();
            throw ex;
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
                SELECT COUNT(e) FROM Employee e
                WHERE LOWER(e.employeeCode) = LOWER(:code)
                """, Long.class)
                    .setParameter("code", code)
                    .getSingleResult();
            return count > 0;
        } finally {
            em.close();
        }
    }
}
