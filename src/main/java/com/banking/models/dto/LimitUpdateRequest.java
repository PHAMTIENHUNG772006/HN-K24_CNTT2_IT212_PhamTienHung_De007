package com.banking.models.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class LimitUpdateRequest {
    @NotBlank(message = "Số tài khoản không được để trống")
    private String accountNumber;

    @NotNull(message = "Hạn mức mới không được để trống")
    @DecimalMin(value = "0.00", message = "Hạn mức không được âm")
    private BigDecimal newDailyLimit;
}