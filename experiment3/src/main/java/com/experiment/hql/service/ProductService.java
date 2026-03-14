package com.experiment.hql.service;

import com.experiment.hql.dto.CategoryStats;
import com.experiment.hql.entity.Product;
import com.experiment.hql.repository.ProductRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * ProductService – service layer exposing all HQL query capabilities.
 *
 * Pagination (Task 5) is handled here via EntityManager, which provides
 * the native Hibernate setFirstResult() / setMaxResults() API.
 */
@Service
public class ProductService {

    private final ProductRepository productRepository;

    /**
     * EntityManager gives direct Hibernate access for:
     *   - setFirstResult(offset)  → OFFSET N rows
     *   - setMaxResults(limit)    → LIMIT N rows
     * This is the classic HQL pagination approach.
     */
    @PersistenceContext
    private EntityManager entityManager;

    @Autowired
    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // ─── CRUD ──────────────────────────────────────────────────────

    public Product save(Product p)            { return productRepository.save(p); }
    public List<Product> getAll()             { return productRepository.findAll(); }
    public Optional<Product> getById(Long id) { return productRepository.findById(id); }

    // ─── TASK 3: Sort by price ─────────────────────────────────────

    public List<Product> sortByPriceAsc()     { return productRepository.findAllSortedByPriceAsc();  }
    public List<Product> sortByPriceDesc()    { return productRepository.findAllSortedByPriceDesc(); }

    // ─── TASK 4: Sort by quantity ──────────────────────────────────

    public List<Product> sortByQuantityAsc()  { return productRepository.findAllSortedByQuantityAsc();  }
    public List<Product> sortByQuantityDesc() { return productRepository.findAllSortedByQuantityDesc(); }
    public List<Product> sortByCategoryThenPrice() { return productRepository.findAllSortedByCategoryThenPrice(); }

    // ─── TASK 5: Pagination ────────────────────────────────────────

    /**
     * Generic HQL pagination using EntityManager.
     *
     * setFirstResult(offset)  → skip the first `offset` rows  (like SQL OFFSET)
     * setMaxResults(pageSize) → return at most `pageSize` rows (like SQL LIMIT)
     *
     * Page 1 (first 3):  getPage("price", "ASC", 0, 3)
     * Page 2 (next  3):  getPage("price", "ASC", 3, 3)
     */
    public List<Product> getPage(String sortField, String direction, int offset, int pageSize) {
        String hql = "SELECT p FROM Product p ORDER BY p." + sortField + " " + direction;
        TypedQuery<Product> query = entityManager.createQuery(hql, Product.class);
        query.setFirstResult(offset);    // ← Task 5: first N records start position
        query.setMaxResults(pageSize);   // ← Task 5: page size
        return query.getResultList();
    }

    /** First 3 records (page 1, offset=0, size=3). */
    public List<Product> getFirstPage()  { return getPage("id", "ASC", 0, 3); }

    /** Next 3 records (page 2, offset=3, size=3). */
    public List<Product> getSecondPage() { return getPage("id", "ASC", 3, 3); }

    /** Price-sorted pagination. */
    public List<Product> getPageSortedByPrice(int pageNumber, int pageSize) {
        int offset = (pageNumber - 1) * pageSize;
        return getPage("price", "ASC", offset, pageSize);
    }

    // ─── TASK 6: Aggregates ────────────────────────────────────────

    public Long   countAll()          { return productRepository.countAllProducts(); }
    public Long   countActive()       { return productRepository.countActiveProducts(); }
    public Double getMinPrice()       { return productRepository.findMinPrice(); }
    public Double getMaxPrice()       { return productRepository.findMaxPrice(); }
    public Double getAvgPrice()       { return productRepository.findAvgPrice(); }
    public Long   getTotalQuantity()  { return productRepository.findTotalQuantity(); }

    public Double getMinPriceByCategory(String category) { return productRepository.findMinPriceByCategory(category); }
    public Double getMaxPriceByCategory(String category) { return productRepository.findMaxPriceByCategory(category); }
    public List<Product> getCheapestProduct()     { return productRepository.findCheapestProduct(); }
    public List<Product> getMostExpensiveProduct(){ return productRepository.findMostExpensiveProduct(); }

    /** Full aggregate summary map. */
    public Map<String, Object> getAggregateSummary() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("totalProducts",  countAll());
        m.put("activeProducts", countActive());
        m.put("minPrice",       getMinPrice());
        m.put("maxPrice",       getMaxPrice());
        m.put("avgPrice",       getAvgPrice());
        m.put("totalStock",     getTotalQuantity());
        return m;
    }

    // ─── TASK 7: GROUP BY + WHERE ──────────────────────────────────

    public List<CategoryStats>  getStatsByCategory()              { return productRepository.getStatsByCategory(); }
    public List<Object[]>       getCategoriesWithMultipleProducts(){ return productRepository.getCategoriesWithMultipleProducts(); }
    public List<Product>        findByPriceRange(Double min, Double max) { return productRepository.findByPriceRange(min, max); }
    public List<Product>        findActiveAbovePrice(Double price)        { return productRepository.findActiveAbovePrice(price); }
    public List<Product>        findByCategoryAndMinQty(String cat, Integer qty) { return productRepository.findByCategoryAndMinQuantity(cat, qty); }
    public List<Product>        findByCategories(List<String> categories)        { return productRepository.findByCategories(categories); }

    // ─── TASK 8: LIKE ─────────────────────────────────────────────

    public List<Product> searchByName(String keyword)        { return productRepository.searchByNameLike(keyword); }
    public List<Product> findByNameStartsWith(String prefix) { return productRepository.findByNameStartsWith(prefix); }
    public List<Product> findByNameEndsWith(String suffix)   { return productRepository.findByNameEndsWith(suffix); }
    public List<Product> searchByCategory(String keyword)    { return productRepository.searchByCategoryLike(keyword); }
    public List<Product> searchByDescription(String keyword) { return productRepository.searchByDescriptionLike(keyword); }
    public List<Product> fullTextSearch(String keyword)      { return productRepository.fullTextSearch(keyword); }

    // ─── Count by category (raw) ───────────────────────────────────

    public List<Object[]> countByCategory() { return productRepository.countByCategory(); }
}
