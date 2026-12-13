package com.ruanlopes.stockflow.product;


import org.jspecify.annotations.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {

    boolean existsBySku(String sku);

    @EntityGraph(attributePaths = "category")
    Page<Product> findAll(@NonNull Specification<Product> specification, @NonNull Pageable pageable);

    boolean existsByCategoryId(Long id);
}
