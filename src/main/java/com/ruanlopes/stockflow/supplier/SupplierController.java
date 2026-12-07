package com.ruanlopes.stockflow.supplier;

import com.ruanlopes.stockflow.supplier.dto.SupplierCreateRequest;
import com.ruanlopes.stockflow.supplier.dto.SupplierResponse;
import com.ruanlopes.stockflow.supplier.dto.SupplierUpdateRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping(value = "/api/suppliers")
public class SupplierController {

    private final SupplierService supplierService;

    public SupplierController(SupplierService supplierService){
        this.supplierService = supplierService;
    }

    @PostMapping
    public ResponseEntity<SupplierResponse> create(@RequestBody @Valid SupplierCreateRequest supplierCreateRequest){

        SupplierResponse supplier = supplierService.create(supplierCreateRequest);
        URI uri = ServletUriComponentsBuilder.
                fromCurrentRequest().
                path("/{id}").
                buildAndExpand(supplier.id()).
                toUri();
        return ResponseEntity.created(uri).body(supplier);
    }

    @GetMapping(value = "/{id}" )
    public ResponseEntity<SupplierResponse> findById(@PathVariable Long id){
        SupplierResponse supplier = supplierService.findById(id);
        return ResponseEntity.ok().body(supplier);
    }

    @PutMapping(value = "/{id}")
    public ResponseEntity<SupplierResponse> update(@PathVariable Long id, @RequestBody @Valid SupplierUpdateRequest supplierUpdateRequest){
        SupplierResponse supplier = supplierService.update(id, supplierUpdateRequest);
        return ResponseEntity.ok().body(supplier);
    }

    @GetMapping
    public ResponseEntity<Page<SupplierResponse>> findAll(Pageable pageable){
        Page<SupplierResponse> page = supplierService.findAll(pageable);
        return ResponseEntity.ok().body(page);
    }

    @PatchMapping(value = "/{id}/activate")
    public ResponseEntity<Void> activate(@PathVariable Long id){
        supplierService.activate(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping(value = "/{id}/deactivate")
    public ResponseEntity<Void> deactivate(@PathVariable Long id){
        supplierService.deactivate(id);
        return ResponseEntity.noContent().build();
    }
}
