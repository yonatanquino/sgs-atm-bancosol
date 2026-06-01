package com.example.sgsatm.controller;

import com.example.sgsatm.dto.LoginForm;
import com.example.sgsatm.dto.RegisterForm;
import com.example.sgsatm.entity.User;
import com.example.sgsatm.service.AuthService;
import com.example.sgsatm.service.RegistrationService;
import com.example.sgsatm.util.SessionUser;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AuthController {
    private final AuthService authService;
    private final RegistrationService registrationService;

    @Value("${atm.session.timeout.minutes:2}")
    private int sessionTimeoutMinutes;

    public AuthController(AuthService authService, RegistrationService registrationService) {
        this.authService = authService;
        this.registrationService = registrationService;
    }

    @GetMapping("/auth/login")
    public String loginPage(Model model) {
        model.addAttribute("loginForm", new LoginForm());
        return "login";
    }

    @PostMapping("/auth/login")
    public String login(@Valid @ModelAttribute LoginForm loginForm,
                        BindingResult bindingResult,
                        HttpServletRequest request,
                        HttpSession session,
                        Model model) {
        if (bindingResult.hasErrors()) return "login";
        try {
            User user = authService.authenticate(loginForm.getIdentifier(), loginForm.getPin(), request);
            session.setAttribute(SessionUser.USER, user);
            session.setAttribute(SessionUser.SESSION_LOG_ID, authService.registerSession(user));
            session.setMaxInactiveInterval(sessionTimeoutMinutes * 60);
            return user.isAdmin() ? "redirect:/admin/dashboard" : "redirect:/atm/dashboard";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "login";
        }
    }

    @GetMapping("/auth/register")
    public String registerPage(Model model) {
        model.addAttribute("registerForm", new RegisterForm());
        return "register";
    }

    @PostMapping("/auth/register")
    public String register(@Valid @ModelAttribute RegisterForm registerForm,
                           BindingResult bindingResult,
                           HttpServletRequest request,
                           Model model) {
        if (bindingResult.hasErrors()) return "register";
        try {
            registrationService.register(registerForm, request);
            return "redirect:/auth/login?registered";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "register";
        }
    }

    @GetMapping("/auth/logout")
    public String logout(HttpSession session) {
        Long sessionLogId = (Long) session.getAttribute(SessionUser.SESSION_LOG_ID);
        authService.closeSession(sessionLogId);
        session.invalidate();
        return "redirect:/auth/login?logout";
    }
}
