package com.finance.dto;

import java.math.BigDecimal;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardSummaryDTO {
	private BigDecimal totalIncome;
	private BigDecimal totalExpenses;
	private BigDecimal netBalance;
	private long totalTransactions;
	private Map<String, BigDecimal> incomeByCategory;
	private Map<String, BigDecimal> expenseByCategory;
	private Map<String, BigDecimal> monthlyTrendMap;

}
