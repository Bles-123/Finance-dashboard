package com.finance.service;

import com.finance.dto.TransactionFilterDTO;
import com.finance.exception.ResourceNotFoundException;
import com.finance.model.Transaction;
import com.finance.model.User;
import com.finance.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class TransactionService {

    private final TransactionRepository transactionRepository;

    public Page<Transaction> findFiltered(TransactionFilterDTO filter) {
        return transactionRepository.findFiltered(
            filter.getType(),
            filter.getCategory(),
            filter.getDateFrom(),
            filter.getDateTo(),
            PageRequest.of(filter.getPage(), filter.getSize())
        );
    }

    public Transaction findById(Long id) {
        return transactionRepository.findById(id)
            .filter(t -> !t.isDeleted())
            .orElseThrow(() -> new ResourceNotFoundException("Transaction not found: " + id));
    }

    public Transaction create(Transaction transaction, User createdBy) {
        transaction.setCreatedBy(createdBy);
        transaction.setDeleted(false);
        return transactionRepository.save(transaction);
    }

    public Transaction update(Long id, Transaction updated) {
        Transaction existing = findById(id);
        existing.setAmount(updated.getAmount());
        existing.setType(updated.getType());
        existing.setCategory(updated.getCategory());
        existing.setDate(updated.getDate());
        existing.setDescription(updated.getDescription());
        return transactionRepository.save(existing);
    }

    // Soft delete
    public void softDelete(Long id) {
        Transaction transaction = findById(id);
        transaction.setDeleted(true);
        transactionRepository.save(transaction);
    }
}