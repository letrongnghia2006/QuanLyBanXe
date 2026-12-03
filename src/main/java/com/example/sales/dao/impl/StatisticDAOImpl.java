package com.example.sales.dao.impl;

import com.example.sales.config.JpaUtil; // Import cấu hình của bạn
import com.example.sales.dao.StatisticDAO;
import com.example.sales.model.dto.TransactionDTO;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class StatisticDAOImpl implements StatisticDAO {

    @Override
    public BigDecimal getTotalSales(LocalDate startDate, LocalDate endDate) {
        // Sử dụng try-with-resources để tự động đóng EntityManager (em.close())
        try (EntityManager em = JpaUtil.getEntityManager()) {
            String jpql = "SELECT SUM(o.totalAmount) FROM SalesOrder o " +
                    "WHERE o.orderDate BETWEEN :start AND :end";

            TypedQuery<BigDecimal> query = em.createQuery(jpql, BigDecimal.class);
            query.setParameter("start", startDate);
            query.setParameter("end", endDate);

            // Hàm SUM() luôn trả về 1 dòng (có thể là null nếu không có đơn nào)
            BigDecimal result = query.getSingleResult();
            return result != null ? result : BigDecimal.ZERO;
        }
    }

    @Override
    public BigDecimal getTotalPurchase(LocalDate startDate, LocalDate endDate) {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            String jpql = "SELECT SUM(p.totalAmount) FROM PurchaseOrder p " +
                    "WHERE p.orderDate BETWEEN :start AND :end";

            TypedQuery<BigDecimal> query = em.createQuery(jpql, BigDecimal.class);
            query.setParameter("start", startDate);
            query.setParameter("end", endDate);

            BigDecimal result = query.getSingleResult();
            return result != null ? result : BigDecimal.ZERO;
        }
    }

    @Override
    public List<TransactionDTO> getSalesTransactions(LocalDate startDate, LocalDate endDate) {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            // Sử dụng Constructor Expression tạo DTO trực tiếp từ JPQL
            String jpql = "SELECT new com.example.sales.model.dto.TransactionDTO(" +
                    "'BÁN', o.id, o.orderDate, o.totalAmount) " +
                    "FROM SalesOrder o WHERE o.orderDate BETWEEN :start AND :end";

            TypedQuery<TransactionDTO> query = em.createQuery(jpql, TransactionDTO.class);
            query.setParameter("start", startDate);
            query.setParameter("end", endDate);

            return query.getResultList();
        }
    }

    @Override
    public List<TransactionDTO> getPurchaseTransactions(LocalDate startDate, LocalDate endDate) {
        try (EntityManager em = JpaUtil.getEntityManager()) {
            String jpql = "SELECT new com.example.sales.model.dto.TransactionDTO(" +
                    "'NHẬP', p.id, p.orderDate, p.totalAmount) " +
                    "FROM PurchaseOrder p WHERE p.orderDate BETWEEN :start AND :end";

            TypedQuery<TransactionDTO> query = em.createQuery(jpql, TransactionDTO.class);
            query.setParameter("start", startDate);
            query.setParameter("end", endDate);

            return query.getResultList();
        }
    }
}