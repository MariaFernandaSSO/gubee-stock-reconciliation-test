package com.gubee.stockreconciliation.infrastructure.persistence.entity;

import com.gubee.stockreconciliation.domain.enums.EventStatus;
import com.gubee.stockreconciliation.domain.enums.EventType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "stock_events")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StockEventEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String eventId;

    @Column(nullable = false, length = 50)
    @Enumerated(EnumType.STRING)
    private EventType type;

    @Column(nullable = false, length = 30)
    @Enumerated(EnumType.STRING)
    private EventStatus status;

    @Column(nullable = false, length = 100)
    private String accountId;

    @Column(nullable = false, length = 100)
    private String sku;

    @Column(length = 100)
    private String marketplace;

    @Column(length = 100)
    private String externalOrderId;

    @Column
    private Integer quantity;

    @Column
    private Integer available;

    @Column
    private Integer quantitySent;

    @Column(length = 255)
    private String reason;

    @Column(nullable = false)
    private Instant occurredAt;

    @Column(nullable = false)
    private Instant processedAt;

    @Column(columnDefinition = "TEXT")
    private String notes;
}

