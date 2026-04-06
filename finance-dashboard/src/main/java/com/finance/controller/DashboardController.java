package com.finance.controller;

import com.finance.dto.DashboardSummaryDTO;
import com.finance.model.Transaction;
import com.finance.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping
    public String dashboard(Model model) {
        DashboardSummaryDTO summary = dashboardService.getSummary();
        List<Transaction> recent   = dashboardService.getRecentTransactions(5);

        model.addAttribute("summary", summary);
        model.addAttribute("recent", recent);
        return "dashboard/index";
    }
}