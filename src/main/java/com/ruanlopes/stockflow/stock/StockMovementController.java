package com.ruanlopes.stockflow.stock;

import com.ruanlopes.stockflow.stock.dto.StockAdjustmentRequest;
import com.ruanlopes.stockflow.stock.dto.StockMovementRequest;
import com.ruanlopes.stockflow.stock.dto.StockMovementResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.SortDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping(value = "/api")
public class StockMovementController {

    private final StockMovementService stockService;

    public StockMovementController(StockMovementService service) {
        stockService = service;
    }

    @PostMapping(path = "/stock/movements")
    public ResponseEntity<StockMovementResponse> register(@Valid @RequestBody StockMovementRequest request) {
        StockMovementResponse response = stockService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

        @GetMapping(path = "/products/{id}/movements")
        public ResponseEntity<Page<StockMovementResponse>> findByProduct(@PathVariable Long id,
                                                                         @SortDefault.SortDefaults({
                                                                                 @SortDefault(sort = "occurredAt", direction = Sort.Direction.DESC),
                                                                                 @SortDefault(sort = "id", direction = Sort.Direction.DESC)
                                                                         }) Pageable pageable){

        Page<StockMovementResponse> page = stockService.findByProductId(id, pageable);
        return ResponseEntity.ok().body(page);
    }

    @PostMapping(path = "/stock/adjustments")
    public ResponseEntity<StockMovementResponse> adjust (@Valid @RequestBody StockAdjustmentRequest adjustmentRequest){

        return stockService.adjust(adjustmentRequest)
                .map(response -> ResponseEntity.status(HttpStatus.CREATED).body(response))
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @PostMapping(path = "/stock/movements/{id}/reversal")
    public ResponseEntity<StockMovementResponse> reverse(@PathVariable Long id){
        StockMovementResponse response = stockService.reverse(id);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
