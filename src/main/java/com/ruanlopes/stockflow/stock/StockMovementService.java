package com.ruanlopes.stockflow.stock;

import com.ruanlopes.stockflow.common.exception.BusinessRuleException;
import com.ruanlopes.stockflow.common.exception.ErrorCode;
import com.ruanlopes.stockflow.common.exception.ResourceNotFoundException;
import com.ruanlopes.stockflow.product.Product;
import com.ruanlopes.stockflow.product.ProductRepository;
import com.ruanlopes.stockflow.stock.dto.StockAdjustmentRequest;
import com.ruanlopes.stockflow.stock.dto.StockMovementRequest;
import com.ruanlopes.stockflow.stock.dto.StockMovementResponse;
import com.ruanlopes.stockflow.stock.enums.MovementReason;
import com.ruanlopes.stockflow.stock.enums.MovementType;
import org.jspecify.annotations.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

@Service
public class StockMovementService {

    private final StockMovementRepository stockMovementRepository;
    private final ProductRepository productRepository;

    public StockMovementService(StockMovementRepository stockMovementRepository, ProductRepository productRepository){
        this.stockMovementRepository = stockMovementRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public StockMovementResponse register(@NonNull StockMovementRequest request){
        if (!request.reason().isManual()){
            throw new BusinessRuleException(ErrorCode.INVALID_MOVEMENT_REASON, "Reason cannot be used in a manual movement");
        }
        if (!request.reason().allows(request.type())){
            throw new BusinessRuleException(ErrorCode.INVALID_MOVEMENT_REASON, "Reason is not compatible with the movement type");
        }

        Product product = productRepository.findById(request.productId())
                .orElseThrow(() -> new ResourceNotFoundException(request.productId()));

        return applyMovement(product, request.type(), request.reason(), request.quantity(), request.note());
    }

    @Transactional(readOnly = true)
    public Page<StockMovementResponse> findByProductId(Long productId, Pageable pageable){

        if(!productRepository.existsById(productId)){
            throw new ResourceNotFoundException(productId);
        }

        return stockMovementRepository.findByProductId(productId, pageable)
                .map(StockMovementResponse::from);
    }

    @Transactional
    public Optional<StockMovementResponse> adjust(StockAdjustmentRequest adjustmentRequest){

        Product product = productRepository.findById(adjustmentRequest.productId())
                .orElseThrow(() -> new ResourceNotFoundException(adjustmentRequest.productId()));

        Integer difference =  adjustmentRequest.countedQuantity() - product.getCurrentStock();

        if (difference.equals(0)){
            return Optional.empty();
        }

        MovementType type;

        if (difference > 0) {
            type = MovementType.IN;
        }
        else {
            type = MovementType.OUT;
        }

        Integer quantity = Math.abs(difference);

        return Optional.of(applyMovement(
                product,
                type,
                MovementReason.INVENTORY_ADJUSTMENT,
                quantity,
                adjustmentRequest.note()));
    }

    @Transactional
    public StockMovementResponse reverse(Long movementId) {

        StockMovement stockMovement = stockMovementRepository.findById(movementId)
                .orElseThrow(() -> new ResourceNotFoundException(movementId));

        if (stockMovementRepository.existsByReversedMovementId(stockMovement.getId())){
            throw new BusinessRuleException(ErrorCode.MOVEMENT_NOT_REVERSIBLE, "Movement already reversed");
        }

        StockMovement lastMovement = stockMovementRepository
                .findFirstByProductIdOrderByIdDesc(stockMovement.getProduct().getId())
                .orElseThrow(() -> new BusinessRuleException(ErrorCode.MOVEMENT_NOT_REVERSIBLE, "Product never had a movement"));

        if (!lastMovement.getId().equals(stockMovement.getId())){
            throw new BusinessRuleException(ErrorCode.MOVEMENT_NOT_REVERSIBLE, "This movement is not the last product movement");
        }

        StockMovement previousMovement = stockMovementRepository
                .findFirstByProductIdAndIdLessThanOrderByIdDesc(stockMovement.getProduct().getId(), lastMovement.getId())
                .orElse(null);

        int previousBalance = previousMovement != null ? previousMovement.getBalanceAfter() : 0;

        BigDecimal previousAverageCost = previousMovement != null ? previousMovement.getAverageCostAfter() : BigDecimal.ZERO;

        StockMovement reversalMovement = stockMovementRepository.save(stockMovement.reverse(previousBalance, previousAverageCost));

        return StockMovementResponse.from(reversalMovement);

    }

    private StockMovementResponse applyMovement(Product product,
                                                MovementType type,
                                                MovementReason reason,
                                                Integer quantity,
                                                String note){

        BigDecimal averageCurrentCost = product.getAverageCost();

        if (type.equals(MovementType.IN)){
            product.increaseStock(quantity, averageCurrentCost);
        }
        else if (type.equals(MovementType.OUT)) {
            product.decreaseStock(quantity);
        }
        StockMovement stockMovement = new StockMovement(
                type,
                reason,
                quantity,
                averageCurrentCost,
                note,
                product
        );
        stockMovementRepository.save(stockMovement);
        return StockMovementResponse.from(stockMovement);
    }
}
