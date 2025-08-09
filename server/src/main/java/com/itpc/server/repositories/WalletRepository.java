package com.itpc.server.repositories;

import com.itpc.server.models.WalletAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import java.util.List;

public interface WalletRepository extends JpaRepository<WalletAccount, Long>,
    JpaSpecificationExecutor<WalletAccount> {

    List<WalletAccount> findByBrandContainingAndBinContainingAndWalletTypeContainingAndCreditTypeContainingAndWalletStatusContaining(
        String brand, String bin, String walletType, String creditType, String status);
}