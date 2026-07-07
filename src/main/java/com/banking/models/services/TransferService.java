package com.banking.models.services;

import com.banking.exceptions.DailyLimitExceededException;
import com.banking.models.entities.AccountLimitState;
import com.banking.models.entities.BankAccount;
import com.banking.models.entities.TransactionHistory;
import com.banking.models.repositories.AccountLimitStateRepository;
import com.banking.models.repositories.BankAccountRepository;
import com.banking.models.repositories.TransactionHistoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransferService {

    private final BankAccountRepository accountRepository;
    private final AccountLimitStateRepository limitStateRepository;
    private final TransactionHistoryRepository transactionRepository;

    @Transactional
    public String processTransfer(String senderAcctNum, String receiverAcctNum, BigDecimal amount) {
        // 1. Khóa tài khoản gửi (Pessimistic Lock)
        BankAccount sender = accountRepository.findByAccountNumberWithLock(senderAcctNum)
                .orElseThrow(() -> new RuntimeException("Tài khoản gửi không tồn tại"));

        BankAccount receiver = accountRepository.findByAccountNumber(receiverAcctNum)
                .orElseThrow(() -> new RuntimeException("Tài khoản nhận không tồn tại"));

        if (sender.getAccountNumber().equals(receiver.getAccountNumber())) {
            throw new RuntimeException("Tài khoản gửi và nhận không được trùng nhau");
        }

        // 2. Kiểm tra số dư
        if (sender.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("Số dư không đủ");
        }

        // 3. Kiểm tra hạn mức ngày
        LocalDate today = LocalDate.now(ZoneId.of("Asia/Ho_Chi_Minh"));
        AccountLimitState limitState = limitStateRepository.findByBankAccountAndDateKeyWithLock(sender, today)
                .orElseGet(() -> {
                    AccountLimitState newState = AccountLimitState.builder()
                            .bankAccount(sender)
                            .currentDateKey(today)
                            .accumulatedAmount(BigDecimal.ZERO)
                            .build();
                    return limitStateRepository.save(newState);
                });

        BigDecimal totalAfterTransfer = limitState.getAccumulatedAmount().add(amount);
        if (totalAfterTransfer.compareTo(sender.getDailyLimit()) > 0) {
            throw new DailyLimitExceededException(
                    "Quý khách đã vượt hạn mức giao dịch trong ngày.",
                    today,
                    sender.getDailyLimit(),
                    limitState.getAccumulatedAmount(),
                    amount
            );
        }

        // 4. Thực hiện trừ tiền tạm thời
        sender.setBalance(sender.getBalance().subtract(amount));
        accountRepository.save(sender);

        // 5. Cập nhật hạn mức tích lũy
        limitState.setAccumulatedAmount(totalAfterTransfer);
        limitStateRepository.save(limitState);

        // 6. Lưu lịch sử trạng thái PROCESSING
        TransactionHistory history = TransactionHistory.builder()
                .senderAccount(sender)
                .receiverAccount(receiverAcctNum)
                .amount(amount)
                .status(TransactionHistory.TransactionStatus.SUCCESS) // Trong thực tế sẽ qua bước check Core/Napas
                .createdAt(LocalDateTime.now())
                .build();
        
        try {
            // Giả lập logic chuyển tiền thực tế (có thể gọi API bên thứ 3 ở đây)
            receiver.setBalance(receiver.getBalance().add(amount));
            accountRepository.save(receiver);
            transactionRepository.save(history);
        } catch (Exception e) {
            log.error("Lỗi trong quá trình chuyển tiền, thực hiện hoàn tiền (Reversal): {}", e.getMessage());
            reverseTransfer(senderAcctNum, amount, today);
            throw new RuntimeException("Giao dịch thất bại: " + e.getMessage());
        }

        return history.getId();
    }

    /**
     * Logic Hoàn tiền (Transaction Reversal) - SRS Phần IV
     */
    @Transactional
    public void reverseTransfer(String accountNumber, BigDecimal amount, LocalDate date) {
        BankAccount account = accountRepository.findByAccountNumberWithLock(accountNumber)
                .orElseThrow(() -> new RuntimeException("Tài khoản không tồn tại để hoàn tiền"));
        
        // Hoàn lại số dư
        account.setBalance(account.getBalance().add(amount));
        accountRepository.save(account);

        // Giảm số tiền đã tích lũy trong ngày
        limitStateRepository.findByBankAccountAndDateKeyWithLock(account, date).ifPresent(state -> {
            state.setAccumulatedAmount(state.getAccumulatedAmount().subtract(amount));
            limitStateRepository.save(state);
        });
        
        log.info("Đã hoàn tiền {} cho tài khoản {} vào ngày {}", amount, accountNumber, date);
    }

    @Transactional
    public void updateDailyLimit(String accountNumber, BigDecimal newLimit) {
        BankAccount account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Tài khoản không tồn tại"));
        
        LocalDate today = LocalDate.now(ZoneId.of("Asia/Ho_Chi_Minh"));
        limitStateRepository.findByBankAccountAndDateKeyWithLock(account, today).ifPresent(state -> {
            if (newLimit.compareTo(state.getAccumulatedAmount()) < 0) {
                throw new RuntimeException("Hạn mức mới không được nhỏ hơn tổng số tiền đã giao dịch trong ngày (" + state.getAccumulatedAmount() + ")");
            }
        });

        account.setDailyLimit(newLimit);
        accountRepository.save(account);
    }
}