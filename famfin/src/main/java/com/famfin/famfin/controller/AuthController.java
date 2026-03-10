package com.famfin.famfin.controller;

import com.famfin.famfin.dto.RegisterDTO;
import com.famfin.famfin.model.Family;
import com.famfin.famfin.model.User;
import com.famfin.famfin.service.FamilyService;
import com.famfin.famfin.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final FamilyService familyService;

    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("registerDTO", new RegisterDTO());
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute RegisterDTO registerDTO,
                           BindingResult result,
                           RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            return "auth/register";
        }

        try {
            // Crear la familia
            Family family = familyService.createFamily(registerDTO.getFamilyName());

            // Crear el usuario ADMIN
            userService.registerAdmin(
                    registerDTO.getUsername(),
                    registerDTO.getPassword(),
                    registerDTO.getRealName(),
                    family
            );

            redirectAttributes.addFlashAttribute("success",
                    "¡Registro exitoso! Ahora puedes iniciar sesión.");
            return "redirect:/login";

        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/register";
        }
    }
}