package dev.stocknest.model.dto;

import dev.stocknest.model.enums.TradeType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TradeHistoryDTO {
    private String id;
    private TradeType tradeType;
    private String stockCode;
    private String stockName;
    private int amount;
    private long pricePerStock;
    private long totalPrice;
    private LocalDateTime tradeTime;
    private String customerId;
}
