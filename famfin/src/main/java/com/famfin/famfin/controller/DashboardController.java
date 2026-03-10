package com.famfin.famfin.controller;

import com.famfin.famfin.model.User;
import com.famfin.famfin.service.SavingsAccountService;
import com.famfin.famfin.service.TransactionService;
import com.famfin.famfin.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.math.BigDecimal;

@Controller
@RequiredArgsConstructor
public class DashboardController {

    private final UserService userService;
    private final SavingsAccountService savingsAccountService;
    private final TransactionService transactionService;

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal UserDetails userDetails, Model model) {

        // Obtener el usuario actual
        User user = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Long familyId = user.getFamily().getId();

        // Datos para el dashboard
        BigDecimal totalBalance = savingsAccountService.getTotalFamilyBalance(familyId);
        BigDecimal totalIncome = transactionService.getTotalIncome(familyId);
        BigDecimal totalExpense = transactionService.getTotalExpense(familyId);

        model.addAttribute("user", user);
        model.addAttribute("totalBalance", totalBalance);
        model.addAttribute("totalIncome", totalIncome);
        model.addAttribute("totalExpense", totalExpense);
        model.addAttribute("recentTransactions", transactionService.findRecentByFamilyId(familyId));
        model.addAttribute("accounts", savingsAccountService.findByFamilyId(familyId));

        return "dashboard/index";
    }
}