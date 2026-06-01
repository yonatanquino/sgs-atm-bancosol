package com.example.sgsatm.repository;

import com.example.sgsatm.entity.BanknoteRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BanknoteRecordRepository extends JpaRepository<BanknoteRecord, Long> {
    Optional<BanknoteRecord> findByDenominationAndSeriesIgnoreCaseAndSerialNumber(Integer denomination, String series, String serialNumber);
    boolean existsByDenominationAndSeriesIgnoreCaseAndSerialNumber(Integer denomination, String series, String serialNumber);
}
