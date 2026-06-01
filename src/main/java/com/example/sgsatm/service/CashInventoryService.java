package com.example.sgsatm.service;

import com.example.sgsatm.entity.CashInventory;
import com.example.sgsatm.entity.User;
import com.example.sgsatm.repository.CashInventoryRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class CashInventoryService {
    private final CashInventoryRepository cashInventoryRepository;
    private final SecurityLogService securityLogService;
    private final MessageSource messageSource;

    public CashInventoryService(CashInventoryRepository cashInventoryRepository,
                                SecurityLogService securityLogService,
                                MessageSource messageSource) {
        this.cashInventoryRepository = cashInventoryRepository;
        this.securityLogService = securityLogService;
        this.messageSource = messageSource;
    }

    public List<CashInventory> findAll() {
        return cashInventoryRepository.findAllByOrderByDenominationDesc();
    }

    public BigDecimal totalCashAvailable() {
        return findAll().stream()
                .map(CashInventory::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public long lowStockCount() {
        return findAll().stream()
                .filter(item -> !"NORMAL".equals(item.getStockStatus()))
                .count();
    }

    @Transactional
    public void updateInventory(Long id, Integer quantityAvailable, Integer minimumStock, Integer reorderPoint,
                                User admin, HttpServletRequest request) {
        CashInventory item = cashInventoryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(msg("inventory.error.notFound")));
        if (quantityAvailable == null || minimumStock == null || reorderPoint == null) {
            throw new IllegalArgumentException(msg("inventory.error.required"));
        }
        if (quantityAvailable < 0 || minimumStock < 0 || reorderPoint < 0) {
            throw new IllegalArgumentException(msg("inventory.error.negative"));
        }
        if (minimumStock > reorderPoint) {
            throw new IllegalArgumentException(msg("inventory.error.minimumGreater"));
        }
        item.setQuantityAvailable(quantityAvailable);
        item.setMinimumStock(minimumStock);
        item.setReorderPoint(reorderPoint);
        cashInventoryRepository.save(item);
        securityLogService.log("CASH_INVENTORY", "Cash inventory update for Bs. " + item.getDenomination(), "SUCCESS", admin, request);
    }

    @Transactional
    public void dispenseForWithdrawal(BigDecimal amount, User user, HttpServletRequest request) {
        int requested = normalizeWithdrawalAmount(amount);
        List<CashInventory> inventory = new ArrayList<>(cashInventoryRepository.findAllByOrderByDenominationDesc());
        inventory.sort(Comparator.comparing(CashInventory::getDenomination).reversed());

        int remaining = requested;
        List<CashInventory> affected = new ArrayList<>();
        List<Integer> usedQuantities = new ArrayList<>();

        for (CashInventory item : inventory) {
            int denomination = item.getDenomination() == null ? 0 : item.getDenomination();
            int available = item.getQuantityAvailable() == null ? 0 : item.getQuantityAvailable();
            if (denomination <= 0 || available <= 0) continue;
            int needed = remaining / denomination;
            int used = Math.min(needed, available);
            if (used > 0) {
                affected.add(item);
                usedQuantities.add(used);
                remaining -= used * denomination;
            }
            if (remaining == 0) break;
        }

        if (remaining != 0) {
            throw new IllegalArgumentException(msg("inventory.error.insufficientCash"));
        }

        for (int i = 0; i < affected.size(); i++) {
            CashInventory item = affected.get(i);
            item.setQuantityAvailable(item.getQuantityAvailable() - usedQuantities.get(i));
            cashInventoryRepository.save(item);
        }
        securityLogService.log("CASH_DISPENSE", "Cash inventory discounted for withdrawal of Bs. " + requested, "SUCCESS", user, request);
    }

    private int normalizeWithdrawalAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(msg("withdraw.error.invalidAmount"));
        }
        int requested;
        try {
            requested = amount.setScale(0, RoundingMode.UNNECESSARY).intValueExact();
        } catch (ArithmeticException ex) {
            throw new IllegalArgumentException(msg("withdraw.error.integerAmount"));
        }
        if (requested % 10 != 0) {
            throw new IllegalArgumentException(msg("withdraw.error.multipleOfTen"));
        }
        return requested;
    }

    private String msg(String code, Object... args) {
        return messageSource.getMessage(code, args, code, LocaleContextHolder.getLocale());
    }
}
