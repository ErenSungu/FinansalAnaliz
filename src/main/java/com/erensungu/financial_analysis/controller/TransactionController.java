package com.erensungu.financial_analysis.controller;

import com.erensungu.financial_analysis.entity.Transaction;
import com.erensungu.financial_analysis.service.TransactionService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    // Bir portföyün tüm alım-satım geçmişini getir.
    // GET http://localhost:8080/api/transactions/portfolio/1
    @GetMapping("/portfolio/{portfolioId}")
    public List<Transaction> getTransactionHistory(@PathVariable Long portfolioId) {
        return transactionService.getTransactionHistory(portfolioId);
    }
}