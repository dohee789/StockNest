package dev.stocknest.scheduler;

import dev.stocknest.component.StockDataComponent;
import dev.stocknest.model.dto.StockDTO;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class StockPriceScheduler {

    private final SimpMessagingTemplate messagingTemplate;
    private final StockDataComponent stockDataComponent;

    // 종목별 구독자 수 (reference counting)
    private final Map<String, AtomicInteger> subscriptionCounts = new ConcurrentHashMap<>();

    public StockPriceScheduler(SimpMessagingTemplate messagingTemplate,
                                StockDataComponent stockDataComponent) {
        this.messagingTemplate = messagingTemplate;
        this.stockDataComponent = stockDataComponent;
    }

    public void addSubscription(String stockCode) {
        subscriptionCounts.computeIfAbsent(stockCode, k -> new AtomicInteger(0)).incrementAndGet();
    }

    public void removeSubscription(String stockCode) {
        AtomicInteger count = subscriptionCounts.get(stockCode);
        if (count != null && count.decrementAndGet() <= 0) {
            subscriptionCounts.remove(stockCode);
        }
    }

    public int getSubscriberCount(String stockCode) {
        AtomicInteger count = subscriptionCounts.get(stockCode);
        return count != null ? count.get() : 0;
    }

    // 30초마다 구독된 종목의 시세를 WebSocket으로 브로드캐스트
    @Scheduled(fixedDelay = 30000)
    public void broadcastStockPrices() {
        if (subscriptionCounts.isEmpty()) return;

        List<StockDTO> prices = new ArrayList<>();
        for (String code : subscriptionCounts.keySet()) {
            try {
                StockDTO dto = stockDataComponent.getStockChart(code, code);
                if (dto != null) {
                    prices.add(dto);
                }
            } catch (Exception e) {
                // 개별 종목 조회 실패는 무시
            }
        }

        if (!prices.isEmpty()) {
            messagingTemplate.convertAndSend("/topic/stock-prices", prices);
        }
    }
}
