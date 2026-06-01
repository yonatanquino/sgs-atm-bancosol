package com.example.sgsatm.controller;

import com.example.sgsatm.dto.*;
import com.example.sgsatm.entity.Account;
import com.example.sgsatm.entity.User;
import com.example.sgsatm.service.AccountService;
import com.example.sgsatm.service.AuthService;
import com.example.sgsatm.service.UserService;
import com.example.sgsatm.util.SessionUser;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Controller
public class AtmController {
    private final AccountService accountService;
    private final UserService userService;
    private final AuthService authService;
    private final MessageSource messageSource;

    public AtmController(AccountService accountService, UserService userService, AuthService authService, MessageSource messageSource) {
        this.accountService = accountService;
        this.userService = userService;
        this.authService = authService;
        this.messageSource = messageSource;
    }

    @ModelAttribute("sessionUser")
    public User sessionUser(HttpSession session) { return SessionUser.get(session); }

    private User requireUser(HttpSession session) {
        User user = SessionUser.get(session);
        if (user == null) throw new IllegalStateException(msg("auth.error.loginRequired"));
        return user;
    }

    private Account currentAccount(User user) { return accountService.getPrimaryAccount(user); }

    @GetMapping("/atm/dashboard")
    public String dashboard(HttpSession session, Model model) {
        User user = requireUser(session);
        Account account = currentAccount(user);
        model.addAttribute("account", account);
        model.addAttribute("remainingLimitTime", accountService.remainingLimitTime(account));
        model.addAttribute("transactions", accountService.getLastFiveTransactions(account));
        return "dashboard";
    }

    @GetMapping("/atm/deposit")
    public String depositPage(HttpSession session, Model model) {
        User user = requireUser(session);
        Account account = currentAccount(user);
        AmountForm form = new AmountForm();
        form.setTargetAccountNumber(account.getAccountNumber());
        model.addAttribute("account", account);
        model.addAttribute("amountForm", form);
        return "deposit";
    }

    @PostMapping("/atm/deposit")
    public String deposit(@Valid @ModelAttribute AmountForm amountForm, BindingResult result,
                          HttpSession session, HttpServletRequest request, Model model) {
        User user = requireUser(session);
        Account account = currentAccount(user);
        if (result.hasErrors()) { model.addAttribute("account", account); return "deposit"; }
        try {
            session.setAttribute(SessionUser.RECEIPT, accountService.deposit(amountForm.getTargetAccountNumber(), amountForm.getAmount(), user, request));
            return "redirect:/atm/receipt";
        } catch (Exception e) { model.addAttribute("error", e.getMessage()); model.addAttribute("account", account); return "deposit"; }
    }

    @GetMapping("/atm/withdraw")
    public String withdrawPage(HttpSession session, Model model) {
        User user = requireUser(session);
        model.addAttribute("account", currentAccount(user));
        model.addAttribute("amountForm", new AmountForm());
        return "withdraw";
    }

    @PostMapping("/atm/withdraw")
    public String withdraw(@Valid @ModelAttribute AmountForm amountForm, BindingResult result,
                           HttpSession session, HttpServletRequest request, Model model) {
        User user = requireUser(session);
        Account account = currentAccount(user);
        if (result.hasErrors()) { model.addAttribute("account", account); return "withdraw"; }
        try {
            session.setAttribute(SessionUser.RECEIPT, accountService.withdraw(account, amountForm.getAmount(), user, request));
            return "redirect:/atm/receipt";
        } catch (Exception e) { model.addAttribute("error", e.getMessage()); model.addAttribute("account", account); return "withdraw"; }
    }

    @GetMapping("/atm/transfer")
    public String transferPage(HttpSession session, Model model) {
        User user = requireUser(session);
        model.addAttribute("account", currentAccount(user));
        model.addAttribute("transferForm", new TransferForm());
        return "transfer";
    }

    @PostMapping("/atm/transfer")
    public String transfer(@Valid @ModelAttribute TransferForm transferForm, BindingResult result,
                           HttpSession session, HttpServletRequest request, Model model) {
        User user = requireUser(session);
        Account account = currentAccount(user);
        if (result.hasErrors()) { model.addAttribute("account", account); return "transfer"; }
        try {
            session.setAttribute(SessionUser.RECEIPT, accountService.transfer(account, transferForm.getTargetAccountNumber(), transferForm.getAmount(), user, request));
            return "redirect:/atm/receipt";
        } catch (Exception e) { model.addAttribute("error", e.getMessage()); model.addAttribute("account", account); return "transfer"; }
    }

    @GetMapping("/atm/history")
    public String history(HttpSession session, Model model) {
        User user = requireUser(session);
        Account account = currentAccount(user);
        model.addAttribute("account", account);
        model.addAttribute("transactions", accountService.getLastTransactions(account));
        return "history";
    }

    @GetMapping("/atm/change-pin")
    public String changePinPage(HttpSession session, Model model) {
        requireUser(session);
        model.addAttribute("changePinForm", new ChangePinForm());
        return "change-pin";
    }

    @PostMapping("/atm/change-pin")
    public String changePin(@Valid @ModelAttribute ChangePinForm form, BindingResult result, HttpSession session, Model model) {
        User user = requireUser(session);
        if (result.hasErrors()) return "change-pin";
        try {
            userService.changePin(user, form.getCurrentPin(), form.getNewPin(), form.getConfirmPin());
            Long sessionLogId = (Long) session.getAttribute(SessionUser.SESSION_LOG_ID);
            authService.closeSession(sessionLogId);
            session.invalidate();
            return "redirect:/auth/login?pinChanged";
        } catch (Exception e) { model.addAttribute("error", e.getMessage()); return "change-pin"; }
    }

    @GetMapping("/atm/limits")
    public String limits(HttpSession session, Model model) {
        User user = requireUser(session);
        Account account = currentAccount(user);
        model.addAttribute("account", account);
        model.addAttribute("limitForm", new LimitForm());
        model.addAttribute("remainingLimitTime", accountService.remainingLimitTime(account));
        return "limits";
    }

    @PostMapping("/atm/limits")
    public String updateLimits(@Valid @ModelAttribute LimitForm limitForm, BindingResult result, HttpSession session, Model model) {
        User user = requireUser(session);
        Account account = currentAccount(user);
        if (result.hasErrors()) {
            model.addAttribute("account", account);
            model.addAttribute("remainingLimitTime", accountService.remainingLimitTime(account));
            return "limits";
        }
        try {
            accountService.updateTransactionLimit(account, limitForm.getTransactionLimit(), limitForm.getDurationHours());
            return "redirect:/atm/limits?success";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("account", account);
            model.addAttribute("remainingLimitTime", accountService.remainingLimitTime(account));
            return "limits";
        }
    }

    @GetMapping("/atm/services")
    public String services(HttpSession session, Model model) {
        requireUser(session);
        return "services";
    }

    @GetMapping("/atm/services/{type}")
    public String serviceForm(@PathVariable String type, HttpSession session, Model model) {
        requireUser(session);
        model.addAttribute("serviceType", serviceLabel(type));
        model.addAttribute("serviceKey", type);
        model.addAttribute("company", companyFor(type));
        model.addAttribute("companies", companiesFor(type));
        model.addAttribute("servicePaymentForm", new ServicePaymentForm());
        return "service-form";
    }

    @PostMapping("/atm/services/{type}/invoice")
    public String serviceInvoice(@PathVariable String type, @Valid @ModelAttribute ServicePaymentForm form,
                                 BindingResult result, HttpSession session, Model model) {
        User user = requireUser(session);
        Account account = currentAccount(user);
        if (result.hasErrors()) {
            model.addAttribute("serviceType", serviceLabel(type));
            model.addAttribute("serviceKey", type);
            model.addAttribute("company", companyFor(type));
            model.addAttribute("companies", companiesFor(type));
            return "service-form";
        }
        String selectedCompany = cleanOrDefault(form.getCompany(), companyFor(type));
        String city = cleanOrDefault(form.getCity(), "Bolivia");
        String paymentMode = "DIRECTO";
        model.addAttribute("account", account);
        model.addAttribute("accounts", accountService.findUserAccounts(user));
        model.addAttribute("serviceKey", type);
        model.addAttribute("serviceType", serviceLabel(type));
        model.addAttribute("company", selectedCompany);
        model.addAttribute("city", city);
        model.addAttribute("paymentMode", paymentMode);
        model.addAttribute("customerCode", form.getCustomerCode());
        model.addAttribute("holderName", user.getFullName());
        model.addAttribute("monthsDue", monthsFor(type));
        model.addAttribute("amount", amountFor(type));
        model.addAttribute("saveAsFrequent", form.isSaveAsFrequent());
        model.addAttribute("frequentAlias", cleanOrDefault(form.getFrequentAlias(), serviceLabel(type) + " - " + selectedCompany));
        return "service-invoice";
    }

    @PostMapping("/atm/services/{type}/pay")
    public String payService(@PathVariable String type,
                             @RequestParam String customerCode,
                             @RequestParam(required = false) String company,
                             @RequestParam(required = false) String city,
                             @RequestParam(required = false) String paymentMode,
                             @RequestParam(required = false, defaultValue = "false") boolean saveAsFrequent,
                             @RequestParam(required = false) String frequentAlias,
                             @RequestParam(required = false) Long debitAccountId,
                             HttpSession session, HttpServletRequest request, Model model) {
        User user = requireUser(session);
        Account account = accountService.findUserAccounts(user).stream()
                .filter(acc -> debitAccountId != null && debitAccountId.equals(acc.getId()))
                .findFirst()
                .orElseGet(() -> currentAccount(user));
        String selectedCompany = cleanOrDefault(company, companyFor(type));
        String selectedMode = "DIRECTO";
        String alias = saveAsFrequent ? cleanOrDefault(frequentAlias, serviceLabel(type) + " - " + selectedCompany) : null;
        try {
            session.setAttribute(SessionUser.RECEIPT, accountService.payService(account, serviceLabel(type), selectedCompany,
                    customerCode, user.getFullName(), monthsFor(type), amountFor(type), "DIRECTO", alias, user, request));
            return "redirect:/atm/receipt";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("account", account);
            model.addAttribute("accounts", accountService.findUserAccounts(user));
            model.addAttribute("serviceKey", type);
            model.addAttribute("serviceType", serviceLabel(type));
            model.addAttribute("company", selectedCompany);
            model.addAttribute("city", cleanOrDefault(city, "Bolivia"));
            model.addAttribute("paymentMode", "DIRECTO");
            model.addAttribute("customerCode", customerCode);
            model.addAttribute("holderName", user.getFullName());
            model.addAttribute("monthsDue", monthsFor(type));
            model.addAttribute("amount", amountFor(type));
            model.addAttribute("saveAsFrequent", saveAsFrequent);
            model.addAttribute("frequentAlias", alias);
            return "service-invoice";
        }
    }

    @GetMapping("/atm/receipt")
    public String receipt(HttpSession session, Model model) {
        requireUser(session);
        model.addAttribute("receipt", session.getAttribute(SessionUser.RECEIPT));
        return "receipt";
    }

    private String cleanOrDefault(String value, String fallback) {
        return value == null || value.trim().isEmpty() ? fallback : value.trim();
    }

    private String[] companiesFor(String type) {
        return switch (type) {
            case "luz" -> new String[]{"CRE - Santa Cruz", "DELAPAZ - La Paz", "ENDE - National"};
            case "agua" -> new String[]{"SAGUAPAC - Santa Cruz", "EPSAS - La Paz / El Alto"};
            case "telecom" -> new String[]{"Entel", "Tigo", "Viva"};
            case "gas" -> new String[]{msg("services.gas.company")};
            default -> new String[]{msg("service.registered")};
        };
    }

    private String serviceLabel(String type) {
        return switch (type) {
            case "luz" -> msg("services.electricity");
            case "agua" -> msg("services.water");
            case "telecom" -> msg("services.telecom");
            case "gas" -> msg("services.gas");
            default -> msg("services.basic");
        };
    }
    private String companyFor(String type) {
        Map<String, String> companies = new HashMap<>();
        companies.put("luz", "ENDE / DELAPAZ"); companies.put("agua", "EPSAS"); companies.put("telecom", "Entel / Tigo / Viva"); companies.put("gas", "YPFB");
        return companies.getOrDefault(type, msg("service.company.default"));
    }
    private String monthsFor(String type) {
        return switch (type) {
            case "agua" -> msg("months.marchApril");
            default -> msg("months.april");
        };
    }
    private BigDecimal amountFor(String type) {
        return switch (type) { case "luz" -> new BigDecimal("120.00"); case "agua" -> new BigDecimal("85.00"); case "telecom" -> new BigDecimal("150.00"); case "gas" -> new BigDecimal("35.00"); default -> new BigDecimal("50.00"); };
    }

    private String msg(String code, Object... args) {
        return messageSource.getMessage(code, args, code, LocaleContextHolder.getLocale());
    }
}
