package com.ruanlopes.stockflow.supplier;

import com.ruanlopes.stockflow.common.exception.DuplicateResourceException;
import com.ruanlopes.stockflow.common.exception.ResourceNotFoundException;
import com.ruanlopes.stockflow.supplier.dto.SupplierCreateRequest;
import com.ruanlopes.stockflow.supplier.dto.SupplierResponse;
import com.ruanlopes.stockflow.supplier.dto.SupplierUpdateRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SupplierService {

    private final SupplierRepository supplierRepository;

    public SupplierService(SupplierRepository supplierRepository){
        this.supplierRepository = supplierRepository;
    }

    @Transactional
    public SupplierResponse create(SupplierCreateRequest supplierCreateRequest){

        if(supplierRepository.existsByCnpj(supplierCreateRequest.cnpj())){
            throw new DuplicateResourceException("Supplier with this CNPJ already exists");
        }

        Supplier supplier = new Supplier(supplierCreateRequest.name(),
                supplierCreateRequest.cnpj(),
                supplierCreateRequest.email(),
                supplierCreateRequest.phone());
        supplier = supplierRepository.save(supplier);
        return SupplierResponse.from(supplier);
    }

    @Transactional(readOnly = true)
    public SupplierResponse findById(Long id){
        Supplier supplier = supplierRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException(id));
        return SupplierResponse.from(supplier);
    }

    @Transactional
    public SupplierResponse update(Long id, SupplierUpdateRequest supplierUpdateRequest){

        Supplier supplier = supplierRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException(id));

        updateRequestToSupplier(supplier, supplierUpdateRequest);
        return SupplierResponse.from(supplier);
    }

    @Transactional(readOnly = true)
    public Page<SupplierResponse> findAll(Pageable pageable){
        Page<Supplier> page = supplierRepository.findAll(pageable);
        return page.map(SupplierResponse::from);
    }


    @Transactional
    public void activate(Long id){
        Supplier supplier = supplierRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException(id));
        supplier.activate();
    }

    @Transactional
    public void deactivate(Long id){
        Supplier supplier = supplierRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException(id));
        supplier.deactivate();
    }

    private void requestToSupplier(Supplier supplier, SupplierCreateRequest supplierCreateRequest){
        supplier.setEmail(supplierCreateRequest.email());
        supplier.setName(supplierCreateRequest.name());
        supplier.setPhone(supplierCreateRequest.phone());
    }

    private void updateRequestToSupplier(Supplier supplier, SupplierUpdateRequest supplierUpdateRequest){
        supplier.setEmail(supplierUpdateRequest.email());
        supplier.setName(supplierUpdateRequest.name());
        supplier.setPhone(supplierUpdateRequest.phone());
    }


}
