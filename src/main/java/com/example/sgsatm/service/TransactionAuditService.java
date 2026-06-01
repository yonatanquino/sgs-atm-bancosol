package com.example.sgsatm.service;

import com.example.sgsatm.entity.Account;
import com.example.sgsatm.entity.Transaction;
import com.example.sgsatm.entity.TransactionStatus;
import com.example.sgsatm.entity.TransactionType;
import com.example.sgsatm.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class TransactionAuditService {
    private final TransactionRepository transactionRepository;

    public TransactionAuditService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void record(Account account, BigDecimal amount, TransactionType type, TransactionStatus status) {
        Transaction tx = new Transaction();
        tx.setAccount(account);
        tx.setAmount(amount);
        tx.setTransactionType(type);
        tx.setStatus(status);
        transactionRepository.save(tx);
    }
}
