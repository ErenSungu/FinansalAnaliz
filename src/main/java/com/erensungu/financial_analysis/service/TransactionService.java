package com.erensungu.financial_analysis.service;

import com.erensungu.financial_analysis.entity.Asset;
import com.erensungu.financial_analysis.entity.Portfolio;
import com.erensungu.financial_analysis.entity.Transaction;
import com.erensungu.financial_analysis.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;

    public TransactionService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    // İşlemlerin kaydı tutuluyor.
    public void recordTransaction(Portfolio portfolio, Asset asset, String type, BigDecimal quantity, BigDecimal price) {
        Transaction transaction = new Transaction();
        transaction.setPortfolio(portfolio);
        transaction.setAsset(asset);
        transaction.setType(type); // ALIM - SATIM
        transaction.setQuantity(quantity);
        transaction.setPrice(price);
        transaction.setTransactionDate(LocalDateTime.now());

        transactionRepository.save(transaction);
    }

    // İşlem geçmişini listeleme.
    public List<Transaction> getTransactionHistory(Long portfolioId) {
        return transactionRepository.findByPortfolioIdOrderByTransactionDateDesc(portfolioId);
    }
}