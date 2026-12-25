package com.ruanlopes.stockflow.stock;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StockMovementRepository extends JpaRepository<StockMovement, Long> {

    Page<StockMovement> findByProductId(Long id, Pageable pageable);

    Optional<StockMovement> findFirstByProductIdOrderByIdDesc(Long productId);

    Optional<StockMovement> findFirstByProductIdAndIdLessThanOrderByIdDesc(Long productId, Long id);

    boolean existsByReversedMovementId(Long id);
}
