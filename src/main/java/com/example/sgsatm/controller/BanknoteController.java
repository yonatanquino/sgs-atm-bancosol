package com.example.sgsatm.controller;

import com.example.sgsatm.dto.BanknoteCheckForm;
import com.example.sgsatm.service.BanknoteCheckService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class BanknoteController {
    private final BanknoteCheckService banknoteCheckService;

    public BanknoteController(BanknoteCheckService banknoteCheckService) {
        this.banknoteCheckService = banknoteCheckService;
    }

    @GetMapping("/banknotes/check")
    public String checkPage(Model model) {
        model.addAttribute("banknoteCheckForm", new BanknoteCheckForm());
        return "banknote-check";
    }

    @PostMapping("/banknotes/check")
    public String check(@Valid @ModelAttribute BanknoteCheckForm banknoteCheckForm,
                        BindingResult bindingResult,
                        HttpServletRequest request,
                        Model model) {
        if (!bindingResult.hasErrors()) {
            model.addAttribute("result", banknoteCheckService.check(banknoteCheckForm, request));
        }
        return "banknote-check";
    }
}
