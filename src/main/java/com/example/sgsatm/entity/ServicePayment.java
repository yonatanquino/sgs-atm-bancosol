package com.example.sgsatm.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "service_payments")
public class ServicePayment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "payment_id")
    private Long id;

    @Column(name = "service_type", nullable = false)
    private String serviceType;

    @Column(name = "company", nullable = false)
    private String company;

    @Column(name = "customer_code", nullable = false)
    private String customerCode;

    @Column(name = "holder_name", nullable = false)
    private String holderName;

    @Column(name = "months_due")
    private String monthsDue;

    @Column(name = "payment_mode")
    private String paymentMode;

    @Column(name = "saved_alias")
    private String savedAlias;

    @Column(nullable = false)
    private BigDecimal amount;

    @Column(nullable = false)
    private String status = "PAGADO";

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id")
    private Account account;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getServiceType() { return serviceType; }
    public void setServiceType(String serviceType) { this.serviceType = serviceType; }
    public String getCompany() { return company; }
    public void setCompany(String company) { this.company = company; }
    public String getCustomerCode() { return customerCode; }
    public void setCustomerCode(String customerCode) { this.customerCode = customerCode; }
    public String getHolderName() { return holderName; }
    public void setHolderName(String holderName) { this.holderName = holderName; }
    public String getMonthsDue() { return monthsDue; }
    public void setMonthsDue(String monthsDue) { this.monthsDue = monthsDue; }
    public String getPaymentMode() { return paymentMode; }
    public void setPaymentMode(String paymentMode) { this.paymentMode = paymentMode; }
    public String getSavedAlias() { return savedAlias; }
    public void setSavedAlias(String savedAlias) { this.savedAlias = savedAlias; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public Account getAccount() { return account; }
    public void setAccount(Account account) { this.account = account; }
}
