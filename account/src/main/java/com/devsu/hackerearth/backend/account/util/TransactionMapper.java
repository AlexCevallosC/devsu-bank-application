package com.devsu.hackerearth.backend.account.util;

import org.springframework.stereotype.Component;

import com.devsu.hackerearth.backend.account.model.Transaction;
import com.devsu.hackerearth.backend.account.model.dto.TransactionDto;

@Component
public class TransactionMapper {

    public TransactionDto toDto(Transaction transaction) {
        TransactionDto dto = new TransactionDto(
            transaction.getId(),
            transaction.getDate(),
            transaction.getType(),
            transaction.getAmount(),
            transaction.getBalance(),
            transaction.getAccountId()
        );
        return dto;
    }

    public Transaction toEntity(TransactionDto dto) {
        Transaction transaction = new Transaction();
        transaction.setId(dto.getId());
        transaction.setDate(dto.getDate());
        transaction.setType(dto.getType());
        transaction.setAmount(dto.getAmount());
        transaction.setBalance(dto.getBalance());
        transaction.setAccountId(dto.getAccountId());
        return transaction;
    }
}