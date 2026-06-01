package com.example.sgsatm.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ReceiptDto {
    private String operation;
    private String operationCode;
    private String accountNumber;
    private String clientName;
    private BigDecimal amount;
    private BigDecimal balance;
    private LocalDateTime createdAt;
    private String reference;

    public String getOperation() { return operation; }
    public void setOperation(String operation) { this.operation = operation; }
    public String getOperationCode() { return operationCode; }
    public void setOperationCode(String operationCode) { this.operationCode = operationCode; }
    public String getAccountNumber() { return accountNumber; }
    public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }
    public String getClientName() { return clientName; }
    public void setClientName(String clientName) { this.clientName = clientName; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }
}
