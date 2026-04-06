package com.finance.repository;

import com.finance.model.Transaction;
import com.finance.model.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    // Filtered query for listing (supports partial filters)
    @Query("""
        SELECT t FROM Transaction t
        WHERE t.deleted = false
          AND (:type IS NULL OR t.type = :type)
          AND (:category IS NULL OR LOWER(t.category) LIKE LOWER(CONCAT('%', :category, '%')))
          AND (:dateFrom IS NULL OR t.date >= :dateFrom)
          AND (:dateTo IS NULL OR t.date <= :dateTo)
        ORDER BY t.date DESC, t.createdAt DESC
        """)
    Page<Transaction> findFiltered(
        @Param("type") TransactionType type,
        @Param("category") String category,
        @Param("dateFrom") LocalDate dateFrom,
        @Param("dateTo") LocalDate dateTo,
        Pageable pageable
    );

    // Sum by type (INCOME or EXPENSE)
    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t WHERE t.deleted = false AND t.type = :type")
    BigDecimal sumByType(@Param("type") TransactionType type);

    // Category breakdown for dashboard
    @Query("""
        SELECT t.category, COALESCE(SUM(t.amount), 0)
        FROM Transaction t
        WHERE t.deleted = false AND t.type = :type
        GROUP BY t.category
        ORDER BY SUM(t.amount) DESC
        """)
    List<Object[]> sumGroupedByCategory(@Param("type") TransactionType type);

    // All active transactions — used by DashboardService.buildMonthlyTrend() in Java
    @Query("SELECT t FROM Transaction t WHERE t.deleted = false ORDER BY t.date ASC")
    List<Transaction> findAllActive();

    // Recent N transactions for dashboard widget
    @Query("SELECT t FROM Transaction t WHERE t.deleted = false ORDER BY t.date DESC, t.createdAt DESC")
    List<Transaction> findRecent(Pageable pageable);

    long countByDeletedFalse();
}