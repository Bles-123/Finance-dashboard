package com.finance.controller;

import com.finance.dto.TransactionFilterDTO;
import com.finance.model.Transaction;
import com.finance.model.TransactionType;
import com.finance.model.User;
import com.finance.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    @GetMapping
    public String list(@ModelAttribute TransactionFilterDTO filter, Model model) {
        Page<Transaction> page = transactionService.findFiltered(filter);
        model.addAttribute("page", page);
        model.addAttribute("filter", filter);
        model.addAttribute("types", TransactionType.values());
        return "transactions/list";
    }

    @GetMapping("/new")
    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST')")
    public String newForm(Model model) {
        model.addAttribute("transaction", new Transaction());
        model.addAttribute("types", TransactionType.values());
        model.addAttribute("mode", "create");
        return "transactions/form";
    }

    @PostMapping("/new")
    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST')")
    public String create(
        @Valid @ModelAttribute("transaction") Transaction transaction,
        BindingResult result,
        @AuthenticationPrincipal User currentUser,
        RedirectAttributes redirectAttrs,
        Model model
    ) {
        if (result.hasErrors()) {
            model.addAttribute("types", TransactionType.values());
            model.addAttribute("mode", "create");
            return "transactions/form";
        }
        transactionService.create(transaction, currentUser);
        redirectAttrs.addFlashAttribute("success", "Transaction created successfully.");
        return "redirect:/transactions";
    }

    @GetMapping("/{id}/edit")
    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST')")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("transaction", transactionService.findById(id));
        model.addAttribute("types", TransactionType.values());
        model.addAttribute("mode", "edit");
        return "transactions/form";
    }

    @PostMapping("/{id}/edit")
    @PreAuthorize("hasAnyRole('ADMIN', 'ANALYST')")
    public String update(
        @PathVariable Long id,
        @Valid @ModelAttribute("transaction") Transaction transaction,
        BindingResult result,
        RedirectAttributes redirectAttrs,
        Model model
    ) {
        if (result.hasErrors()) {
            model.addAttribute("types", TransactionType.values());
            model.addAttribute("mode", "edit");
            return "transactions/form";
        }
        transactionService.update(id, transaction);
        redirectAttrs.addFlashAttribute("success", "Transaction updated successfully.");
        return "redirect:/transactions";
    }

    @PostMapping("/{id}/delete")
    @PreAuthorize("hasRole('ADMIN')")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttrs) {
        transactionService.softDelete(id);
        redirectAttrs.addFlashAttribute("success", "Transaction deleted.");
        return "redirect:/transactions";
    }
}