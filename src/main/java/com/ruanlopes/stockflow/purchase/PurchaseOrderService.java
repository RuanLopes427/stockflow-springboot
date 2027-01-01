package com.ruanlopes.stockflow.purchase;

import com.ruanlopes.stockflow.common.exception.ResourceNotFoundException;
import com.ruanlopes.stockflow.purchase.dto.PurchaseOrderCreateRequest;
import com.ruanlopes.stockflow.purchase.dto.PurchaseOrderResponse;
import com.ruanlopes.stockflow.supplier.Supplier;
import com.ruanlopes.stockflow.supplier.SupplierRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PurchaseOrderService {

    private final PurchaseOrderRepository purchaseOrderRepository;
    private final SupplierRepository supplierRepository;

    public PurchaseOrderService (PurchaseOrderRepository purchaseOrderRepository, SupplierRepository supplierRepository){
        this.purchaseOrderRepository = purchaseOrderRepository;
        this.supplierRepository = supplierRepository;
    }

    @Transactional
    public PurchaseOrderResponse create(PurchaseOrderCreateRequest request){

        Supplier supplier = supplierRepository
                .findById(request.supplierId())
                .orElseThrow(() -> new ResourceNotFoundException(request.supplierId()));

        PurchaseOrder purchaseOrder = new PurchaseOrder(supplier);
        purchaseOrder = purchaseOrderRepository.save(purchaseOrder);
        return PurchaseOrderResponse.from(purchaseOrder);
    }

    @Transactional(readOnly = true)
    public PurchaseOrderResponse findById(Long id){
        PurchaseOrder purchaseOrder = purchaseOrderRepository.
                findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(id));

        return PurchaseOrderResponse.from(purchaseOrder);
    }
}
