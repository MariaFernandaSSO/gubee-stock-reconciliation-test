package com.gubee.stockreconciliation.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "stocks", uniqueConstraints = @UniqueConstraint(columnNames = {"accountId", "sku"}))
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StockEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String accountId;

    @Column(nullable = false, length = 100)
    private String sku;

    @Column(nullable = false)
    private Integer available;

    @Column(nullable = false)
    @Version
    private Long version;

    @Column(nullable = false)
    private Instant lastUpdatedAt;

    @Column(length = 100)
    private String lastEventId;
}


