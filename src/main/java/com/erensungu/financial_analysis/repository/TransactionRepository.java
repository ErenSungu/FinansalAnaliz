package com.erensungu.financial_analysis.repository;

import com.erensungu.financial_analysis.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    // Portföy ID'sine göre bul ve İşlem Tarihine göre YENİDEN ESKİYE (Desc) sırala.
    List<Transaction> findByPortfolioIdOrderByTransactionDateDesc(Long portfolioId);
}