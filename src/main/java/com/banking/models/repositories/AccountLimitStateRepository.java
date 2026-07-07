package com.banking.models.repositories;

import com.banking.models.entities.AccountLimitState;
import com.banking.models.entities.BankAccount;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface AccountLimitStateRepository extends JpaRepository<AccountLimitState, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM AccountLimitState s WHERE s.bankAccount = :account AND s.currentDateKey = :dateKey")
    Optional<AccountLimitState> findByBankAccountAndDateKeyWithLock(@Param("account") BankAccount account, @Param("dateKey") LocalDate dateKey);

    @Modifying
    @Query("DELETE FROM AccountLimitState s WHERE s.currentDateKey < :cutoffDate")
    int deleteByCurrentDateKeyBefore(@Param("cutoffDate") LocalDate cutoffDate);
}