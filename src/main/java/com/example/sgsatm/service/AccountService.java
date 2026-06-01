package com.example.sgsatm.service;

import com.example.sgsatm.dto.ReceiptDto;
import com.example.sgsatm.entity.*;
import com.example.sgsatm.repository.AccountRepository;
import com.example.sgsatm.repository.ServicePaymentRepository;
import com.example.sgsatm.repository.TransactionRepository;
import com.example.sgsatm.repository.TransferRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class AccountService {
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final TransferRepository transferRepository;
    private final ServicePaymentRepository servicePaymentRepository;
    private final SecurityLogService securityLogService;
    private final CashInventoryService cashInventoryService;
    private final TransactionAuditService transactionAuditService;
    private final MessageSource messageSource;

    public AccountService(AccountRepository accountRepository,
                          TransactionRepository transactionRepository,
                          TransferRepository transferRepository,
                          ServicePaymentRepository servicePaymentRepository,
                          SecurityLogService securityLogService,
                          CashInventoryService cashInventoryService,
                          TransactionAuditService transactionAuditService,
                          MessageSource messageSource) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.transferRepository = transferRepository;
        this.servicePaymentRepository = servicePaymentRepository;
        this.securityLogService = securityLogService;
        this.cashInventoryService = cashInventoryService;
        this.transactionAuditService = transactionAuditService;
        this.messageSource = messageSource;
    }

    public List<Account> findUserAccounts(User user) { return accountRepository.findByUser(user); }

    public Account getPrimaryAccount(User user) {
        return accountRepository.findByUser(user).stream()
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(msg("account.error.none")));
    }

    public List<Transaction> getLastTransactions(Account account) {
        return transactionRepository.findTop10ByAccountOrderByCreatedAtDesc(account);
    }

    public List<Transaction> getLastFiveTransactions(Account account) {
        return transactionRepository.findTop5ByAccountOrderByCreatedAtDesc(account);
    }

    public String remainingLimitTime(Account account) {
        if (!account.isLimitActive()) return msg("limits.noTemporalActive");
        java.time.Duration duration = java.time.Duration.between(LocalDateTime.now(), account.getLimitExpiresAt());
        long hours = duration.toHours();
        long minutes = duration.toMinutes() % 60;
        return hours + " h " + minutes + " min";
    }

    @Transactional
    public void updateTransactionLimit(Account account, BigDecimal limit, int durationHours) {
        if (account.isLimitActive()) {
            throw new IllegalStateException(msg("limits.error.wait"));
        }
        account.setTransactionLimit(limit);
        account.setLimitExpiresAt(LocalDateTime.now().plusHours(durationHours));
        accountRepository.save(account);
    }

    @Transactional
    public ReceiptDto deposit(String targetAccountNumber, BigDecimal amount, User user, HttpServletRequest request) {
        if (targetAccountNumber == null || targetAccountNumber.trim().isEmpty()) {
            throw new IllegalArgumentException(msg("deposit.error.targetRequired"));
        }
        Account target = accountRepository.findByAccountNumber(targetAccountNumber.trim())
                .orElseThrow(() -> new IllegalArgumentException(msg("deposit.error.targetNotFound")));
        validateAccountActive(target);
        target.setBalance(target.getBalance().add(amount));
        accountRepository.save(target);
        createTransaction(target, amount, TransactionType.DEPOSIT, TransactionStatus.SUCCESS);
        securityLogService.log("DEPOSIT", "Deposit to account " + target.getAccountNumber(), "SUCCESS", user, request);
        return receipt("receipt.operation.deposit", target, amount);
    }

    @Transactional
    public ReceiptDto withdraw(Account account, BigDecimal amount, User user, HttpServletRequest request) {
        validateAccountActive(account);
        validateTransactionLimit(account, amount);
        validateDailyWithdrawalLimit(account, amount, user, request);
        if (account.getBalance().compareTo(amount) < 0) {
            recordFailed(account, amount, TransactionType.WITHDRAWAL, "WITHDRAWAL", "Insufficient balance", user, request);
            throw new IllegalArgumentException(msg("withdraw.error.insufficientBalance"));
        }
        try {
            cashInventoryService.dispenseForWithdrawal(amount, user, request);
        } catch (RuntimeException ex) {
            recordFailed(account, amount, TransactionType.WITHDRAWAL, "WITHDRAWAL", "ATM cash inventory insufficient", user, request);
            throw ex;
        }
        account.setBalance(account.getBalance().subtract(amount));
        accountRepository.save(account);
        createTransaction(account, amount, TransactionType.WITHDRAWAL, TransactionStatus.SUCCESS);
        securityLogService.log("WITHDRAWAL", "Withdrawal completed", "SUCCESS", user, request);
        return receipt("receipt.operation.withdraw", account, amount);
    }

    @Transactional
    public ReceiptDto transfer(Account source, String targetAccountNumber, BigDecimal amount, User user, HttpServletRequest request) {
        validateAccountActive(source);
        validateTransactionLimit(source, amount);
        Account target = accountRepository.findByAccountNumber(targetAccountNumber)
                .orElseThrow(() -> new IllegalArgumentException(msg("transfer.error.targetNotFound")));
        validateAccountActive(target);
        if (source.getId().equals(target.getId())) throw new IllegalArgumentException(msg("transfer.error.sameAccount"));
        if (source.getBalance().compareTo(amount) < 0) {
            recordFailed(source, amount, TransactionType.TRANSFER, "TRANSFER", "Insufficient balance", user, request);
            throw new IllegalArgumentException(msg("transfer.error.insufficientBalance"));
        }
        source.setBalance(source.getBalance().subtract(amount));
        target.setBalance(target.getBalance().add(amount));
        accountRepository.save(source);
        accountRepository.save(target);
        createTransaction(source, amount, TransactionType.TRANSFER, TransactionStatus.SUCCESS);
        createTransaction(target, amount, TransactionType.DEPOSIT, TransactionStatus.SUCCESS);
        Transfer transfer = new Transfer();
        transfer.setAmount(amount);
        transfer.setSourceAccount(source);
        transfer.setTargetAccount(target);
        transferRepository.save(transfer);
        securityLogService.log("TRANSFER", "Transfer to account " + targetAccountNumber, "SUCCESS", user, request);
        return receipt("receipt.operation.transfer", source, amount);
    }

    @Transactional
    public ReceiptDto payService(Account account, String serviceType, String company, String customerCode,
                                 String holderName, String monthsDue, BigDecimal amount,
                                 String paymentMode, String savedAlias,
                                 User user, HttpServletRequest request) {
        validateAccountActive(account);
        validateTransactionLimit(account, amount);
        if (account.getBalance().compareTo(amount) < 0) {
            recordFailed(account, amount, TransactionType.SERVICE_PAYMENT, "SERVICE_PAYMENT", "Insufficient balance", user, request);
            throw new IllegalArgumentException(msg("service.error.insufficientBalance"));
        }
        account.setBalance(account.getBalance().subtract(amount));
        accountRepository.save(account);

        ServicePayment payment = new ServicePayment();
        payment.setAccount(account);
        payment.setServiceType(serviceType);
        payment.setCompany(company);
        payment.setCustomerCode(customerCode);
        payment.setHolderName(holderName);
        payment.setMonthsDue(monthsDue);
        payment.setPaymentMode("DIRECTO");
        payment.setSavedAlias(savedAlias);
        payment.setAmount(amount);
        servicePaymentRepository.save(payment);

        createTransaction(account, amount, TransactionType.SERVICE_PAYMENT, TransactionStatus.SUCCESS);
        securityLogService.log("SERVICE_PAYMENT", "Direct service payment: " + serviceType + " - " + company, "SUCCESS", user, request);
        return receipt("receipt.operation.servicePayment", account, amount);
    }

    private void validateTransactionLimit(Account account, BigDecimal amount) {
        if (account.isLimitActive() && account.getTransactionLimit() != null && amount.compareTo(account.getTransactionLimit()) > 0) {
            throw new IllegalArgumentException(msg("limits.error.exceeded", remainingLimitTime(account)));
        }
    }

    private void validateDailyWithdrawalLimit(Account account, BigDecimal amount, User user, HttpServletRequest request) {
        LocalDate today = LocalDate.now();
        BigDecimal withdrawnToday = transactionRepository.sumAmountByAccountTypeStatusAndDateRange(
                account,
                TransactionType.WITHDRAWAL,
                TransactionStatus.SUCCESS,
                today.atStartOfDay(),
                today.plusDays(1).atStartOfDay()
        );
        BigDecimal projected = withdrawnToday.add(amount);
        if (projected.compareTo(account.getDailyLimit()) > 0) {
            recordFailed(account, amount, TransactionType.WITHDRAWAL, "WITHDRAWAL", "Daily withdrawal limit exceeded", user, request);
            BigDecimal remaining = account.getDailyLimit().subtract(withdrawnToday);
            if (remaining.compareTo(BigDecimal.ZERO) < 0) remaining = BigDecimal.ZERO;
            throw new IllegalArgumentException(msg("withdraw.error.dailyLimitAccumulated", remaining));
        }
    }

    private void validateAccountActive(Account account) {
        if (account == null || account.getStatus() != AccountStatus.ACTIVE) {
            throw new IllegalStateException(msg("account.error.blocked"));
        }
    }

    private void createTransaction(Account account, BigDecimal amount, TransactionType type, TransactionStatus status) {
        Transaction tx = new Transaction();
        tx.setAccount(account);
        tx.setAmount(amount);
        tx.setTransactionType(type);
        tx.setStatus(status);
        transactionRepository.save(tx);
    }

    private void recordFailed(Account account, BigDecimal amount, TransactionType type, String eventType, String description, User user, HttpServletRequest request) {
        transactionAuditService.record(account, amount, type, TransactionStatus.FAILED);
        securityLogService.log(eventType, description, "FAILED", user, request);
    }

    private ReceiptDto receipt(String operation, Account account, BigDecimal amount) {
        ReceiptDto receipt = new ReceiptDto();
        receipt.setOperation(operation);
        receipt.setOperationCode(operation);
        receipt.setAccountNumber(account.getAccountNumber());
        if (account.getUser() != null) {
            receipt.setClientName(account.getUser().getFullName());
        }
        receipt.setAmount(amount);
        receipt.setBalance(account.getBalance());
        receipt.setCreatedAt(LocalDateTime.now());
        receipt.setReference(UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        return receipt;
    }

    private String msg(String code, Object... args) {
        return messageSource.getMessage(code, args, code, LocaleContextHolder.getLocale());
    }
}
