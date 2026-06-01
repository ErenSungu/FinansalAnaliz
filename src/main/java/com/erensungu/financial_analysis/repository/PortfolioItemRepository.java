package com.erensungu.financial_analysis.repository;

import com.erensungu.financial_analysis.entity.PortfolioItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PortfolioItemRepository extends JpaRepository<PortfolioItem, Long> {

    // Bir portföydeki tüm varlıkları (listeyi) getir.
    List<PortfolioItem> findByPortfolioId(Long portfolioId);

    // Portföyde belirli bir hisse/coin var mı diye kontrol et
    Optional<PortfolioItem> findByPortfolioIdAndAssetId(Long portfolioId, Long assetId);
}