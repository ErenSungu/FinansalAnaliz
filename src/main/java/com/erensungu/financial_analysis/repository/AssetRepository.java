package com.erensungu.financial_analysis.repository;

import com.erensungu.financial_analysis.entity.Asset;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface AssetRepository extends JpaRepository<Asset, Long> {
    // Sembole göre varlık bulma (Örn: THYAO)
    Optional<Asset> findBySymbol(String symbol);
}