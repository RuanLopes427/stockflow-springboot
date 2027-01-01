package com.ruanlopes.stockflow.purchase;

import com.ruanlopes.stockflow.purchase.dto.PurchaseOrderCreateRequest;
import com.ruanlopes.stockflow.purchase.dto.PurchaseOrderResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping(value = "/api/purchase-orders")
public class PurchaseOrderController {

    private final PurchaseOrderService purchaseOrderService;

    public PurchaseOrderController(PurchaseOrderService service){
        this.purchaseOrderService = service;
    }

    @PostMapping
    public ResponseEntity<PurchaseOrderResponse> create (@Valid @RequestBody PurchaseOrderCreateRequest request){

        PurchaseOrderResponse response = purchaseOrderService.create(request);
        URI uri = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}").buildAndExpand(response.id()).toUri();

        return ResponseEntity.created(uri).body(response);
    }

    @GetMapping(value = "/{id}")
    public ResponseEntity<PurchaseOrderResponse> findById(@PathVariable Long id){

        PurchaseOrderResponse response = purchaseOrderService.findById(id);
        return ResponseEntity.ok().body(response);
    }
}
