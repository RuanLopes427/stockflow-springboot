package com.ruanlopes.stockflow.product.specification;

import com.ruanlopes.stockflow.product.Product;
import org.springframework.data.jpa.domain.Specification;

public class ProductSpecification {


    public static Specification<Product> hasName(String name) {
        return (root, query, cb) ->
                cb.like(
                        cb.lower(root.get("name")),
                        "%" + name.toLowerCase() + "%"
                );

    }

    public static Specification<Product> hasCategory(Long id) {
        return ((root, query, cb) ->
                cb.equal(
                        root.get("category").get("id"),
                        id
                )
        );
    }

    public static Specification<Product> isActive(boolean condiction) {
        return (root, query, cb) ->
                cb.equal(
                        root.get("active"),
                        condiction
                );
    }

    public static Specification<Product> isLowStock() {
        return (root, query, cb) ->

                cb.and(
                        cb.isTrue(root.get("active")),
                        cb.lessThanOrEqualTo(
                                root.get("currentStock"),
                                root.get("minimumStock"))
                );
    }

    public static Specification<Product> build(String name, Long categoryId, Boolean active, Boolean lowStock) {

        Specification<Product> specification = Specification.unrestricted();

        if (name != null) {
            specification = specification.and(hasName(name));
        }

        if (categoryId != null) {
            specification = specification.and(hasCategory(categoryId));
        }

        if (active != null) {
            specification = specification.and(isActive(active));
        }

        if (Boolean.TRUE.equals(lowStock)) {
            specification = specification.and(isLowStock());
        }

        return specification;
    }
}
