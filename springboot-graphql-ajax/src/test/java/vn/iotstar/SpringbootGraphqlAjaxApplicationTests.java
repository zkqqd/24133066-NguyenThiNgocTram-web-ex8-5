package vn.iotstar;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
class SpringbootGraphqlAjaxApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private JsonNode executeGraphql(String query, Map<String, Object> variables) throws Exception {
        String body = objectMapper.writeValueAsString(Map.of(
                "query", query,
                "variables", variables != null ? variables : Map.of()
        ));

        MvcResult result = mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
        assertThat(root.has("errors")).as("GraphQL errors: " + root).isFalse();
        return root.get("data");
    }

    @Test
    void testThymeleafViewsAndGraphqlApis() throws Exception {
        // 1. Thymeleaf views + GraphiQL
        mockMvc.perform(get("/")).andExpect(status().isOk());
        mockMvc.perform(get("/home")).andExpect(status().isOk());
        mockMvc.perform(get("/categories")).andExpect(status().isOk());
        mockMvc.perform(get("/products")).andExpect(status().isOk());
        mockMvc.perform(get("/graphiql")).andExpect(status().is3xxRedirection());
        mockMvc.perform(get("/graphiql").param("path", "/graphql")).andExpect(status().isOk());

        // 2. Home: productsOrderByPriceAsc (giá từ thấp đến cao)
        JsonNode priceAscData = executeGraphql("""
                query {
                    productsOrderByPriceAsc {
                        productId
                        productName
                        price
                        category { categoryId categoryName }
                    }
                }
                """, null);

        JsonNode priceList = priceAscData.get("productsOrderByPriceAsc");
        assertThat(priceList.size()).isGreaterThanOrEqualTo(5);
        for (int i = 1; i < priceList.size(); i++) {
            double prev = priceList.get(i - 1).get("price").asDouble();
            double curr = priceList.get(i).get("price").asDouble();
            assertThat(prev).isLessThanOrEqualTo(curr);
        }

        // 3. Home: productsByCategory (lấy tất cả product của 01 category)
        JsonNode catsData = executeGraphql("query { categories { categoryId categoryName } }", null);
        String firstCatId = catsData.get("categories").get(0).get("categoryId").asText();

        JsonNode byCatData = executeGraphql("""
                query ($catId: ID!) {
                    productsByCategory(categoryId: $catId) {
                        productId
                        productName
                        category { categoryId }
                    }
                }
                """, Map.of("catId", firstCatId));
        JsonNode byCatList = byCatData.get("productsByCategory");
        assertThat(byCatList.size()).isGreaterThan(0);
        byCatList.forEach(p -> assertThat(p.get("category").get("categoryId").asText()).isEqualTo(firstCatId));

        // 4. CRUD + Search + Pagination cho Category
        JsonNode createdCat = executeGraphql("""
                mutation ($input: CategoryInput!) {
                    createCategory(input: $input) { categoryId categoryName icon }
                }
                """, Map.of("input", Map.of("categoryName", "Tablet", "icon", "bi-tablet")));
        String newCatId = createdCat.get("createCategory").get("categoryId").asText();

        JsonNode catPage = executeGraphql("""
                query ($kw: String, $page: Int, $size: Int) {
                    categoriesPage(keyword: $kw, page: $page, size: $size) {
                        content { categoryId categoryName }
                        totalElements
                        totalPages
                    }
                }
                """, Map.of("kw", "Tab", "page", 0, "size", 5));
        assertThat(catPage.get("categoriesPage").get("totalElements").asInt()).isEqualTo(1);

        JsonNode updatedCat = executeGraphql("""
                mutation ($id: ID!, $input: CategoryInput!) {
                    updateCategory(id: $id, input: $input) { categoryId categoryName }
                }
                """, Map.of("id", newCatId, "input", Map.of("categoryName", "Tablet Pro", "icon", "bi-tablet")));
        assertThat(updatedCat.get("updateCategory").get("categoryName").asText()).isEqualTo("Tablet Pro");

        // 5. CRUD + Search + Pagination cho Product
        JsonNode createdProd = executeGraphql("""
                mutation ($input: ProductInput!) {
                    createProduct(input: $input) { productId productName price }
                }
                """, Map.of("input", Map.of(
                "productName", "iPad Pro M4",
                "price", 28500000.0,
                "quantity", 12,
                "description", "Màn hình Tandem OLED",
                "categoryId", newCatId
        )));
        String newProdId = createdProd.get("createProduct").get("productId").asText();

        JsonNode prodPage = executeGraphql("""
                query ($kw: String, $page: Int, $size: Int) {
                    productsPage(keyword: $kw, page: $page, size: $size, sortBy: "price", sortDir: "asc") {
                        content { productId productName price }
                        totalElements
                    }
                }
                """, Map.of("kw", "iPad", "page", 0, "size", 5));
        assertThat(prodPage.get("productsPage").get("totalElements").asInt()).isEqualTo(1);

        executeGraphql("""
                mutation ($id: ID!, $input: ProductInput!) {
                    updateProduct(id: $id, input: $input) { productId productName price }
                }
                """, Map.of("id", newProdId, "input", Map.of(
                "productName", "iPad Pro M4 13 inch",
                "price", 31000000.0,
                "quantity", 8,
                "description", "Bản 13 inch",
                "categoryId", newCatId
        )));

        // Delete Product & Category
        JsonNode delProd = executeGraphql("mutation ($id: ID!) { deleteProduct(id: $id) }", Map.of("id", newProdId));
        assertThat(delProd.get("deleteProduct").asBoolean()).isTrue();

        JsonNode delCat = executeGraphql("mutation ($id: ID!) { deleteCategory(id: $id) }", Map.of("id", newCatId));
        assertThat(delCat.get("deleteCategory").asBoolean()).isTrue();
    }
}
