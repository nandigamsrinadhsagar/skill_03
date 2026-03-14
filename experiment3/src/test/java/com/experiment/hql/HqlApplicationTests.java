package com.experiment.hql;

import com.experiment.hql.dto.CategoryStats;
import com.experiment.hql.entity.Product;
import com.experiment.hql.repository.ProductRepository;
import com.experiment.hql.service.ProductService;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class HqlApplicationTests {

    @Autowired ProductService    service;
    @Autowired ProductRepository repo;
    @Autowired MockMvc           mockMvc;

    // ── Task 2: data seeded ────────────────────────────────────────

    @Test @Order(1)
    void dataSeeded() {
        assertThat(repo.count()).isGreaterThanOrEqualTo(20);
    }

    // ── Task 3: sort by price ──────────────────────────────────────

    @Test @Order(2)
    void sortByPriceAsc_isSorted() {
        List<Product> products = service.sortByPriceAsc();
        for (int i = 1; i < products.size(); i++) {
            assertThat(products.get(i).getPrice())
                    .isGreaterThanOrEqualTo(products.get(i-1).getPrice());
        }
    }

    @Test @Order(3)
    void sortByPriceDesc_isSorted() {
        List<Product> products = service.sortByPriceDesc();
        for (int i = 1; i < products.size(); i++) {
            assertThat(products.get(i).getPrice())
                    .isLessThanOrEqualTo(products.get(i-1).getPrice());
        }
    }

    // ── Task 4: sort by quantity ───────────────────────────────────

    @Test @Order(4)
    void sortByQuantityAsc_isSorted() {
        List<Product> products = service.sortByQuantityAsc();
        for (int i = 1; i < products.size(); i++) {
            assertThat(products.get(i).getQuantity())
                    .isGreaterThanOrEqualTo(products.get(i-1).getQuantity());
        }
    }

    // ── Task 5: pagination ────────────────────────────────────────

    @Test @Order(5)
    void firstPage_returnsThreeRecords() {
        assertThat(service.getFirstPage()).hasSize(3);
    }

    @Test @Order(6)
    void secondPage_returnsThreeRecords() {
        assertThat(service.getSecondPage()).hasSize(3);
    }

    @Test @Order(7)
    void pagesAreDistinct() {
        List<Product> p1 = service.getFirstPage();
        List<Product> p2 = service.getSecondPage();
        p1.forEach(a -> p2.forEach(b -> assertThat(a.getId()).isNotEqualTo(b.getId())));
    }

    // ── Task 6: aggregates ────────────────────────────────────────

    @Test @Order(8)
    void count_isPositive() {
        assertThat(service.countAll()).isGreaterThan(0);
    }

    @Test @Order(9)
    void minPrice_isPositive() {
        assertThat(service.getMinPrice()).isGreaterThan(0);
    }

    @Test @Order(10)
    void maxPrice_greaterThanMin() {
        assertThat(service.getMaxPrice()).isGreaterThan(service.getMinPrice());
    }

    @Test @Order(11)
    void avgPrice_betweenMinAndMax() {
        double avg = service.getAvgPrice();
        assertThat(avg).isGreaterThanOrEqualTo(service.getMinPrice());
        assertThat(avg).isLessThanOrEqualTo(service.getMaxPrice());
    }

    @Test @Order(12)
    void totalQuantity_isPositive() {
        assertThat(service.getTotalQuantity()).isGreaterThan(0);
    }

    // ── Task 7: GROUP BY + WHERE ──────────────────────────────────

    @Test @Order(13)
    void statsByCategory_hasMultipleCategories() {
        List<CategoryStats> stats = service.getStatsByCategory();
        assertThat(stats).hasSizeGreaterThan(1);
        stats.forEach(s -> {
            assertThat(s.getCategory()).isNotBlank();
            assertThat(s.getProductCount()).isGreaterThan(0);
        });
    }

    @Test @Order(14)
    void filterByPriceRange_returnsCorrectProducts() {
        List<Product> products = service.findByPriceRange(20.0, 100.0);
        products.forEach(p -> {
            assertThat(p.getPrice()).isGreaterThanOrEqualTo(20.0);
            assertThat(p.getPrice()).isLessThanOrEqualTo(100.0);
        });
    }

    // ── Task 8: LIKE ──────────────────────────────────────────────

    @Test @Order(15)
    void likeSearch_byName_returnsMatches() {
        List<Product> results = service.searchByName("pro");
        assertThat(results).isNotEmpty();
        results.forEach(p ->
                assertThat(p.getName().toLowerCase()).contains("pro"));
    }

    @Test @Order(16)
    void likeSearch_startsWith_returnsMatches() {
        List<Product> results = service.findByNameStartsWith("Smart");
        assertThat(results).isNotEmpty();
        results.forEach(p ->
                assertThat(p.getName().toLowerCase()).startsWith("smart"));
    }

    @Test @Order(17)
    void fullTextSearch_returnsResults() {
        assertThat(service.fullTextSearch("pro")).isNotEmpty();
    }

    // ── REST endpoint smoke tests ─────────────────────────────────

    @Test @Order(18)
    void endpoint_sortPrice_returns200() throws Exception {
        mockMvc.perform(get("/products/sort/price?dir=asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.products").isArray());
    }

    @Test @Order(19)
    void endpoint_firstPage_returns200() throws Exception {
        mockMvc.perform(get("/products/page/first"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.products").isArray());
    }

    @Test @Order(20)
    void endpoint_aggregates_returns200() throws Exception {
        mockMvc.perform(get("/products/aggregates"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.results.totalProducts").isNumber());
    }

    @Test @Order(21)
    void endpoint_statsByCategory_returns200() throws Exception {
        mockMvc.perform(get("/products/stats/category"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stats").isArray());
    }

    @Test @Order(22)
    void endpoint_search_returns200() throws Exception {
        mockMvc.perform(get("/products/search?keyword=pro"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.results").isArray());
    }
}
