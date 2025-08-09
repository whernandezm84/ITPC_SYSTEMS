package com.itpc.server.services;

import com.itpc.server.models.WalletAccount;
import com.itpc.server.repositories.WalletRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class WalletService {
    private final WalletRepository walletRepository;

    public WalletService(WalletRepository walletRepository) {
        this.walletRepository = walletRepository;
    }

    public List<WalletAccount> getFilteredWalletAccounts(
            String brand, String bin, String walletType,
            String creditType, String status) {

        return walletRepository.findByBrandContainingAndBinContainingAndWalletTypeContainingAndCreditTypeContainingAndWalletStatusContaining(
            brand != null ? brand : "",
            bin != null ? bin : "",
            walletType != null ? walletType : "",
            creditType != null ? creditType : "",
            status != null ? status : ""
        );
    }

    // Otros métodos para operaciones de cartera...
}