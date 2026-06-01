package com.erensungu.financial_analysis.repository;

import com.erensungu.financial_analysis.entity.Portfolio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PortfolioRepository extends JpaRepository<Portfolio, Long> {

    // "SELECT * FROM portfoyler WHERE kullanici_id = ?" sorgusunu kendi yazar!
    List<Portfolio> findByUserId(Long userId);
}