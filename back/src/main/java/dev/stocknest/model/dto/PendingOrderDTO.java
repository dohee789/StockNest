package dev.stocknest.model.dto;

import dev.stocknest.model.enums.ConditionType;
import dev.stocknest.model.enums.OrderStatus;
import dev.stocknest.model.enums.OrderType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PendingOrderDTO {

    private String id;
    private String stockCode;
    private String stockName;
    private OrderType orderType;
    private ConditionType conditionType;
    private long targetPrice;
    private int amount;
    private OrderStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime executedAt;
    private String customerId;
}
