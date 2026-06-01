package com.example.sgsatm.controller;

import com.example.sgsatm.dto.CashInventoryForm;
import com.example.sgsatm.entity.Transaction;
import com.example.sgsatm.entity.TransactionStatus;
import com.example.sgsatm.entity.User;
import com.example.sgsatm.repository.AccountRepository;
import com.example.sgsatm.repository.SecurityLogRepository;
import com.example.sgsatm.repository.TransactionRepository;
import com.example.sgsatm.repository.UserRepository;
import com.example.sgsatm.service.AuthService;
import com.example.sgsatm.service.CashInventoryService;
import com.example.sgsatm.util.SessionUser;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import jakarta.validation.Valid;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.Locale;

@Controller
public class AdminController {
    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final SecurityLogRepository securityLogRepository;
    private final AuthService authService;
    private final CashInventoryService cashInventoryService;
    private final MessageSource messageSource;

    public AdminController(UserRepository userRepository, AccountRepository accountRepository,
                           TransactionRepository transactionRepository, SecurityLogRepository securityLogRepository,
                           AuthService authService, CashInventoryService cashInventoryService,
                           MessageSource messageSource) {
        this.userRepository = userRepository;
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.securityLogRepository = securityLogRepository;
        this.authService = authService;
        this.cashInventoryService = cashInventoryService;
        this.messageSource = messageSource;
    }

    private User requireAdmin(HttpSession session) {
        User user = SessionUser.get(session);
        if (user == null || !user.isAdmin()) throw new IllegalStateException(msg("admin.error.loginRequired"));
        return user;
    }

    @GetMapping("/admin/dashboard")
    public String dashboard(@RequestParam(required = false) String userFilter,
                            @RequestParam(required = false) String logFilter,
                            HttpSession session, Model model) {
        requireAdmin(session);
        var users = userRepository.findAll().stream()
                .filter(u -> matchesUser(u, userFilter))
                .sorted(Comparator.comparing(User::getId).reversed())
                .toList();
        var accounts = accountRepository.findAll();
        var transactions = transactionRepository.findAll().stream()
                .sorted(Comparator.comparing(Transaction::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder())).reversed())
                .toList();
        var logs = securityLogRepository.findAll().stream()
                .filter(l -> logFilter == null || logFilter.isBlank() || safe(l.getEventType()).toLowerCase(Locale.ROOT).contains(logFilter.toLowerCase(Locale.ROOT)))
                .sorted(Comparator.comparing(com.example.sgsatm.entity.SecurityLog::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder())).reversed())
                .toList();
        BigDecimal totalMoved = transactions.stream()
                .filter(t -> t.getStatus() == TransactionStatus.SUCCESS)
                .map(Transaction::getAmount)
                .filter(amount -> amount != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        model.addAttribute("users", users);
        model.addAttribute("accounts", accounts);
        model.addAttribute("transactions", transactions);
        model.addAttribute("logs", logs);
        model.addAttribute("totalMoved", totalMoved);
        model.addAttribute("totalCashAvailable", cashInventoryService.totalCashAvailable());
        model.addAttribute("lowStockCount", cashInventoryService.lowStockCount());
        model.addAttribute("userFilter", userFilter);
        model.addAttribute("logFilter", logFilter);
        return "admin-dashboard";
    }


    @GetMapping("/admin/cash-inventory")
    public String cashInventory(HttpSession session, Model model) {
        requireAdmin(session);
        model.addAttribute("inventory", cashInventoryService.findAll());
        model.addAttribute("totalCashAvailable", cashInventoryService.totalCashAvailable());
        model.addAttribute("lowStockCount", cashInventoryService.lowStockCount());
        model.addAttribute("cashInventoryForm", new CashInventoryForm());
        return "cash-inventory";
    }

    @PostMapping("/admin/cash-inventory/{id}/update")
    public String updateCashInventory(@PathVariable Long id, @Valid @ModelAttribute CashInventoryForm form,
                                      BindingResult result, HttpSession session, HttpServletRequest request, Model model) {
        User admin = requireAdmin(session);
        if (result.hasErrors()) {
            model.addAttribute("inventory", cashInventoryService.findAll());
            model.addAttribute("totalCashAvailable", cashInventoryService.totalCashAvailable());
            model.addAttribute("lowStockCount", cashInventoryService.lowStockCount());
            model.addAttribute("error", msg("inventory.error.reviewValues"));
            return "cash-inventory";
        }
        try {
            cashInventoryService.updateInventory(id, form.getQuantityAvailable(), form.getMinimumStock(), form.getReorderPoint(), admin, request);
            return "redirect:/admin/cash-inventory?updated";
        } catch (Exception e) {
            model.addAttribute("inventory", cashInventoryService.findAll());
            model.addAttribute("totalCashAvailable", cashInventoryService.totalCashAvailable());
            model.addAttribute("lowStockCount", cashInventoryService.lowStockCount());
            model.addAttribute("error", e.getMessage());
            return "cash-inventory";
        }
    }

    @GetMapping("/admin/users/{id}")
    public String userDetail(@PathVariable Long id, HttpSession session, Model model) {
        requireAdmin(session);
        User selected = userRepository.findById(id).orElseThrow(() -> new IllegalArgumentException(msg("admin.error.userNotFound")));
        model.addAttribute("selectedUser", selected);
        model.addAttribute("accounts", accountRepository.findByUser(selected));
        return "admin-user-detail";
    }

    @PostMapping("/admin/users/{id}/unlock")
    public String unlockUser(@PathVariable Long id, HttpSession session, HttpServletRequest request) {
        User admin = requireAdmin(session);
        authService.unlockUser(id, admin, request);
        return "redirect:/admin/dashboard?unlocked";
    }

    private boolean matchesUser(User user, String filter) {
        if (filter == null || filter.isBlank()) return true;
        String q = filter.toLowerCase(Locale.ROOT);
        return safe(user.getFullName()).toLowerCase(Locale.ROOT).contains(q)
                || safe(user.getCi()).toLowerCase(Locale.ROOT).contains(q)
                || safe(user.getEmail()).toLowerCase(Locale.ROOT).contains(q)
                || safe(user.getPhoneNumber()).toLowerCase(Locale.ROOT).contains(q);
    }

    private String safe(String value) { return value == null ? "" : value; }

    private String msg(String code, Object... args) {
        return messageSource.getMessage(code, args, code, LocaleContextHolder.getLocale());
    }
}
