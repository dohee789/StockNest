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
@Table(name = "watch_stock", indexes = {
        @Index(name = "idx_watch_customer", columnList = "customer_id")
})
public class WatchStock extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "watch_id", updatable = false, nullable = false)
    private String id;

    @Column(name = "watch_index", columnDefinition = "BIGINT DEFAULT 0")
    private long index;

    @Column(name = "stock_code", nullable = false)
    private String stockCode;

    @Column(name = "stock_name", nullable = false)
    private String stockName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;
}
