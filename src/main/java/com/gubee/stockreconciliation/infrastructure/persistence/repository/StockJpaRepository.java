package com.gubee.stockreconciliation.infrastructure.persistence.repository;

import com.gubee.stockreconciliation.infrastructure.persistence.entity.StockEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StockJpaRepository extends JpaRepository<StockEntity, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM StockEntity s WHERE s.accountId = :accountId AND s.sku = :sku")
    Optional<StockEntity> findByAccountIdAndSkuForUpdate(
        @Param("accountId") String accountId,
        @Param("sku") String sku
    );

    Optional<StockEntity> findByAccountIdAndSku(String accountId, String sku);
}

