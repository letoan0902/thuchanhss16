package org.example.thuchanhss16.service;

import lombok.RequiredArgsConstructor;
import org.example.thuchanhss16.model.SystemLog;
import org.example.thuchanhss16.model.TransactionHistory;
import org.example.thuchanhss16.model.Wallet;
import org.example.thuchanhss16.repository.SystemLogRepository;
import org.example.thuchanhss16.repository.TransactionHistoryRepository;
import org.example.thuchanhss16.repository.WalletRepository;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class WalletService {

    private final WalletRepository walletRepository;
    private final TransactionHistoryRepository transactionHistoryRepository;
    private final SystemLogRepository systemLogRepository;
    private final ObjectProvider<WalletService> walletServiceProvider;

    @Transactional(rollbackFor = RuntimeException.class)
    public void transferMoney(Long fromWalletId, Long toWalletId, BigDecimal amount) {
        try {
            if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
                throw new RuntimeException("So tien chuyen khong hop le");
            }

            Wallet fromWallet = walletRepository.findById(fromWalletId)
                    .orElseThrow(() -> new RuntimeException("Khong tim thay vi gui"));
            Wallet toWallet = walletRepository.findById(toWalletId)
                    .orElseThrow(() -> new RuntimeException("Khong tim thay vi nhan"));

            if (getBalance(fromWallet).compareTo(amount) < 0) {
                throw new RuntimeException("So du vi gui khong du");
            }

            // Buoc 1: Lay tien khoi vi A.
            fromWallet.setBalance(getBalance(fromWallet).subtract(amount));
            walletRepository.save(fromWallet);

            boolean fakeSystemError = true;
            if (fakeSystemError) {
                throw new RuntimeException("Gia lap loi sau khi vi A vua bi tru tien");
            }

            // Buoc 2: Neu khong co loi, cong tien vao vi B va luu bien lai.
            toWallet.setBalance(getBalance(toWallet).add(amount));
            walletRepository.save(toWallet);
            saveTransactionHistory(fromWallet, amount.negate());
            saveTransactionHistory(toWallet, amount);
        } catch (RuntimeException e) {
            walletServiceProvider.getObject().saveSystemLog(e.getMessage());
            throw e;
        }
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void saveSystemLog(String message) {
        SystemLog systemLog = new SystemLog();
        systemLog.setMessage(message);
        systemLog.setCreatedAt(LocalDateTime.now());
        systemLogRepository.save(systemLog);
    }

    private void saveTransactionHistory(Wallet wallet, BigDecimal amount) {
        TransactionHistory transactionHistory = new TransactionHistory();
        transactionHistory.setWallet(wallet);
        transactionHistory.setAmount(amount);
        transactionHistoryRepository.save(transactionHistory);
    }

    private BigDecimal getBalance(Wallet wallet) {
        return wallet.getBalance() == null ? BigDecimal.ZERO : wallet.getBalance();
    }
}
