package com.ruanlopes.stockflow.product;

import com.ruanlopes.stockflow.category.CategoryService;
import com.ruanlopes.stockflow.category.dto.CategoryResponse;
import com.ruanlopes.stockflow.common.exception.BusinessRuleException;
import com.ruanlopes.stockflow.common.exception.DuplicateResourceException;
import com.ruanlopes.stockflow.common.exception.ErrorCode;
import com.ruanlopes.stockflow.common.exception.ResourceNotFoundException;
import com.ruanlopes.stockflow.product.dto.ProductCreateRequest;
import com.ruanlopes.stockflow.product.dto.ProductResponse;
import com.ruanlopes.stockflow.product.dto.ProductUpdateRequest;
import com.ruanlopes.stockflow.product.enums.UnitOfMeasure;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.core.PropertyReferenceException;
import org.springframework.data.core.TypeInformation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
@ActiveProfiles("test")
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    @MockitoBean
    private CategoryService categoryService;

    @Test
    public void shouldReturn201WithLocation_whenProductIsCreated() throws Exception {
        ProductResponse response = new ProductResponse(
                1L,
                "ABC123",
                "Smartphone",
                null,
                UnitOfMeasure.UN,
                BigDecimal.valueOf(299.99),
                BigDecimal.ZERO,
                0,
                5,
                true,
                Instant.now(),
                Instant.now(),
                false,
                new CategoryResponse(1L, "Electronics"));


        Mockito.when(productService.create(Mockito.any(ProductCreateRequest.class))).thenReturn(response);


        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "sku": "abc123",
                                    "name": "Smartphone",
                                    "unit": "UN",
                                    "salePrice": 299.99,
                                    "minimumStock": 5,
                                    "categoryId": 1
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string(HttpHeaders.LOCATION, "http://localhost/api/products/1"))
                .andExpect(jsonPath("$.active").value(true))
                .andExpect(jsonPath("$.sku").value("ABC123"));


        Mockito.verify(productService).create(Mockito.any(ProductCreateRequest.class));

    }


    @Test
    public void shouldReturn409_whenSkuAlreadyExists() throws Exception {

        Mockito.when(productService
                        .create(Mockito.any(ProductCreateRequest.class)))
                .thenThrow(new DuplicateResourceException("Product with this SKU already exists"));


        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "sku": "abc123",
                                    "name": "Smartphone",
                                    "unit": "UN",
                                    "salePrice": 299.99,
                                    "minimumStock": 1,
                                    "categoryId": 1
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("DUPLICATE_RESOURCE"));

        Mockito.verify(productService).create(Mockito.any(ProductCreateRequest.class));
    }

    @Test
    public void shouldReturn400_whenJsonBodyIsMalformed() throws Exception {

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "sku": "abc123",
                                    "name": "Smartphone",
                                    "unit": "UN",
                                    "salePrice": 299.99,
                                    "minimumStock": 1,
                                    "categoryId": 1,
                                    "currentStock": 10
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("MALFORMED_REQUEST"));


        Mockito.verify(productService, Mockito.never()).create(Mockito.any(ProductCreateRequest.class));
    }

    @Test
    public void shouldReturn400_whenSkuIsMalformed() throws Exception {

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "sku": "abc123,",
                                    "name": "Smartphone",
                                    "unit": "UN",
                                    "salePrice": 299.99,
                                    "minimumStock": 1,
                                    "categoryId": 1
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.errors[0].field").value("sku"));

        Mockito.verify(productService, Mockito.never()).create(Mockito.any(ProductCreateRequest.class));
    }

    @Test
    public void shouldReturn404_whenCategoryNotExists() throws Exception {

        Mockito.when(productService.create(Mockito.any(ProductCreateRequest.class))).thenThrow(new ResourceNotFoundException(1L));

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                   "sku": "abc123",
                                    "name": "Smartphone",
                                    "unit": "UN",
                                    "salePrice": 299.99,
                                    "minimumStock": 5,
                                     "categoryId": 1
                                 }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"));

    }


    @Test
    public void shouldReturn200_whenProductIsAvailable() throws Exception {

        ProductResponse response = new ProductResponse(
                1L,
                "ABC123",
                "Smartphone",
                null,
                UnitOfMeasure.UN,
                BigDecimal.valueOf(299.99),
                BigDecimal.ZERO,
                0,
                5,
                true,
                Instant.now(),
                Instant.now(),
                false,
                new CategoryResponse(1L, "Electronics"));

        Mockito.when(productService.findById(1L)).thenReturn(response);

        mockMvc.perform(get("/api/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sku").value("ABC123"))
                .andExpect(jsonPath("$.name").value("Smartphone"));

        Mockito.verify(productService).findById(1L);

    }


    @Test
    public void shouldReturn404_whenProductNotExists() throws Exception {

        Mockito.when(productService.findById(1L)).thenThrow(new ResourceNotFoundException(1L));

        mockMvc.perform(get("/api/products/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"));

        Mockito.verify(productService).findById(1L);
    }


    @Test
    public void shouldReturn200_whenUpdateSuccessfully() throws Exception {

        ProductResponse response = new ProductResponse(
                1L,
                "ABC123",
                "Smartphone",
                null,
                UnitOfMeasure.UN,
                BigDecimal.valueOf(299.99),
                BigDecimal.ZERO,
                0,
                5,
                true,
                Instant.now(),
                Instant.now(),
                false,
                new CategoryResponse(1L, "Electronics"));


        Mockito.when(productService.update(Mockito.eq(1L), Mockito.any(ProductUpdateRequest.class))).thenReturn(response);


        mockMvc.perform(put("/api/products/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "Smartphone",
                                    "unit": "UN",
                                    "salePrice": 299.99,
                                    "minimumStock": 5,
                                    "categoryId": 1
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Smartphone"));
    }

    @Test
    public void shouldReturn404_whenProductNotFoundOnUpdate() throws Exception {

        Mockito.when(productService.
                        update(Mockito.eq(1L), Mockito.any(ProductUpdateRequest.class))).
                thenThrow(new ResourceNotFoundException(1L));

        mockMvc.perform(put("/api/products/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "Smartphone",
                                    "unit": "UN",
                                    "salePrice": 299.99,
                                    "minimumStock": 5,
                                    "categoryId": 1
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"));
    }

    @Test
    public void shouldReturn400_whenJsonBodyMalformedOnUpdate() throws Exception {

        mockMvc.perform(put("/api/products/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "sku": "abc123",
                                    "name": "Smartphone",
                                    "unit": "UN",
                                    "salePrice": 299.99,
                                    "minimumStock": 1,
                                    "categoryId": 1
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("MALFORMED_REQUEST"));


        Mockito.verify(productService, Mockito.never()).update(Mockito.eq(1L), Mockito.any(ProductUpdateRequest.class));
    }

    @Test
    public void shouldReturn204_whenProductDeactivateWithSuccess() throws Exception {

        mockMvc.perform(patch("/api/products/1/deactivate"))
                .andExpect(status().isNoContent());

        Mockito.verify(productService).deactivate(1L);
    }

    @Test
    public void shouldReturn404_whenProductNotExistsOnDeactivate() throws Exception {

        Mockito.doThrow(new ResourceNotFoundException(1L)).when(productService).deactivate(1L);

        mockMvc.perform(patch("/api/products/1/deactivate"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"));
    }

    @Test
    public void shouldReturn422_whenCurrentStockDifferentZero() throws Exception {
        Mockito.doThrow(new BusinessRuleException(ErrorCode.PRODUCT_HAS_STOCK, "Business rule violated")).when(productService).deactivate(1L);


        mockMvc.perform(patch("/api/products/1/deactivate"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("PRODUCT_HAS_STOCK"));

    }

    @Test
    public void shouldReturn204_whenActivateWithSuccess() throws Exception {

        mockMvc.perform(patch("/api/products/1/activate"))
                .andExpect(status().isNoContent());

        Mockito.verify(productService).activate(1L);
    }

    @Test
    public void shouldReturn404_whenIdNotExistsOnActivate() throws Exception {

        Mockito.doThrow(new ResourceNotFoundException(1L)).when(productService).activate(1L);

        mockMvc.perform(patch("/api/products/1/activate"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"));
    }

    @Test
    public void shouldReturn200WIthPage_whenListing() throws Exception {
        ProductResponse response = new ProductResponse(
                1L,
                "ABC123",
                "Smartphone",
                null,
                UnitOfMeasure.UN,
                BigDecimal.valueOf(299.99),
                BigDecimal.ZERO,
                0,
                5,
                true,
                Instant.now(),
                Instant.now(),
                false,
                new CategoryResponse(1L, "Electronics"));

        Mockito.when(productService
                        .findAll(Mockito.any(Pageable.class), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any()))
                .thenReturn(new PageImpl<>(List.of(response)));


        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].sku").value("ABC123"))
                .andExpect(jsonPath("$.page.totalElements").value(1));
    }

    @Test
    public void shouldPassFiltersToService_whenListing() throws Exception {
        Page<ProductResponse> page = Page.empty();

        Mockito.when(productService.findAll(
                Mockito.any(Pageable.class),
                Mockito.eq("Smart"),
                Mockito.eq(1L),
                Mockito.eq(true),
                Mockito.eq(true)
        )).thenReturn(page);

        mockMvc.perform(get("/api/products")
                        .param("name", "Smart")
                        .param("categoryId", "1")
                        .param("active", "true")
                        .param("lowStock", "true"))
                .andExpect(status().isOk());

        Mockito.verify(productService).findAll(
                Mockito.any(Pageable.class),
                Mockito.eq("Smart"),
                Mockito.eq(1L),
                Mockito.eq(true),
                Mockito.eq(true)
        );
    }

    @Test
    public void shouldReturnError_whenSalePriceIsZero() throws Exception {

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                        {
                                            "sku": "abc123",
                                            "name": "Smartphone",
                                            "unit": "UN",
                                            "salePrice": 0,
                                            "minimumStock": 1,
                                            "categoryId": 1
                                        }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("salePrice"));

        Mockito.verify(productService, Mockito.never()).create(Mockito.any(ProductCreateRequest.class));
    }

    @Test
    public void shouldReturnError_whenNumbersDecimalsIsInvalid() throws Exception {

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "sku": "abc123",
                                    "name": "Smartphone",
                                    "unit": "UN",
                                    "salePrice": 299.991,
                                    "minimumStock": 1,
                                    "categoryId": 1
                                }"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("salePrice"));

        Mockito.verify(productService, Mockito.never()).create(Mockito.any(ProductCreateRequest.class));
    }

    @Test
    public void shouldReturnError_whenMinimumStockIsNegative() throws Exception {

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "sku": "abc123",
                                    "name": "Smartphone",
                                    "unit": "UN",
                                    "salePrice": 299.99,
                                    "minimumStock": -1,
                                    "categoryId": 1
                                }"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("minimumStock"));

        Mockito.verify(productService, Mockito.never()).create(Mockito.any(ProductCreateRequest.class));
    }

    @Test
    public void shouldReturnError_whenUpdateWithFieldsInvalids() throws Exception {

        mockMvc.perform(put("/api/products/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "Smartphone",
                                    "unit": "UN",
                                    "salePrice": 299.999,
                                    "minimumStock": 1,
                                    "categoryId": 1
                                }"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("salePrice"));

        Mockito.verify(productService, Mockito.never()).update(Mockito.eq(1L), Mockito.any(ProductUpdateRequest.class));

    }

    @Test
    public void shouldReturn400_whenCategoryIdIsInvalid() throws Exception {

        mockMvc.perform(get("/api/products").param("categoryId", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_PARAMETER"));
    }

    @Test
    public void shouldReturn400_whenSortFieldDoesNotExists() throws Exception{

        Mockito.when(productService
                .findAll(Mockito.any(Pageable.class), Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any()))
                .thenThrow(new PropertyReferenceException("foo", TypeInformation.of(Product.class), List.of()));

        mockMvc.perform(get("/api/products")
                .param("sort","foo"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_PARAMETER"));
    }

}