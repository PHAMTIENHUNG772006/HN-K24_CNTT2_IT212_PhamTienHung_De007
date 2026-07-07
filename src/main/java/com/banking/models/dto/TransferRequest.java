package com.banking.models.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class TransferRequest {
    @NotBlank(message = "Số tài khoản gửi không được để trống")
    private String senderAccountNumber;

    @NotBlank(message = "Số tài khoản nhận không được để trống")
    private String receiverAccountNumber;

    @NotNull(message = "Số tiền không được để trống")
    @DecimalMin(value = "1000.00", message = "Số tiền chuyển tối thiểu là 1,000 VND")
    private BigDecimal amount;
}