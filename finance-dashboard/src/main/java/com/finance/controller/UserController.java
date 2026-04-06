package com.finance.controller;

import com.finance.dto.UserRegistrationDTO;
import com.finance.model.Role;
import com.finance.model.User;
import com.finance.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/users")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping
    public String list(Model model) {
        List<User> users = userService.findAll();
        model.addAttribute("users", users);
        return "users/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("userDTO", new UserRegistrationDTO());
        model.addAttribute("roles", Role.values());
        return "users/form";
    }

    @PostMapping("/new")
    public String create(
        @Valid @ModelAttribute("userDTO") UserRegistrationDTO dto,
        BindingResult result,
        RedirectAttributes redirectAttrs,
        Model model
    ) {
        if (result.hasErrors()) {
            model.addAttribute("roles", Role.values());
            return "users/form";
        }
        try {
            userService.create(dto);
            redirectAttrs.addFlashAttribute("success", "User created: " + dto.getUsername());
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("roles", Role.values());
            return "users/form";
        }
        return "redirect:/users";
    }

    @PostMapping("/{id}/toggle-status")
    public String toggleStatus(@PathVariable Long id, RedirectAttributes redirectAttrs) {
        User user = userService.toggleStatus(id);
        redirectAttrs.addFlashAttribute("success",
            "User " + user.getUsername() + " is now " + (user.isActive() ? "active" : "inactive") + ".");
        return "redirect:/users";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttrs) {
        userService.delete(id);
        redirectAttrs.addFlashAttribute("success", "User deleted.");
        return "redirect:/users";
    }
}