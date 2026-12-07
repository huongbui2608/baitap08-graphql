package vn.iotstar;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("h2")
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:test_graphql_db;MODE=MSSQLServer;DB_CLOSE_DELAY=-1"
})
class Baitap08GraphqlApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private JsonNode executeGraphQL(String query, Map<String, Object> variables) throws Exception {
        Map<String, Object> body = Map.of(
                "query", query,
                "variables", variables == null ? Map.of() : variables
        );
        MvcResult result = mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
        assertThat(root.path("errors").isMissingNode() || root.path("errors").isEmpty())
                .as("GraphQL errors: " + root.toPrettyString())
                .isTrue();
        return root.path("data");
    }

    @Test
    void testThymeleafViewsAndGraphiql() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("homeProductGrid")));

        mockMvc.perform(get("/admin/categories"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("categoryTableBody")));

        mockMvc.perform(get("/admin/products"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("productTableBody")));

        mockMvc.perform(get("/graphiql"))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(get("/graphiql").param("path", "/graphql"))
                .andExpect(status().isOk());
    }

    @Test
    void testHomeQueriesPriceAscAndByCategory() throws Exception {
        // 1. All products sorted by price ASC
        JsonNode dataAsc = executeGraphQL("""
                query {
                    productsSortedByPriceAsc {
                        productId
                        productName
                        price
                        category { categoryId categoryName }
                    }
                }
                """, null);

        JsonNode list = dataAsc.path("productsSortedByPriceAsc");
        assertThat(list.size()).isGreaterThanOrEqualTo(10);
        double prev = -1;
        for (JsonNode item : list) {
            double price = item.path("price").asDouble();
            assertThat(price).isGreaterThanOrEqualTo(prev);
            prev = price;
        }

        // 2. Products by 1 specific category
        long firstCatId = list.get(0).path("category").path("categoryId").asLong();
        JsonNode dataByCat = executeGraphQL("""
                query($catId: ID!) {
                    productsByCategory(categoryId: $catId) {
                        productId
                        productName
                        price
                        category { categoryId categoryName }
                    }
                }
                """, Map.of("catId", firstCatId));

        JsonNode catProducts = dataByCat.path("productsByCategory");
        assertThat(catProducts.size()).isGreaterThanOrEqualTo(1);
        for (JsonNode item : catProducts) {
            assertThat(item.path("category").path("categoryId").asLong()).isEqualTo(firstCatId);
        }
    }

    @Test
    void testCrudAndSearchPaginationForCategoryAndProduct() throws Exception {
        // 1. Search categories paginated
        JsonNode catPage = executeGraphQL("""
                query {
                    searchCategories(page: 0, size: 3) {
                        content { categoryId categoryName }
                        page
                        size
                        totalElements
                        totalPages
                    }
                }
                """, null).path("searchCategories");
        assertThat(catPage.path("content").size()).isEqualTo(3);
        assertThat(catPage.path("totalElements").asLong()).isGreaterThanOrEqualTo(6);

        // 2. Create -> Update Category
        JsonNode createdCat = executeGraphQL("""
                mutation($input: CategoryInput!) {
                    createCategory(input: $input) {
                        categoryId
                        categoryName
                        icon
                    }
                }
                """, Map.of("input", Map.of("categoryName", "Máy ảnh GraphQL", "icon", "fa-camera")))
                .path("createCategory");
        long catId = createdCat.path("categoryId").asLong();
        assertThat(createdCat.path("categoryName").asText()).isEqualTo("Máy ảnh GraphQL");

        JsonNode updatedCat = executeGraphQL("""
                mutation($id: ID!, $input: CategoryInput!) {
                    updateCategory(id: $id, input: $input) {
                        categoryId
                        categoryName
                    }
                }
                """, Map.of("id", catId, "input", Map.of("categoryName", "Máy ảnh Updated", "icon", "fa-camera")))
                .path("updateCategory");
        assertThat(updatedCat.path("categoryName").asText()).isEqualTo("Máy ảnh Updated");

        // 3. Create -> Search Paginated -> Update -> Delete Product
        JsonNode createdProd = executeGraphQL("""
                mutation($input: ProductInput!) {
                    createProduct(input: $input) {
                        productId
                        productName
                        price
                        category { categoryId }
                    }
                }
                """, Map.of("input", Map.of(
                "productName", "Sony Alpha A7 IV",
                "quantity", 5,
                "price", 52990000,
                "discount", 2.0,
                "description", "Máy ảnh Full-frame Mirrorless",
                "status", 1,
                "categoryId", catId
        ))).path("createProduct");
        long prodId = createdProd.path("productId").asLong();
        assertThat(createdProd.path("productName").asText()).isEqualTo("Sony Alpha A7 IV");

        JsonNode prodSearch = executeGraphQL("""
                query($kw: String, $catId: ID) {
                    searchProducts(keyword: $kw, categoryId: $catId, page: 0, size: 5, sortBy: "price", sortDir: "asc") {
                        content { productId productName price }
                        totalElements
                    }
                }
                """, Map.of("kw", "Sony Alpha", "catId", catId)).path("searchProducts");
        assertThat(prodSearch.path("totalElements").asLong()).isEqualTo(1);

        JsonNode updatedProd = executeGraphQL("""
                mutation($id: ID!, $input: ProductInput!) {
                    updateProduct(id: $id, input: $input) {
                        productId
                        productName
                        price
                    }
                }
                """, Map.of("id", prodId, "input", Map.of(
                "productName", "Sony Alpha A7 IV Kit",
                "quantity", 7,
                "price", 55990000,
                "discount", 5.0,
                "description", "Máy ảnh kèm ống kính 28-70mm",
                "status", 1,
                "categoryId", catId
        ))).path("updateProduct");
        assertThat(updatedProd.path("price").asDouble()).isEqualTo(55990000.0);

        boolean deletedProd = executeGraphQL("""
                mutation($id: ID!) { deleteProduct(id: $id) }
                """, Map.of("id", prodId)).path("deleteProduct").asBoolean();
        assertThat(deletedProd).isTrue();

        boolean deletedCat = executeGraphQL("""
                mutation($id: ID!) { deleteCategory(id: $id) }
                """, Map.of("id", catId)).path("deleteCategory").asBoolean();
        assertThat(deletedCat).isTrue();
    }
}
