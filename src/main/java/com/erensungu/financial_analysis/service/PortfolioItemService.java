package com.erensungu.financial_analysis.service;

import com.erensungu.financial_analysis.entity.Asset;
import com.erensungu.financial_analysis.entity.Portfolio;
import com.erensungu.financial_analysis.entity.PortfolioItem;
import com.erensungu.financial_analysis.repository.PortfolioItemRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;

@Service
public class PortfolioItemService {

    private final PortfolioItemRepository portfolioItemRepository;
    private final PortfolioService portfolioService;
    private final AssetService assetService;
    private final TransactionService transactionService;

    public PortfolioItemService(PortfolioItemRepository portfolioItemRepository,
                                PortfolioService portfolioService,
                                AssetService assetService,
                                TransactionService transactionService) {
        this.portfolioItemRepository = portfolioItemRepository;
        this.portfolioService = portfolioService;
        this.assetService = assetService;
        this.transactionService = transactionService;
    }

    // Portföydeki tüm varlıkları listele.
    public List<PortfolioItem> getItemsByPortfolio(Long portfolioId) {
        return portfolioItemRepository.findByPortfolioId(portfolioId);
    }

    // Portföye Hisse/Coin Ekle veya Üzerine İlave Et (Ortalama Maliyet Mantığı)
    public PortfolioItem addAssetToPortfolio(Long userId, Long portfolioId, String symbol, BigDecimal quantity, BigDecimal price) {

        // Cüzdan gerçekten bu kullanıcıya mı ait?
        Portfolio portfolio = portfolioService.getUserPortfolioById(userId, portfolioId);

        // Sistemde böyle bir hisse/coin var mı?
        Asset asset = assetService.getAssetBySymbol(symbol);

        // Cüzdanda bu varlıktan zaten var mı?
        Optional<PortfolioItem> existingItemOpt = portfolioItemRepository.findByPortfolioIdAndAssetId(portfolio.getId(), asset.getId());

        if (existingItemOpt.isPresent()) {
            // VARSA: Üzerine ekle ve "Ortalama Maliyeti" güncelle
            PortfolioItem item = existingItemOpt.get();

            // Eski Toplam Maliyet = (Eski Adet * Eski Ortalama Fiyat)
            BigDecimal oldTotalCost = item.getAverageCost().multiply(item.getTotalQuantity());
            // Yeni Alınan Maliyet = (Yeni Adet * Yeni Fiyat)
            BigDecimal newPurchaseCost = price.multiply(quantity);
            // Yeni Toplam Adet = (Eski Adet + Yeni Adet)
            BigDecimal newTotalQuantity = item.getTotalQuantity().add(quantity);

            // Yeni Ortalama Maliyet = (Eski Toplam Maliyet + Yeni Alınan Maliyet) / Yeni Toplam Adet
            BigDecimal newAverageCost = oldTotalCost.add(newPurchaseCost)
                    .divide(newTotalQuantity, 2, RoundingMode.HALF_UP);

            item.setTotalQuantity(newTotalQuantity);
            item.setAverageCost(newAverageCost);

            transactionService.recordTransaction(portfolio, asset, "ALIM", quantity, price);

            return portfolioItemRepository.save(item);
        } else {
            // YOKSA: Cüzdana ilk kez ekleniyor, sıfırdan kayıt oluştur
            PortfolioItem newItem = new PortfolioItem();
            newItem.setPortfolio(portfolio);
            newItem.setAsset(asset);
            newItem.setTotalQuantity(quantity);
            newItem.setAverageCost(price);

            transactionService.recordTransaction(portfolio, asset, "ALIM", quantity, price);

            return portfolioItemRepository.save(newItem);
        }
    }

    // Portföyden Varlık Satma İşlemi
    public PortfolioItem sellAssetFromPortfolio(Long userId, Long portfolioId, String symbol, BigDecimal quantity, BigDecimal price) {

        // Cüzdan bu kullanıcıya mı ait.
        Portfolio portfolio = portfolioService.getUserPortfolioById(userId, portfolioId);

        // Sistemde böyle bir varlık var mı.
        Asset asset = assetService.getAssetBySymbol(symbol);

        // Kullanıcının elinde bu varlıktan var mı.
        PortfolioItem item = portfolioItemRepository.findByPortfolioIdAndAssetId(portfolio.getId(), asset.getId())
                .orElseThrow(() -> new RuntimeException("Hata: Portföyünüzde " + symbol + " bulunmamaktadır!"));

        // Satmak istediği miktar elindekinden fazla olamaz.
        // compareTo metodu: Eğer elindeki miktar (TotalQuantity), satılmak istenenden (quantity) küçükse -1 döner.
        if (item.getTotalQuantity().compareTo(quantity) < 0) {
            throw new RuntimeException("Yetersiz bakiye! Elinizdeki miktar: " + item.getTotalQuantity() + ", Satmak istediğiniz: " + quantity);
        }

        // Kalan adeti bul.
        BigDecimal remainingQuantity = item.getTotalQuantity().subtract(quantity);
        item.setTotalQuantity(remainingQuantity);

        // Bu işlemi "SATIM" olarak deftere kaydet.
        transactionService.recordTransaction(portfolio, asset, "SATIM", quantity, price);

        // Eğer elindeki her şeyi sattıysa (Kalan = 0)
        if (remainingQuantity.compareTo(BigDecimal.ZERO) == 0) {
            portfolioItemRepository.delete(item); // Cüzdandan o hisseyi tamamen temizle
            return null; // Veya frontend'in anlayacağı boş bir nesne dönülebilir
        }

        // Eğer hala elinde hisse kaldıysa, güncel halini kaydet
        return portfolioItemRepository.save(item);
    }
}