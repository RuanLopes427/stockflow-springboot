package com.ruanlopes.stockflow.product.specification;

import com.ruanlopes.stockflow.category.Category;
import com.ruanlopes.stockflow.category.CategoryRepository;
import com.ruanlopes.stockflow.product.Product;
import com.ruanlopes.stockflow.product.ProductRepository;
import com.ruanlopes.stockflow.product.enums.UnitOfMeasure;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class ProductSpecificationTest {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;


    private Category electronics;
    private Category accessories;


    @BeforeEach
    void setUp(){
        electronics = categoryRepository.save(new Category("Electronics"));
        accessories = categoryRepository.save(new Category("Accessories"));

        Product smartTV = productRepository.save(new Product("TV-01",
                "Smart TV",
                null,
                UnitOfMeasure.UN,
                BigDecimal.valueOf(500.99),
                5,
                electronics));

        ReflectionTestUtils.setField(smartTV, "currentStock",  2);

        Product smartphone =  productRepository.save(new Product("PHONE-01",
                "Smartphone",
                null,
                UnitOfMeasure.UN,
                BigDecimal.valueOf(149.99),
                5, electronics));

        ReflectionTestUtils.setField(smartphone, "currentStock", 5);

        Product mouse =  productRepository.save(new Product("MOUSE-01",
                "Mouse",
                null,
                UnitOfMeasure.UN,
                BigDecimal.valueOf(11.99),
                5, accessories));

        ReflectionTestUtils.setField(mouse, "currentStock", 9);

        Product smartWatch = productRepository.save(new Product("WATCH-01",
                "Fitness SMART Watch",
                null,
                UnitOfMeasure.UN,
                BigDecimal.valueOf(59.99),
                5, accessories));

        ReflectionTestUtils.setField(smartWatch, "currentStock", 0);
        smartWatch.deactivate();
    }

    private List<String> codes (Specification<Product> specification){

        Page<Product> page = productRepository.findAll(specification, PageRequest.of(0, 20,Sort.by("sku")));
        return page.map(Product::getSku).getContent();
    }

    @Test
    public void shouldReturnAll_whenNoFilterIsGiven(){
        Specification<Product> specification = ProductSpecification.build(null, null, null, null);

        List<String> result = codes(specification);

        assertEquals(Set.of("TV-01", "PHONE-01", "MOUSE-01", "WATCH-01"), new HashSet<>(result));
    }

    @Test
    public void shouldFilterByName_ignoreCase(){
        Specification<Product> specification = ProductSpecification.build("Smart", null, null, null);

        List<String> result = codes(specification);

        assertEquals(Set.of("TV-01", "PHONE-01", "WATCH-01"), new HashSet<>(result));
    }

    @Test
    public void shouldFilterByCategory(){

        Specification<Product> specification = ProductSpecification.build(null, electronics.getId(), null, null);

        List<String> result = codes(specification);

        assertEquals(Set.of("TV-01", "PHONE-01"), new HashSet<>(result));
    }

    @Test
    public void shouldFilterByActive(){

        Specification<Product> specification = ProductSpecification.build(null, null, false, null);

        List<String> result = codes(specification);

        assertEquals(Set.of("WATCH-01"), new HashSet<>(result));
    }

    @Test
    public void shouldReturnOnlyActiveAtOrBelowMinimum_whenLowStockIsTrue(){

        Specification<Product> specification = ProductSpecification.build(null, null, null, true);

        List<String> result = codes(specification);

        assertEquals(Set.of("TV-01", "PHONE-01"), new HashSet<>(result));
    }

    @Test
    public void shouldNotFilter_whenLowStockIsFalse(){

        Specification<Product> specification = ProductSpecification.build(null, null, null, false);

        List<String> result = codes(specification);

        assertEquals(Set.of("TV-01", "PHONE-01", "MOUSE-01", "WATCH-01"), new HashSet<>(result));
    }

    @Test
    public void shouldCombineFilter(){

        Specification<Product> specification = ProductSpecification.build("Smart", accessories.getId(), null, null);

        List<String> result = codes(specification);

        assertEquals(Set.of("WATCH-01"), new HashSet<>(result));
    }


}