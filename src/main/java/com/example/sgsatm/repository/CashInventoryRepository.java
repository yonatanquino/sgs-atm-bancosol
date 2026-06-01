package com.example.sgsatm.repository;

import com.example.sgsatm.entity.CashInventory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CashInventoryRepository extends JpaRepository<CashInventory, Long> {
    boolean existsByDenomination(Integer denomination);
    List<CashInventory> findAllByOrderByDenominationDesc();
}
