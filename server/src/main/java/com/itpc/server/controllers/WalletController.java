package com.itpc.server.controllers;

import com.itpc.server.models.WalletAccount;
import com.itpc.server.payload.request.WalletAccountRequest;
import com.itpc.server.payload.response.ApiResponse;
import com.itpc.server.services.WalletService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/wallet-accounts")
public class WalletController {
    @Autowired
    private WalletService walletService;

    @GetMapping
    public List<WalletAccount> getAllWalletAccounts(
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) String bin,
            @RequestParam(required = false) String walletType,
            @RequestParam(required = false) String creditType,
            @RequestParam(required = false) String status) {
        return walletService.getFilteredWalletAccounts(brand, bin, walletType, creditType, status);
    }

    @PostMapping
    public ResponseEntity<?> createWalletAccount(@Valid @RequestBody WalletAccountRequest request) {
        try {
            WalletAccount account = walletService.createWalletAccount(request);
            return ResponseEntity.ok(account);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateWalletAccount(@PathVariable Long id, @Valid @RequestBody WalletAccountRequest request) {
        try {
            WalletAccount account = walletService.updateWalletAccount(id, request);
            return ResponseEntity.ok(account);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteWalletAccount(@PathVariable Long id) {
        try {
            walletService.deleteWalletAccount(id);
            return ResponseEntity.ok(new ApiResponse(true, "Wallet account deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @PostMapping("/import")
    public ResponseEntity<?> importFromFile(@RequestParam("file") MultipartFile file) {
        try {
            List<WalletAccount> accounts = walletService.importFromFile(file);
            return ResponseEntity.ok(accounts);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @GetMapping("/export")
    public ResponseEntity<?> exportToFile() {
        try {
            byte[] fileContent = walletService.exportToFile();
            return ResponseEntity.ok()
                    .header("Content-Disposition", "attachment; filename=wallet_accounts_export.csv")
                    .body(fileContent);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }
}