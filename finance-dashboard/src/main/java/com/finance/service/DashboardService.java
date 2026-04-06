package com.finance.service;

import com.finance.dto.DashboardSummaryDTO;
import com.finance.model.Transaction;
import com.finance.model.TransactionType;
import com.finance.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final TransactionRepository transactionRepository;

    public DashboardSummaryDTO getSummary() {
        BigDecimal totalIncome   = transactionRepository.sumByType(TransactionType.INCOME);
        BigDecimal totalExpenses = transactionRepository.sumByType(TransactionType.EXPENSE);
        BigDecimal netBalance    = totalIncome.subtract(totalExpenses);

        Map<String, BigDecimal> incomeByCategory  = groupedByCategory(TransactionType.INCOME);
        Map<String, BigDecimal> expenseByCategory = groupedByCategory(TransactionType.EXPENSE);
        Map<String, BigDecimal> monthlyTrend      = buildMonthlyTrend();  // now pure Java

        long totalTransactions = transactionRepository.countByDeletedFalse();

        return DashboardSummaryDTO.builder()
            .totalIncome(totalIncome)
            .totalExpenses(totalExpenses)
            .netBalance(netBalance)
            .totalTransactions(totalTransactions)
            .incomeByCategory(incomeByCategory)
            .expenseByCategory(expenseByCategory)
            .monthlyTrendMap(monthlyTrend)
            .build();
    }

    public List<Transaction> getRecentTransactions(int limit) {
        return transactionRepository.findRecent(PageRequest.of(0, limit));
    }

    private Map<String, BigDecimal> groupedByCategory(TransactionType type) {
        List<Object[]> rows = transactionRepository.sumGroupedByCategory(type);
        Map<String, BigDecimal> result = new LinkedHashMap<>();
        for (Object[] row : rows) {
            result.put((String) row[0], (BigDecimal) row[1]);
        }
        return result;
    }

    private Map<String, BigDecimal> buildMonthlyTrend() {
        // Fetch all active transactions, group by "YYYY-MM" in Java
        List<Transaction> all = transactionRepository.findAllActive();
        Map<String, BigDecimal> trend = new TreeMap<>(); // TreeMap keeps months sorted

        for (Transaction t : all) {
            // Format: "2026-04"
            String month = String.format("%d-%02d",
                t.getDate().getYear(),
                t.getDate().getMonthValue());

            BigDecimal contribution = t.getType() == TransactionType.INCOME
                ? t.getAmount()
                : t.getAmount().negate();

            trend.merge(month, contribution, BigDecimal::add);
        }

        return trend;
    }
}