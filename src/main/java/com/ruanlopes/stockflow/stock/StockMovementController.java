package com.ruanlopes.stockflow.stock;

import com.ruanlopes.stockflow.stock.dto.StockMovementRequest;
import com.ruanlopes.stockflow.stock.dto.StockMovementResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/api/stock")
public class StockMovementController {

    private final StockMovementService stockService;

    public StockMovementController(StockMovementService service) {
        stockService = service;
    }

    @PostMapping(path = "/movements")
    public ResponseEntity<StockMovementResponse> register(@Valid @RequestBody StockMovementRequest request) {
        StockMovementResponse response = stockService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
