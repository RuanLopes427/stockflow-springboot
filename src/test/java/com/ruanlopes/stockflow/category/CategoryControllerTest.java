package com.ruanlopes.stockflow.category;

import com.ruanlopes.stockflow.category.dto.CategoryRequest;
import com.ruanlopes.stockflow.category.dto.CategoryResponse;
import com.ruanlopes.stockflow.common.exception.BusinessRuleException;
import com.ruanlopes.stockflow.common.exception.DuplicateResourceException;
import com.ruanlopes.stockflow.common.exception.ErrorCode;
import com.ruanlopes.stockflow.common.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@WebMvcTest(CategoryController.class)
@ActiveProfiles("test")
class CategoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CategoryService categoryService;

    @Test
    public void shouldReturn201WithLocation_whenCategoryIsCreated() throws Exception {

        CategoryResponse categoryResponse = new CategoryResponse(1L, "Drink");

        Mockito.when(categoryService.create(Mockito.any(CategoryRequest.class))).thenReturn(categoryResponse);

        mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "Drink"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string(HttpHeaders.LOCATION, "http://localhost/api/categories/1"))
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Drink"));

    }

    @Test
    public void shouldReturn400_whenNameIsBlank() throws Exception {

        mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": ""
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors").isNotEmpty())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));

        Mockito.verify(categoryService, Mockito.never()).create(Mockito.any(CategoryRequest.class));
    }


    @Test
    public void shouldReturn409_whenNameAlreadyExists() throws Exception {

        Mockito.when(categoryService.create(Mockito.any(CategoryRequest.class))).thenThrow(new DuplicateResourceException("Resource already exists"));

        mockMvc.perform(post("/api/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                    {
                                    "name": "Drink"
                                    }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").isNotEmpty())
                .andExpect(jsonPath("$.code").value("DUPLICATE_RESOURCE"));
    }

    @Test
    public void shouldReturn404_whenCategoryDoesNotExist() throws Exception {

        Mockito.when(categoryService.findById(99L)).thenThrow(new ResourceNotFoundException(99L));

        mockMvc.perform(get("/api/categories/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"));

    }

    @Test
    public void shouldReturn204_whenCategoryIsDeleted() throws Exception {

        mockMvc.perform(delete("/api/categories/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    public void shouldReturn422_whenTryDeleteCategoryWithProduct() throws Exception{

        Mockito.doThrow(
                new BusinessRuleException(ErrorCode.CATEGORY_HAS_PRODUCTS, "Category with products cannot be deleted"))
                .when(categoryService).delete(1L);

        mockMvc.perform(delete("/api/categories/1"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("CATEGORY_HAS_PRODUCTS"));

    }

    @Test
    public void shouldReturn400_whenBodyMalformed() throws  Exception{
        mockMvc.perform(post("/api/categories")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                {
                    "name": "Drink",
                    "data": "02/10/2019"
                }
                """))
                .andExpect(jsonPath("$.code").value("MALFORMED_REQUEST"))
                .andExpect(status().isBadRequest());
    }
}