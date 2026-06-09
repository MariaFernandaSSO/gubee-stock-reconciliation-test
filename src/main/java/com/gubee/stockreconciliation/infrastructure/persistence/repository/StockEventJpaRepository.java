package com.gubee.stockreconciliation.infrastructure.persistence.repository;

import com.gubee.stockreconciliation.domain.enums.EventStatus;
import com.gubee.stockreconciliation.domain.enums.EventType;
import com.gubee.stockreconciliation.infrastructure.persistence.entity.StockEventEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StockEventJpaRepository extends JpaRepository<StockEventEntity, Long> {

    Optional<StockEventEntity> findByEventId(String eventId);

    List<StockEventEntity> findByStatus(EventStatus status);

    Optional<StockEventEntity> findByAccountIdAndSkuAndExternalOrderIdAndMarketplaceAndType(
        String accountId,
        String sku,
        String externalOrderId,
        String marketplace,
        EventType type
    );

    @Query("SELECT se FROM StockEventEntity se WHERE " +
        "se.accountId = :accountId AND se.sku = :sku AND " +
        "se.externalOrderId = :externalOrderId AND se.marketplace = :marketplace AND " +
        "se.type = 'ORDER_CREATED' AND se.status = 'PROCESSED'")
    Optional<StockEventEntity> findProcessedOrderCreated(
        @Param("accountId") String accountId,
        @Param("sku") String sku,
        @Param("externalOrderId") String externalOrderId,
        @Param("marketplace") String marketplace
    );

    @Query("SELECT se FROM StockEventEntity se WHERE " +
        "se.accountId = :accountId AND se.sku = :sku AND " +
        "se.externalOrderId = :externalOrderId AND se.marketplace = :marketplace AND " +
        "se.type = 'ORDER_CANCELLED' AND se.status = 'PENDING'")
    Optional<StockEventEntity> findPendingOrderCancelled(
        @Param("accountId") String accountId,
        @Param("sku") String sku,
        @Param("externalOrderId") String externalOrderId,
        @Param("marketplace") String marketplace
    );

    @Query("SELECT se FROM StockEventEntity se WHERE " +
        "se.accountId = :accountId AND se.sku = :sku AND " +
        "se.externalOrderId = :externalOrderId AND se.marketplace = :marketplace AND " +
        "se.type = :type AND se.status = 'PROCESSED'")
    Optional<StockEventEntity> findProcessedRestorationOrCancellation(
        @Param("accountId") String accountId,
        @Param("sku") String sku,
        @Param("externalOrderId") String externalOrderId,
        @Param("marketplace") String marketplace,
        @Param("type") EventType type
    );
}

