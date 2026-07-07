package com.banking.controllers;

import com.banking.models.dto.LimitUpdateRequest;
import com.banking.models.dto.TransferRequest;
import com.banking.models.services.TransferService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class TransferController {

    private final TransferService transferService;

    @PostMapping("/transfers")
    public ResponseEntity<?> transfer(@Valid @RequestBody TransferRequest request) {
        String transactionId = transferService.processTransfer(
                request.getSenderAccountNumber(),
                request.getReceiverAccountNumber(),
                request.getAmount()
        );
        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Giao dịch thành công.",
                "transactionId", transactionId
        ));
    }

    @PutMapping("/accounts/daily-limit")
    public ResponseEntity<?> updateDailyLimit(@Valid @RequestBody LimitUpdateRequest request) {
        transferService.updateDailyLimit(request.getAccountNumber(), request.getNewDailyLimit());
        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Cập nhật hạn mức thành công."
        ));
    }
}