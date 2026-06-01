package com.erensungu.financial_analysis.controller;

import com.erensungu.financial_analysis.entity.Portfolio;
import com.erensungu.financial_analysis.service.PortfolioService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/portfolios")
public class PortfolioController {

    private final PortfolioService portfolioService;

    public PortfolioController(PortfolioService portfolioService) {
        this.portfolioService = portfolioService;
    }

    // Belirli bir kullanıcı için portföy oluşturma
    // POST http://localhost:8080/api/portfolios/user/1
    @PostMapping("/user/{userId}")
    public Portfolio createPortfolio(@PathVariable Long userId, @RequestBody Portfolio portfolio) {
        return portfolioService.createPortfolio(userId, portfolio);
    }

    // Bir kullanıcının tüm portföylerini getirme
    // GET http://localhost:8080/api/portfolios/user/1
    @GetMapping("/user/{userId}")
    public List<Portfolio> getUserPortfolios(@PathVariable Long userId) {
        return portfolioService.getUserPortfolios(userId);
    }

    // Portföy adını güncelleme
    // PUT http://localhost:8080/api/portfolios/1?newName=YeniPortfoyAdi
    @PutMapping("/{id}")
    public Portfolio updatePortfolioName(@PathVariable Long id, @RequestParam String newName) {
        return portfolioService.updatePortfolioName(id, newName);
    }

    // Portföy silme
    // DELETE http://localhost:8080/api/portfolios/1
    @DeleteMapping("/{id}")
    public String deletePortfolio(@PathVariable Long id) {
        portfolioService.deletePortfolio(id);
        return id + " ID'li portföy başarıyla silindi.";
    }
}