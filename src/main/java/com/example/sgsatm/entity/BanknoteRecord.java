package com.example.sgsatm.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "banknote_records",
       uniqueConstraints = @UniqueConstraint(name = "uk_banknote_record", columnNames = {"denomination", "series", "serial_number"}))
public class BanknoteRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "banknote_id")
    private Long id;

    @Column(nullable = false)
    private Integer denomination;

    @Column(nullable = false, length = 5)
    private String series;

    @Column(name = "serial_number", nullable = false, length = 50)
    private String serialNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private BanknoteStatus status;

    @Column(length = 255)
    private String reason;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Integer getDenomination() { return denomination; }
    public void setDenomination(Integer denomination) { this.denomination = denomination; }
    public String getSeries() { return series; }
    public void setSeries(String series) { this.series = series; }
    public String getSerialNumber() { return serialNumber; }
    public void setSerialNumber(String serialNumber) { this.serialNumber = serialNumber; }
    public BanknoteStatus getStatus() { return status; }
    public void setStatus(BanknoteStatus status) { this.status = status; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
