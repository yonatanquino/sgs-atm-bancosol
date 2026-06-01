package com.example.sgsatm.repository;

import com.example.sgsatm.entity.Account;
import com.example.sgsatm.entity.Transaction;
import com.example.sgsatm.entity.TransactionStatus;
import com.example.sgsatm.entity.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findTop10ByAccountOrderByCreatedAtDesc(Account account);
    List<Transaction> findTop5ByAccountOrderByCreatedAtDesc(Account account);

    @Query("select coalesce(sum(t.amount), 0) from Transaction t " +
            "where t.account = :account and t.transactionType = :type and t.status = :status " +
            "and t.createdAt >= :start and t.createdAt < :end")
    BigDecimal sumAmountByAccountTypeStatusAndDateRange(@Param("account") Account account,
                                                        @Param("type") TransactionType type,
                                                        @Param("status") TransactionStatus status,
                                                        @Param("start") LocalDateTime start,
                                                        @Param("end") LocalDateTime end);
}
