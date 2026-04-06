package com.finance.dto;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import com.finance.model.TransactionType;

import lombok.Data;

@Data
public class TransactionFilterDTO {
	
	private TransactionType type;
	private String category;
	
	@DateTimeFormat(iso=DateTimeFormat.ISO.DATE)
	private LocalDate dateFrom;
	
	@DateTimeFormat(iso=DateTimeFormat.ISO.DATE)
	private LocalDate dateTo;
	
	private int page=0;
	private int size=10;

}
