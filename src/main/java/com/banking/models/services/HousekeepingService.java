package com.banking.models.services;

import com.banking.models.repositories.AccountLimitStateRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
@Slf4j
public class HousekeepingService {

    private final AccountLimitStateRepository limitStateRepository;

    /**
     * Chạy lúc 02:00 sáng hàng ngày để dọn dẹp các bản ghi cache cũ hơn 30 ngày.
     * Theo yêu cầu BR-04 và SRS Phần IV.
     */
    @Scheduled(cron = "0 0 2 * * *")
    @Transactional
    public void cleanupOldLimitStates() {
        log.info("Bắt đầu tiến trình dọndẹp dữ liệu hạn mức cũ...");
        LocalDate cutoffDate = LocalDate.now().minusDays(30);
        int deletedCount = limitStateRepository.deleteByCurrentDateKeyBefore(cutoffDate);
        log.info("Đã xóa {} bản ghi cũ trước ngày {}", deletedCount, cutoffDate);
    }
}