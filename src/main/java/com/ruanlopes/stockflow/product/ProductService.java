package com.ruanlopes.stockflow.product;

import com.ruanlopes.stockflow.category.Category;
import com.ruanlopes.stockflow.category.CategoryRepository;
import com.ruanlopes.stockflow.common.exception.DuplicateResourceException;
import com.ruanlopes.stockflow.common.exception.ResourceNotFoundException;
import com.ruanlopes.stockflow.product.specification.ProductSpecification;
import com.ruanlopes.stockflow.product.dto.ProductCreateRequest;
import com.ruanlopes.stockflow.product.dto.ProductResponse;
import com.ruanlopes.stockflow.product.dto.ProductUpdateRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    @Transactional
    public ProductResponse create(ProductCreateRequest request) {

        if (productRepository.existsBySku(request.sku())) {
            throw new DuplicateResourceException(
                    "Product with this SKU already exists"
            );
        }

        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException(request.categoryId()));

        Product product = new Product(
                request.sku(),
                request.name(),
                request.description(),
                request.unit(),
                request.salePrice(),
                request.minimumStock(),
                category
        );

        Product savedProduct = productRepository.save(product);
        return ProductResponse.from(savedProduct);
    }

    @Transactional(readOnly = true)
    public ProductResponse findById(Long id){
        Product product = productRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException(id));
        return ProductResponse.from(product);
    }

    @Transactional
    public ProductResponse update(Long id, ProductUpdateRequest productUpdateRequest){

        Product product = productRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException(id));
        Category category = categoryRepository
                .findById(productUpdateRequest.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException(productUpdateRequest.categoryId()));

        updateProduct(product, productUpdateRequest);
        product.setCategory(category);
        productRepository.flush();
        return ProductResponse.from(product);
    }

    @Transactional
    public void activate(Long id){
        Product product = productRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException(id));
        product.activate();
    }

    @Transactional
    public void deactivate(Long id){
        Product product = productRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException(id));
        product.deactivate();
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> findAll(Pageable pageable, String name, Long categoryId, Boolean active, Boolean lowStock){

        Specification<Product> specification =  ProductSpecification.build(
                name,
                categoryId,
                active,
                lowStock
        );

        return productRepository.findAll(specification, pageable).map(ProductResponse::from);
    }

    private void updateProduct(Product product, ProductUpdateRequest request){
        product.setName(request.name());
        product.setDescription(request.description());
        product.setMinimumStock(request.minimumStock());
        product.setSalePrice(request.salePrice());
        product.setUnit(request.unit());
    }
}

