package com.itpc.system.controllers;

import com.itpc.system.models.WalletAccount;
import com.itpc.system.services.WalletService;
import java.util.List;

public class WalletController {
    private final WalletService walletService;

    public WalletController() {
        this.walletService = new WalletService();
    }

    public List<WalletAccount> getFilteredAccounts(String brand, String bin,
            String walletType, String creditType, String status) throws Exception {
        return walletService.getFilteredAccounts(brand, bin, walletType, creditType, status);
    }

    // Otros métodos para operaciones de cartera...
}