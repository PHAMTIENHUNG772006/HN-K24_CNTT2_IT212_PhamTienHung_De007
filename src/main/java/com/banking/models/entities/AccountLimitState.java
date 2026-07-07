package com.banking.models.entities;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "account_limit_state", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"account_id", "current_date_key"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccountLimitState {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false)
    private BankAccount bankAccount;

    @Column(name = "current_date_key", nullable = false)
    private LocalDate currentDateKey;

    @Column(name = "accumulated_amount", nullable = false, precision = 19, scale = 4)
    @Builder.Default
    private BigDecimal accumulatedAmount = BigDecimal.ZERO;

    @Version
    private Integer version;
}