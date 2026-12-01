package dev.stocknest.model.entity;

import dev.stocknest.model.enums.TradeType;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Entity
@Table(name = "trade_history", indexes = {
        @Index(name = "idx_trade_customer_time", columnList = "customer_id, trade_time DESC"),
        @Index(name = "idx_trade_stock_code", columnList = "stock_code")
})
public class TradeHistory extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "trade_id", updatable = false, nullable = false)
    private String id;

    @Enumerated(EnumType.STRING)
    @Column(name = "trade_type", nullable = false)
    private TradeType tradeType;

    @Column(name = "stock_code", nullable = false)
    private String stockCode;

    @Column(name = "stock_name", nullable = false)
    private String stockName;

    @Column(name = "amount", nullable = false)
    private int amount;

    @Column(name = "price_per_stock", nullable = false)
    private long pricePerStock;

    @Column(name = "total_price", nullable = false)
    private long totalPrice;

    @Column(name = "trade_time", nullable = false)
    private LocalDateTime tradeTime;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;
}
