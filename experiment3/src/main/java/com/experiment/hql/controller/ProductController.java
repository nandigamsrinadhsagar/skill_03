package com.experiment.hql.controller;

import com.experiment.hql.dto.CategoryStats;
import com.experiment.hql.entity.Product;
import com.experiment.hql.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * ProductController – REST API exposing all HQL demo endpoints.
 *
 * ─── Endpoint Map ──────────────────────────────────────────────────
 *
 *  GET  /products                              → all products
 *  POST /products                              → add product
 *
 *  GET  /products/sort/price?dir=asc|desc      → Task 3
 *  GET  /products/sort/quantity?dir=asc|desc   → Task 4
 *  GET  /products/sort/category-price          → Task 4 multi-sort
 *
 *  GET  /products/page?page=1&size=3           → Task 5 (any page)
 *  GET  /products/page/first                   → Task 5 (first 3)
 *  GET  /products/page/second                  → Task 5 (next 3)
 *
 *  GET  /products/aggregates                   → Task 6 summary
 *  GET  /products/aggregates/min               → Task 6 min
 *  GET  /products/aggregates/max               → Task 6 max
 *  GET  /products/aggregates/count             → Task 6 count
 *  GET  /products/aggregates/cheapest          → Task 6
 *  GET  /products/aggregates/most-expensive    → Task 6
 *
 *  GET  /products/stats/category               → Task 7 GROUP BY
 *  GET  /products/filter/price?min=&max=       → Task 7 WHERE range
 *  GET  /products/filter/active?minPrice=      → Task 7 WHERE active
 *  GET  /products/filter/category?name=&minQty → Task 7 WHERE multi
 *
 *  GET  /products/search?keyword=              → Task 8 LIKE (full text)
 *  GET  /products/search/name?keyword=         → Task 8 name LIKE
 *  GET  /products/search/starts?prefix=        → Task 8 starts with
 *  GET  /products/search/ends?suffix=          → Task 8 ends with
 *  GET  /products/search/category?keyword=     → Task 8 category LIKE
 */
@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;

    @Autowired
    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // ─── CRUD ──────────────────────────────────────────────────────

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAll() {
        List<Product> products = productService.getAll();
        return ok("All products", products);
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> add(@RequestBody Product product) {
        Product saved = productService.save(product);
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("message", "Product added successfully");
        r.put("product", saved);
        return ResponseEntity.status(HttpStatus.CREATED).body(r);
    }

    // ─── TASK 3: Sort by price ─────────────────────────────────────

    /**
     * GET /products/sort/price?dir=asc   (default)
     * GET /products/sort/price?dir=desc
     *
     * HQL used:  SELECT p FROM Product p ORDER BY p.price ASC|DESC
     */
    @GetMapping("/sort/price")
    public ResponseEntity<Map<String, Object>> sortByPrice(
            @RequestParam(defaultValue = "asc") String dir) {
        List<Product> products = dir.equalsIgnoreCase("desc")
                ? productService.sortByPriceDesc()
                : productService.sortByPriceAsc();
        return ok("Products sorted by price " + dir.toUpperCase() +
                  " — HQL: SELECT p FROM Product p ORDER BY p.price " + dir.toUpperCase(), products);
    }

    // ─── TASK 4: Sort by quantity ──────────────────────────────────

    /**
     * GET /products/sort/quantity?dir=asc|desc
     *
     * HQL used:  SELECT p FROM Product p ORDER BY p.quantity ASC|DESC
     */
    @GetMapping("/sort/quantity")
    public ResponseEntity<Map<String, Object>> sortByQuantity(
            @RequestParam(defaultValue = "asc") String dir) {
        List<Product> products = dir.equalsIgnoreCase("desc")
                ? productService.sortByQuantityDesc()
                : productService.sortByQuantityAsc();
        return ok("Products sorted by quantity " + dir.toUpperCase() +
                  " — HQL: SELECT p FROM Product p ORDER BY p.quantity " + dir.toUpperCase(), products);
    }

    /**
     * GET /products/sort/category-price
     * Multi-field sort: category ASC, then price ASC within each category.
     */
    @GetMapping("/sort/category-price")
    public ResponseEntity<Map<String, Object>> sortByCategoryThenPrice() {
        return ok("Multi-sort: category ASC then price ASC — HQL: ORDER BY p.category ASC, p.price ASC",
                productService.sortByCategoryThenPrice());
    }

    // ─── TASK 5: Pagination ────────────────────────────────────────

    /**
     * GET /products/page/first
     * Returns records 1–3 (offset=0, size=3).
     * Demonstrates: query.setFirstResult(0); query.setMaxResults(3);
     */
    @GetMapping("/page/first")
    public ResponseEntity<Map<String, Object>> firstPage() {
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("description", "TASK 5 – First 3 records | setFirstResult(0) + setMaxResults(3)");
        r.put("hql",         "SELECT p FROM Product p ORDER BY p.id ASC");
        r.put("offset",      0);
        r.put("pageSize",    3);
        r.put("count",       productService.getFirstPage().size());
        r.put("products",    productService.getFirstPage());
        return ResponseEntity.ok(r);
    }

    /**
     * GET /products/page/second
     * Returns records 4–6 (offset=3, size=3).
     * Demonstrates: query.setFirstResult(3); query.setMaxResults(3);
     */
    @GetMapping("/page/second")
    public ResponseEntity<Map<String, Object>> secondPage() {
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("description", "TASK 5 – Next 3 records | setFirstResult(3) + setMaxResults(3)");
        r.put("hql",         "SELECT p FROM Product p ORDER BY p.id ASC");
        r.put("offset",      3);
        r.put("pageSize",    3);
        r.put("count",       productService.getSecondPage().size());
        r.put("products",    productService.getSecondPage());
        return ResponseEntity.ok(r);
    }

    /**
     * GET /products/page?page=1&size=3
     * Generic pagination: any page number, any page size.
     */
    @GetMapping("/page")
    public ResponseEntity<Map<String, Object>> getPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "3") int size) {
        int offset = (page - 1) * size;
        List<Product> products = productService.getPage("price", "ASC", offset, size);
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("description", "Generic pagination — sorted by price ASC");
        r.put("pageNumber",  page);
        r.put("pageSize",    size);
        r.put("offset",      offset);
        r.put("returned",    products.size());
        r.put("products",    products);
        return ResponseEntity.ok(r);
    }

    // ─── TASK 6: Aggregates ────────────────────────────────────────

    /**
     * GET /products/aggregates
     * Full summary: COUNT, MIN, MAX, AVG, SUM.
     */
    @GetMapping("/aggregates")
    public ResponseEntity<Map<String, Object>> aggregateSummary() {
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("description", "TASK 6 – All HQL aggregate functions");
        r.put("hqlQueries", Map.of(
                "count",        "SELECT COUNT(p) FROM Product p",
                "min",          "SELECT MIN(p.price) FROM Product p",
                "max",          "SELECT MAX(p.price) FROM Product p",
                "avg",          "SELECT AVG(p.price) FROM Product p",
                "totalStock",   "SELECT SUM(p.quantity) FROM Product p"
        ));
        r.put("results", productService.getAggregateSummary());
        return ResponseEntity.ok(r);
    }

    /** GET /products/aggregates/min  – minimum price */
    @GetMapping("/aggregates/min")
    public ResponseEntity<Map<String, Object>> minPrice() {
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("hql",            "SELECT MIN(p.price) FROM Product p");
        r.put("minimumPrice",   productService.getMinPrice());
        r.put("cheapestProduct",productService.getCheapestProduct());
        return ResponseEntity.ok(r);
    }

    /** GET /products/aggregates/max  – maximum price */
    @GetMapping("/aggregates/max")
    public ResponseEntity<Map<String, Object>> maxPrice() {
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("hql",               "SELECT MAX(p.price) FROM Product p");
        r.put("maximumPrice",      productService.getMaxPrice());
        r.put("mostExpensive",     productService.getMostExpensiveProduct());
        return ResponseEntity.ok(r);
    }

    /** GET /products/aggregates/count  – counts */
    @GetMapping("/aggregates/count")
    public ResponseEntity<Map<String, Object>> count() {
        List<Object[]> raw = productService.countByCategory();
        List<Map<String, Object>> byCategory = new ArrayList<>();
        for (Object[] row : raw) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("category", row[0]);
            m.put("count",    row[1]);
            byCategory.add(m);
        }
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("hql_total",      "SELECT COUNT(p) FROM Product p");
        r.put("hql_byCategory", "SELECT p.category, COUNT(p) FROM Product p GROUP BY p.category");
        r.put("totalCount",     productService.countAll());
        r.put("activeCount",    productService.countActive());
        r.put("byCategory",     byCategory);
        return ResponseEntity.ok(r);
    }

    // ─── TASK 7: GROUP BY + WHERE ──────────────────────────────────

    /**
     * GET /products/stats/category
     * GROUP BY category with all aggregates.
     */
    @GetMapping("/stats/category")
    public ResponseEntity<Map<String, Object>> statsByCategory() {
        List<CategoryStats> stats = productService.getStatsByCategory();
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("description", "TASK 7 – GROUP BY category with COUNT, MIN, MAX, AVG, SUM");
        r.put("hql", "SELECT new CategoryStats(p.category, COUNT(p), MIN(p.price), " +
                     "MAX(p.price), AVG(p.price), SUM(p.quantity)) " +
                     "FROM Product p GROUP BY p.category ORDER BY p.category");
        r.put("categories", stats.size());
        r.put("stats", stats);
        return ResponseEntity.ok(r);
    }

    /**
     * GET /products/filter/price?min=100&max=500
     * WHERE price BETWEEN :min AND :max
     */
    @GetMapping("/filter/price")
    public ResponseEntity<Map<String, Object>> filterByPrice(
            @RequestParam(defaultValue = "0")    Double min,
            @RequestParam(defaultValue = "9999") Double max) {
        List<Product> products = productService.findByPriceRange(min, max);
        return ok("TASK 7 – WHERE p.price BETWEEN " + min + " AND " + max, products);
    }

    /**
     * GET /products/filter/active?minPrice=100
     * WHERE active = true AND price > :minPrice
     */
    @GetMapping("/filter/active")
    public ResponseEntity<Map<String, Object>> filterActive(
            @RequestParam(defaultValue = "0") Double minPrice) {
        return ok("TASK 7 – WHERE p.active = true AND p.price > " + minPrice,
                productService.findActiveAbovePrice(minPrice));
    }

    /**
     * GET /products/filter/category?name=Electronics&minQty=5
     */
    @GetMapping("/filter/category")
    public ResponseEntity<Map<String, Object>> filterByCategory(
            @RequestParam String name,
            @RequestParam(defaultValue = "0") Integer minQty) {
        return ok("TASK 7 – WHERE p.category = '" + name + "' AND p.quantity >= " + minQty,
                productService.findByCategoryAndMinQty(name, minQty));
    }

    // ─── TASK 8: LIKE ─────────────────────────────────────────────

    /**
     * GET /products/search?keyword=pro
     * Full-text LIKE across name, category, description.
     */
    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> fullSearch(@RequestParam String keyword) {
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("keyword", keyword);
        r.put("hql", "WHERE LOWER(p.name) LIKE '%:kw%' OR LOWER(p.category) LIKE '%:kw%' OR LOWER(p.description) LIKE '%:kw%'");
        r.put("type", "Full-text search across name, category, description");
        List<Product> results = productService.fullTextSearch(keyword);
        r.put("count",   results.size());
        r.put("results", results);
        return ResponseEntity.ok(r);
    }

    /**
     * GET /products/search/name?keyword=laptop
     * LIKE on product name only.
     */
    @GetMapping("/search/name")
    public ResponseEntity<Map<String, Object>> searchByName(@RequestParam String keyword) {
        return likeResult("LOWER(p.name) LIKE LOWER('%'||:keyword||'%')", keyword, productService.searchByName(keyword));
    }

    /**
     * GET /products/search/starts?prefix=Smart
     * Starts-with LIKE on name.
     */
    @GetMapping("/search/starts")
    public ResponseEntity<Map<String, Object>> startsWith(@RequestParam String prefix) {
        return likeResult("LOWER(p.name) LIKE LOWER(:prefix||'%')", prefix, productService.findByNameStartsWith(prefix));
    }

    /**
     * GET /products/search/ends?suffix=Pro
     * Ends-with LIKE on name.
     */
    @GetMapping("/search/ends")
    public ResponseEntity<Map<String, Object>> endsWith(@RequestParam String suffix) {
        return likeResult("LOWER(p.name) LIKE LOWER('%'||:suffix)", suffix, productService.findByNameEndsWith(suffix));
    }

    /**
     * GET /products/search/category?keyword=tech
     * LIKE on category name.
     */
    @GetMapping("/search/category")
    public ResponseEntity<Map<String, Object>> searchByCategory(@RequestParam String keyword) {
        return likeResult("LOWER(p.category) LIKE LOWER('%'||:keyword||'%')", keyword, productService.searchByCategory(keyword));
    }

    // ─── Helpers ───────────────────────────────────────────────────

    private ResponseEntity<Map<String, Object>> ok(String message, List<Product> products) {
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("message", message);
        r.put("count",   products.size());
        r.put("products",products);
        return ResponseEntity.ok(r);
    }

    private ResponseEntity<Map<String, Object>> likeResult(String hqlPattern, String value, List<Product> results) {
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("hql",    "SELECT p FROM Product p WHERE " + hqlPattern);
        r.put("value",  value);
        r.put("count",  results.size());
        r.put("results",results);
        return ResponseEntity.ok(r);
    }
}
