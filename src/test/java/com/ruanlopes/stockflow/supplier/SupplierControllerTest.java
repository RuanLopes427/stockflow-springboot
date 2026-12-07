package com.ruanlopes.stockflow.supplier;

import com.ruanlopes.stockflow.common.exception.DuplicateResourceException;
import com.ruanlopes.stockflow.common.exception.ResourceNotFoundException;
import com.ruanlopes.stockflow.supplier.dto.SupplierCreateRequest;
import com.ruanlopes.stockflow.supplier.dto.SupplierResponse;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@WebMvcTest(SupplierController.class)
@ActiveProfiles("test")
class SupplierControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SupplierService supplierService;

    @Test
    public void shouldReturn201WithLocation_whenSupplierIsCreated() throws Exception{
        SupplierResponse supplierResponse = new SupplierResponse(
                1L,
                "Drinks supplier LTDA",
                "61347895000120",
                "drink@gmail.com",
                "999999999",
                true,
                Instant.now()
        );

        Mockito.when(supplierService.create(Mockito.any(SupplierCreateRequest.class))).thenReturn(supplierResponse);

        mockMvc.perform(post("/api/suppliers")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                            {
                                "name": "Drinks supplier LTDA",
                                "cnpj": "61347895000120",
                                "email": "drink@gmail.com",
                                "phone": "999999999"
                            }
                        """))
                .andExpect(status().isCreated())
                .andExpect(header().string(HttpHeaders.LOCATION, "http://localhost/api/suppliers/1"))
                .andExpect(jsonPath("$.cnpj").value("61347895000120"))
                .andExpect(jsonPath("$.active").value(true));

    }

    @Test
    public void shouldReturn400_whenCnpjIsInvalid() throws Exception{

        mockMvc.perform(post("/api/suppliers")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                           {
                                "name": "Drinks supplier LTDA",
                                "cnpj": "6134789500012c",
                                "email": "drink@gmail.com",
                                "phone": "999999999"
                            }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("cnpj"))
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));

        Mockito.verify(supplierService, Mockito.never()).create(Mockito.any(SupplierCreateRequest.class));
    }

    @Test
    public void shouldReturn400_whenCnpjIsSentOnUpdate() throws Exception{

        mockMvc.perform(put("/api/suppliers/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                          {
                                "name": "Drinks supplier LTDA",
                                "cnpj": "61347895000120",
                                "email": "drink@gmail.com",
                                "phone": "999999999"
                            }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("MALFORMED_REQUEST"));
    }

    @Test
    public void shouldReturn409_whenCnpjAlreadyExists() throws  Exception{

        Mockito.when(supplierService.create(Mockito.any(SupplierCreateRequest.class)))
                .thenThrow(new DuplicateResourceException("Conflict error"));

        mockMvc.perform(post("/api/suppliers")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                                "name": "Drinks supplier LTDA",
                                "cnpj": "61347895000120",
                                "email": "drink@gmail.com",
                                "phone": "999999999"
                        }
                        """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("DUPLICATE_RESOURCE"));

    }

    @Test
    public void shouldReturn404_whenSupplierDoesNotExists() throws Exception{

        Mockito.when(supplierService.findById(99L)).thenThrow(new ResourceNotFoundException(99L));

        mockMvc.perform(get("/api/suppliers/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"));
        }

    @Test
    public void shouldReturn204_whenSupplierIsDeactivated() throws Exception{

        mockMvc.perform(patch("/api/suppliers/1/deactivate"))
                .andExpect(status().isNoContent());

        Mockito.verify(supplierService).deactivate(1L);
    }

    @Test
    public void shouldReturn404_whenDeactivatingUnknownSupplier() throws Exception{

        Mockito.doThrow(new ResourceNotFoundException(99L)).when(supplierService).deactivate(99L);

        mockMvc.perform(patch("/api/suppliers/99/deactivate"))
                .andExpect(status().isNotFound());
    }

    @Test
    public void shouldReturn204_whenSupplierIsActivated() throws Exception{

        mockMvc.perform(patch("/api/suppliers/1/activate"))
                .andExpect(status().isNoContent());

        Mockito.verify(supplierService).activate(1L);
    }

    @Test
    public void shouldReturn404_whenActivatingUnknownSupplier() throws Exception{
        Mockito.doThrow(new ResourceNotFoundException(99L)).when(supplierService).activate( 99L);

        mockMvc.perform(patch("/api/suppliers/99/activate"))
                .andExpect(status().isNotFound());
    }

    @Test
    public void shouldReturn405_whenDeletingSupplier() throws Exception{

        mockMvc.perform(delete("/api/suppliers/1"))
                .andExpect(status().isMethodNotAllowed());
    }

}
