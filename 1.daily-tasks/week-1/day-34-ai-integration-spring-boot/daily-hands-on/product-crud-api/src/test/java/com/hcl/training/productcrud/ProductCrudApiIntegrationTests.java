package com.hcl.training.productcrud;

import com.hcl.training.productcrud.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class ProductCrudApiIntegrationTests {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private ProductRepository productRepository;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
        productRepository.deleteAll();
    }

    @Test
    void crudOperationsAndLocationHeader() throws Exception {
        MvcResult createResult = mvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validProduct("Keyboard", 25.50, 10)))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.name").value("Keyboard"))
                .andReturn();

        String location = createResult.getResponse().getHeader("Location");
        String id = location.substring(location.lastIndexOf('/') + 1);

        mvc.perform(get(location))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(Integer.parseInt(id)));

        mvc.perform(put("/api/products/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validProduct("Updated Keyboard", 30.00, 8)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Keyboard"));

        mvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Updated Keyboard"));

        mvc.perform(delete("/api/products/" + id))
                .andExpect(status().isNoContent());
    }

    @Test
    void paginatedRetrievalReturnsStablePageResponse() throws Exception {
        createProduct("Alpha", 10.00, 1);
        createProduct("Beta", 20.00, 2);
        createProduct("Gamma", 30.00, 3);

        mvc.perform(get("/api/products?page=0&size=2&sort=name,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(2));
    }

    @Test
    void paginationDefaultsAreApplied() throws Exception {
        mvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(10));
    }

    @Test
    void invalidPaginationParametersReturnBadRequest() throws Exception {
        mvc.perform(get("/api/products?page=-1")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/products?size=0")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/products?size=101")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/products?sort=unknown,asc")).andExpect(status().isBadRequest());
    }

    @Test
    void blankNameReturnsBadRequest() throws Exception {
        mvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validProduct("   ", 10.00, 1)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void oversizedNameReturnsBadRequest() throws Exception {
        mvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validProduct("n".repeat(256), 10.00, 1)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void oversizedDescriptionReturnsBadRequest() throws Exception {
        String json = "{\"name\":\"A\",\"description\":\"" + "d".repeat(2001)
                + "\",\"price\":10.00,\"quantity\":1}";
        mvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void negativePriceReturnsBadRequest() throws Exception {
        mvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validProduct("A", -1.00, 1)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void excessivePricePrecisionReturnsBadRequest() throws Exception {
        String json = "{\"name\":\"A\",\"description\":\"D\",\"price\":123456789012345678.12,\"quantity\":1}";
        mvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void negativeQuantityReturnsBadRequest() throws Exception {
        mvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validProduct("A", 10.00, -1)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void invalidIdsReturnBadRequest() throws Exception {
        mvc.perform(get("/api/products/0")).andExpect(status().isBadRequest());
        mvc.perform(put("/api/products/0")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validProduct("A", 10.00, 1)))
                .andExpect(status().isBadRequest());
        mvc.perform(delete("/api/products/-1")).andExpect(status().isBadRequest());
    }

    @Test
    void nonexistentProductsReturnNotFound() throws Exception {
        mvc.perform(get("/api/products/999999")).andExpect(status().isNotFound());
        mvc.perform(put("/api/products/999999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validProduct("A", 10.00, 1)))
                .andExpect(status().isNotFound());
        mvc.perform(delete("/api/products/999999")).andExpect(status().isNotFound());
    }

    private void createProduct(String name, double price, int quantity) throws Exception {
        mvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validProduct(name, price, quantity)))
                .andExpect(status().isCreated());
    }

    private String validProduct(String name, double price, int quantity) {
        return "{\"name\":\"" + name + "\",\"description\":\"Test description\",\"price\":"
                + price + ",\"quantity\":" + quantity + "}";
    }
}
