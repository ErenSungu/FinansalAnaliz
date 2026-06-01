package com.erensungu.financial_analysis.controller;

import com.erensungu.financial_analysis.entity.Asset;
import com.erensungu.financial_analysis.service.AssetService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/assets")
public class AssetController {
    private final AssetService assetService;

    public AssetController(AssetService assetService) {
        this.assetService = assetService;
    }

    @GetMapping
    public List<Asset> getAllAssets() {
        return assetService.getAllAssets();
    }

    @PostMapping
    public Asset createAsset(@RequestBody Asset asset) {
        return assetService.createAsset(asset);
    }

    @GetMapping("/{symbol}")
    public Asset getAssetBySymbol(@PathVariable String symbol) {
        return assetService.getAssetBySymbol(symbol);
    }
}