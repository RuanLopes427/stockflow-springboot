package com.ruanlopes.stockflow.category;

import com.ruanlopes.stockflow.category.dto.CategoryRequest;
import com.ruanlopes.stockflow.category.dto.CategoryResponse;
import com.ruanlopes.stockflow.common.exception.BusinessRuleException;
import com.ruanlopes.stockflow.common.exception.DuplicateResourceException;
import com.ruanlopes.stockflow.common.exception.ErrorCode;
import com.ruanlopes.stockflow.common.exception.ResourceNotFoundException;
import com.ruanlopes.stockflow.product.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    private final ProductRepository productRepository;

    public CategoryService(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public CategoryResponse create(CategoryRequest categoryRequest) {

        if (categoryRepository.existsByNameIgnoreCase(categoryRequest.name())) {
            throw new DuplicateResourceException("Category name already exists in database");
        }

        Category category = new Category(categoryRequest.name());
        categoryRepository.save(category);
        return CategoryResponse.from(category);
    }

    @Transactional(readOnly = true)
    public CategoryResponse findById(Long id) {
        Category category = categoryRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException(id));
        return CategoryResponse.from(category);
    }

    @Transactional
    public CategoryResponse update(Long id, CategoryRequest categoryRequest) {

        Category category = categoryRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException(id));

        if (categoryRepository.existsByNameIgnoreCaseAndIdNot(categoryRequest.name(), id)) {
            throw new DuplicateResourceException("Resource with this name already exists");
        }
        updateData(category, categoryRequest);

        category = categoryRepository.save(category);
        return CategoryResponse.from(category);
    }


    @Transactional(readOnly = true)
    public Page<CategoryResponse> findAll(Pageable pageable) {
        Page<Category> page = categoryRepository.findAll(pageable);
        return page.map(CategoryResponse::from);
    }

    @Transactional
    public void delete(Long id) {

        if (!categoryRepository.existsById(id)) {
           throw new ResourceNotFoundException(id);
        }

        if (productRepository.existsByCategoryId(id)){
            throw new BusinessRuleException(ErrorCode.CATEGORY_HAS_PRODUCTS, "Category with products cannot be deleted");
        }
        categoryRepository.deleteById(id);
    }

    private void updateData(Category category, CategoryRequest categoryRequest) {
        category.setName(categoryRequest.name());
    }




}