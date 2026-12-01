package dev.stocknest.model.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Entity
@Table(name = "my_stock", indexes = {
        @Index(name = "idx_mystock_customer", columnList = "customer_id"),
        @Index(name = "idx_mystock_customer_stock", columnList = "customer_id, stock_code", unique = true)
})
public class MyStock extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "mystock_id", updatable = false, nullable = false)
    private String id;

    @Column(name = "amount", nullable = false)
    private int amount;

    @Column(name = "total_buy_price", nullable = false)
    private long totalBuyPrice;

    @Column(name = "stock_code", nullable = false)
    private String stockCode;

    @Column(name = "stock_name", nullable = false)
    private String stockName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;
}
