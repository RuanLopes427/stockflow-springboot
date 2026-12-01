package com.ruanlopes.stockflow.category;

import com.ruanlopes.stockflow.category.dto.CategoryRequest;
import com.ruanlopes.stockflow.category.dto.CategoryResponse;
import com.ruanlopes.stockflow.common.exception.DuplicateResourceException;
import com.ruanlopes.stockflow.common.exception.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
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
        UpdateData(category, categoryRequest);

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
        categoryRepository.deleteById(id);
    }

    private void UpdateData(Category category, CategoryRequest categoryRequest) {
        category.setName(categoryRequest.name());
    }

}