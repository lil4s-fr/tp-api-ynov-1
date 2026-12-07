package fr.ynov.catalogue.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ProduitControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void returnsNotFoundForUnknownProduct() throws Exception {
        mockMvc.perform(get("/api/produits/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void rejectsInvalidProductRequest() throws Exception {
        mockMvc.perform(post("/api/produits")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nomProduit": "",
                                  "reference": "",
                                  "prixUnitaire": -1,
                                  "prixAchat": 1,
                                  "stock": -2,
                                  "categorie": "",
                                  "statut": "EN_VENTE"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void returnsStructuredErrorForMalformedJson() throws Exception {
        mockMvc.perform(post("/api/produits")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Requête invalide"));
    }

    @Test
    void createsProductWithCreatedStatusAndLocation() throws Exception {
        mockMvc.perform(post("/api/produits")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nomProduit": "Produit de test",
                                  "reference": "TEST-API-001",
                                  "prixUnitaire": 12.50,
                                  "prixAchat": 5.25,
                                  "stock": 4,
                                  "categorie": "tests",
                                  "statut": "EN_VENTE"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", org.hamcrest.Matchers.startsWith("/api/produits/")))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.prixUnitaire").value(12.50));
    }

    @Test
    void filtersProductsAndReturnsAPage() throws Exception {
        mockMvc.perform(get("/api/produits")
                        .param("categorie", "peripheriques")
                        .param("motCle", "Clavier")
                        .param("page", "0")
                        .param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.page.totalElements").value(1));
    }

    @Test
    void stockDecrementIsNotAvailableThroughGet() throws Exception {
        mockMvc.perform(get("/api/produits/1/decrementer-stock").param("quantite", "1"))
                .andExpect(status().isMethodNotAllowed());
    }

    @Test
    void rejectsStockDecrementWhenQuantityExceedsAvailableStock() throws Exception {
        mockMvc.perform(post("/api/produits/1/decrementer-stock")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantite\":1000000}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void rejectsNonPositiveStockDecrementQuantity() throws Exception {
        mockMvc.perform(post("/api/produits/1/decrementer-stock")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantite\":0}"))
                .andExpect(status().isBadRequest());
    }
}
