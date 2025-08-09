package com.itpc.system.services;

import com.itpc.system.models.WalletAccount;
import com.itpc.system.utils.ApiClient;
import java.util.List;

public class WalletService {
    private final ApiClient apiClient;

    public WalletService() {
        this.apiClient = new ApiClient();
    }

    public List<WalletAccount> getFilteredAccounts(String brand, String bin,
            String walletType, String creditType, String status) throws Exception {
        return apiClient.getFilteredWalletAccounts(brand, bin, walletType, creditType, status);
    }

    // Otros métodos para operaciones de cartera...
}