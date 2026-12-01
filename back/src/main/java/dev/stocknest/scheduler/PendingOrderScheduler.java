package dev.stocknest.scheduler;

import dev.stocknest.service.PendingOrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;

@Slf4j
@Component
@RequiredArgsConstructor
public class PendingOrderScheduler {

    private static final ZoneId KST = ZoneId.of("Asia/Seoul");
    private static final LocalTime MARKET_OPEN = LocalTime.of(9, 0);
    private static final LocalTime MARKET_CLOSE = LocalTime.of(15, 30);

    private final PendingOrderService pendingOrderService;

    /**
     * 30초마다 PENDING 지정가 주문 체결 조건 확인
     * 장 시간(평일 09:00~15:30 KST) 외에는 스킵
     */
    @Scheduled(fixedDelay = 30000)
    public void checkPendingOrders() {
        if (!isMarketOpen()) {
            return;
        }
        try {
            pendingOrderService.checkAndExecuteAll();
        } catch (Exception e) {
            log.error("지정가 주문 스케줄러 오류: {}", e.getMessage());
        }
    }

    private boolean isMarketOpen() {
        LocalDateTime now = LocalDateTime.now(KST);
        DayOfWeek day = now.getDayOfWeek();
        if (day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY) {
            return false;
        }
        LocalTime time = now.toLocalTime();
        return !time.isBefore(MARKET_OPEN) && !time.isAfter(MARKET_CLOSE);
    }
}
