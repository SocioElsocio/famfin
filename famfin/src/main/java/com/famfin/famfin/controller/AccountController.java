package com.famfin.famfin.controller;

import com.famfin.famfin.model.SavingsAccount;
import com.famfin.famfin.model.User;
import com.famfin.famfin.service.SavingsAccountService;
import com.famfin.famfin.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
@RequestMapping("/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final SavingsAccountService savingsAccountService;
    private final UserService userService;

    @GetMapping
    public String listAccounts(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        model.addAttribute("accounts", savingsAccountService.findByFamilyId(user.getFamily().getId()));
        model.addAttribute("isAdmin", userService.isAdmin(user));

        return "accounts/list";
    }

    @GetMapping("/add")
    public String showAddAccountForm(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // Solo el ADMIN puede crear cuentas
        if (!userService.isAdmin(user)) {
            return "redirect:/accounts";
        }

        return "accounts/add";
    }

    @PostMapping("/add")
    public String addAccount(@AuthenticationPrincipal UserDetails userDetails,
                             @RequestParam String name,
                             @RequestParam BigDecimal initialBalance,
                             @RequestParam SavingsAccount.AccountType type,
                             RedirectAttributes redirectAttributes) {

        User admin = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // Verificar que es ADMIN
        if (!userService.isAdmin(admin)) {
            return "redirect:/accounts";
        }

        try {
            savingsAccountService.createAccount(name, initialBalance, type, admin.getFamily());
            redirectAttributes.addFlashAttribute("success", "¡Cuenta creada exitosamente!");
            return "redirect:/accounts";

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al crear la cuenta: " + e.getMessage());
            return "redirect:/accounts/add";
        }
    }

    @PostMapping("/delete/{id}")
    public String deleteAccount(@AuthenticationPrincipal UserDetails userDetails,
                                @PathVariable Long id,
                                RedirectAttributes redirectAttributes) {

        User admin = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // Verificar que es ADMIN
        if (!userService.isAdmin(admin)) {
            return "redirect:/accounts";
        }

        try {
            savingsAccountService.deleteAccount(id);
            redirectAttributes.addFlashAttribute("success", "¡Cuenta eliminada exitosamente!");

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al eliminar la cuenta: " + e.getMessage());
        }

        return "redirect:/accounts";
    }
}