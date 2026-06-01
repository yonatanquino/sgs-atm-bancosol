package com.example.sgsatm.repository;

import com.example.sgsatm.entity.ServicePayment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ServicePaymentRepository extends JpaRepository<ServicePayment, Long> {
}
