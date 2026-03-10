package com.famfin.famfin.controller;

import com.famfin.famfin.model.SavingsAccount;
import com.famfin.famfin.model.Transaction;
import com.famfin.famfin.model.User;
import com.famfin.famfin.service.SavingsAccountService;
import com.famfin.famfin.service.TransactionService;
import com.famfin.famfin.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;

@Controller
@RequestMapping("/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;
    private final UserService userService;
    private final SavingsAccountService savingsAccountService;

    @GetMapping
    public String listTransactions(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        model.addAttribute("transactions", transactionService.findByFamilyId(user.getFamily().getId()));
        model.addAttribute("isAdmin", userService.isAdmin(user));

        return "transactions/list";
    }

    @GetMapping("/add")
    public String showAddTransactionForm(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        model.addAttribute("accounts", savingsAccountService.findByFamilyId(user.getFamily().getId()));
        return "transactions/add";
    }

    @PostMapping("/add")
    public String addTransaction(@AuthenticationPrincipal UserDetails userDetails,
                                 @RequestParam String title,
                                 @RequestParam BigDecimal amount,
                                 @RequestParam Transaction.TransactionType type,
                                 @RequestParam String category,
                                 @RequestParam LocalDate date,
                                 @RequestParam Long accountId,
                                 RedirectAttributes redirectAttributes) {

        User user = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        SavingsAccount account = savingsAccountService.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Cuenta no encontrada"));

        try {
            transactionService.createTransaction(title, amount, type, category, date, user, account);
            redirectAttributes.addFlashAttribute("success", "¡Transacción registrada exitosamente!");
            return "redirect:/transactions";

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al registrar transacción: " + e.getMessage());
            return "redirect:/transactions/add";
        }
    }

    @PostMapping("/delete/{id}")
    public String deleteTransaction(@AuthenticationPrincipal UserDetails userDetails,
                                    @PathVariable Long id,
                                    RedirectAttributes redirectAttributes) {

        User user = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // Solo el ADMIN puede eliminar transacciones
        if (!userService.isAdmin(user)) {
            redirectAttributes.addFlashAttribute("error", "Solo el administrador puede eliminar transacciones");
            return "redirect:/transactions";
        }

        try {
            transactionService.deleteTransaction(id);
            redirectAttributes.addFlashAttribute("success", "¡Transacción eliminada exitosamente!");

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al eliminar transacción: " + e.getMessage());
        }

        return "redirect:/transactions";
    }
}