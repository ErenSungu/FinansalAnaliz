package com.erensungu.financial_analysis.service;

import com.erensungu.financial_analysis.entity.Portfolio;
import com.erensungu.financial_analysis.entity.User;
import com.erensungu.financial_analysis.repository.PortfolioRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PortfolioService {

    private final PortfolioRepository portfolioRepository;

    // Portfolio servisi user servisini kullanıyor.
    private final UserService userService;

    public PortfolioService(PortfolioRepository portfolioRepository, UserService userService) {
        this.portfolioRepository = portfolioRepository;
        this.userService = userService;
    }


    // Yeni portföy oluşturma.
    public Portfolio createPortfolio(Long userId, Portfolio portfolio) {

        // Önce UserService'ten kullanıcıyı bulmasını istiyoruz.
        // Eğer kullanıcı yoksa, UserService zaten hata fırlatıp işlemi durduracak.
        User existingUser = userService.getUserById(userId);

        // Portföyün sahibini (User nesnesini) atıyoruz.
        portfolio.setUser(existingUser);

        // Veri tabanına kaydediyoruz.
        return portfolioRepository.save(portfolio);
    }

    // X kişisinin portföyünü getir.
    public List<Portfolio> getUserPortfolios(Long userId) {
        // Kullanıcının varlığını teyit ediyoruz.
        userService.getUserById(userId);

        return portfolioRepository.findByUserId(userId);
    }

    // Portföy adını güncelle.
    public Portfolio updatePortfolioName(Long id, String newName) {
        // Önce portföyü buluyoruz, yoksa hata fırlatıyoruz
        Portfolio existingPortfolio = portfolioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Güncellenecek portföy bulunamadı! ID: " + id));

        // Sadece ismi güncelliyoruz
        existingPortfolio.setName(newName);

        // Veritabanına kaydedip güncel halini dönüyoruz
        return portfolioRepository.save(existingPortfolio);
    }

    // Portföy silme.
    public void deletePortfolio(Long id) {
        // Önce portföyü buluyoruz, yoksa hata fırlatıyoruz
        Portfolio existingPortfolio = portfolioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Silinecek portföy bulunamadı! ID: " + id));

        portfolioRepository.delete(existingPortfolio);
    }

    // Kullanıcının ID'sine ve Portföyün ID'sine göre portföyü getiren metot
    public Portfolio getUserPortfolioById(Long userId, Long portfolioId) {

        // Kullanıcı var mı.
        userService.getUserById(userId);

        // Pörtföyü arama.
        Portfolio portfolio = portfolioRepository.findById(portfolioId)
                .orElseThrow(() -> new RuntimeException("Portföy bulunamadı! ID: " + portfolioId));

        // Bu portföy gerçekten bu kullanıcıya mı ait.
        if (!portfolio.getUser().getId().equals(userId)) {
            throw new RuntimeException("Erişim Reddedildi: Bu portföy size ait değil!");
        }

        return portfolio;
    }
}