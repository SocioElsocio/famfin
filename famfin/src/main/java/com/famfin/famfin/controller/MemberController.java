package com.famfin.famfin.controller;

import com.famfin.famfin.dto.MemberRegisterDTO;
import com.famfin.famfin.model.User;
import com.famfin.famfin.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/members")
@RequiredArgsConstructor
public class MemberController {

    private final UserService userService;

    @GetMapping
    public String listMembers(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        model.addAttribute("members", userService.findByFamilyId(user.getFamily().getId()));
        model.addAttribute("isAdmin", userService.isAdmin(user));

        return "members/list";
    }

    @GetMapping("/add")
    public String showAddMemberForm(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // Solo el ADMIN puede añadir miembros
        if (!userService.isAdmin(user)) {
            return "redirect:/members";
        }

        model.addAttribute("memberRegisterDTO", new MemberRegisterDTO());
        return "members/add";
    }

    @PostMapping("/add")
    public String addMember(@AuthenticationPrincipal UserDetails userDetails,
                            @Valid @ModelAttribute MemberRegisterDTO memberRegisterDTO,
                            BindingResult result,
                            RedirectAttributes redirectAttributes) {

        User admin = userService.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // Verificar que es ADMIN
        if (!userService.isAdmin(admin)) {
            return "redirect:/members";
        }

        if (result.hasErrors()) {
            return "members/add";
        }

        try {
            userService.registerMember(
                    memberRegisterDTO.getUsername(),
                    memberRegisterDTO.getPassword(),
                    memberRegisterDTO.getRealName(),
                    admin.getFamily()
            );

            redirectAttributes.addFlashAttribute("success",
                    "¡Miembro añadido exitosamente!");
            return "redirect:/members";

        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/members/add";
        }
    }
}