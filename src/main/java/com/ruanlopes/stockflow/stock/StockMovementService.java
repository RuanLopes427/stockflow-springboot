package com.ruanlopes.stockflow.stock;

import com.ruanlopes.stockflow.common.exception.BusinessRuleException;
import com.ruanlopes.stockflow.common.exception.ErrorCode;
import com.ruanlopes.stockflow.common.exception.ResourceNotFoundException;
import com.ruanlopes.stockflow.product.Product;
import com.ruanlopes.stockflow.product.ProductRepository;
import com.ruanlopes.stockflow.stock.dto.StockMovementRequest;
import com.ruanlopes.stockflow.stock.dto.StockMovementResponse;
import com.ruanlopes.stockflow.stock.enums.MovementType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class StockMovementService {

    private final StockMovementRepository stockMovementRepository;
    private final ProductRepository productRepository;

    public StockMovementService(StockMovementRepository stockMovementRepository, ProductRepository productRepository){
        this.stockMovementRepository = stockMovementRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public StockMovementResponse register(StockMovementRequest request){
        if (!request.reason().isManual()){
            throw new BusinessRuleException(ErrorCode.INVALID_MOVEMENT_REASON, "Reason cannot be used in a manual movement");
        }
        if (!request.reason().allows(request.type())){
            throw new BusinessRuleException(ErrorCode.INVALID_MOVEMENT_REASON, "Reason is not compatible with the movement type");
        }

        Product product = productRepository.findById(request.productId())
                .orElseThrow(() -> new ResourceNotFoundException(request.productId()));

        BigDecimal averageCurrentCost = product.getAverageCost();

        if (request.type().equals(MovementType.IN)){
            product.increaseStock(request.quantity(), averageCurrentCost);
        }
        else if (request.type().equals(MovementType.OUT)) {
            product.decreaseStock(request.quantity());
        }
        StockMovement stockMovement = new StockMovement(
                request.type(),
                request.reason(),
                request.quantity(),
                averageCurrentCost,
                request.note(),
                product
        );

        stockMovementRepository.save(stockMovement);
        return StockMovementResponse.from(stockMovement);
    }

    @Transactional(readOnly = true)
    public Page<StockMovementResponse> findByProductId(Long productId, Pageable pageable){

        if(!productRepository.existsById(productId)){
            throw new ResourceNotFoundException(productId);
        }

        return stockMovementRepository.findByProductId(productId, pageable)
                .map(StockMovementResponse::from);
    }
}
