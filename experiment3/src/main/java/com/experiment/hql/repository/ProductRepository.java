package com.experiment.hql.repository;

import com.experiment.hql.dto.CategoryStats;
import com.experiment.hql.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * ╔══════════════════════════════════════════════════════════════════╗
 * ║  ProductRepository – All HQL queries for Experiment 3           ║
 * ╠══════════════════════════════════════════════════════════════════╣
 * ║  HQL vs SQL:                                                     ║
 * ║  • HQL works on ENTITY CLASSES and FIELDS (not tables/columns)  ║
 * ║  • "FROM Product p" → Hibernate maps this to "FROM products"    ║
 * ║  • "p.price"        → Hibernate maps this to "price" column     ║
 * ║  • Database-independent – same HQL works on H2, MySQL, Postgres ║
 * ╚══════════════════════════════════════════════════════════════════╝
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    // ═══════════════════════════════════════════════════════════════
    //  TASK 3 – Sort products by price
    // ═══════════════════════════════════════════════════════════════

    /**
     * HQL: Sort all products by price ASCENDING.
     * ORDER BY on an entity field name (not a column name).
     */
    @Query("SELECT p FROM Product p ORDER BY p.price ASC")
    List<Product> findAllSortedByPriceAsc();

    /**
     * HQL: Sort all products by price DESCENDING.
     */
    @Query("SELECT p FROM Product p ORDER BY p.price DESC")
    List<Product> findAllSortedByPriceDesc();

    // ═══════════════════════════════════════════════════════════════
    //  TASK 4 – Sort products by quantity
    // ═══════════════════════════════════════════════════════════════

    /**
     * HQL: Sort by quantity ASCENDING.
     */
    @Query("SELECT p FROM Product p ORDER BY p.quantity ASC")
    List<Product> findAllSortedByQuantityAsc();

    /**
     * HQL: Sort by quantity DESCENDING.
     */
    @Query("SELECT p FROM Product p ORDER BY p.quantity DESC")
    List<Product> findAllSortedByQuantityDesc();

    /**
     * HQL: Sort by multiple fields – category first, then price.
     */
    @Query("SELECT p FROM Product p ORDER BY p.category ASC, p.price ASC")
    List<Product> findAllSortedByCategoryThenPrice();

    // ═══════════════════════════════════════════════════════════════
    //  TASK 5 – Pagination using setFirstResult / setMaxResults
    //  (Pagination is applied in the Service layer via @Query + Pageable,
    //   or directly via EntityManager — both approaches are shown)
    // ═══════════════════════════════════════════════════════════════

    /**
     * HQL with pagination support (Spring Data applies LIMIT/OFFSET).
     * Usage: pass a Pageable object from the service layer.
     * This base query is used with Spring Data's Pageable parameter.
     */
    @Query("SELECT p FROM Product p ORDER BY p.id ASC")
    List<Product> findAllOrderById();

    // ═══════════════════════════════════════════════════════════════
    //  TASK 6a – COUNT aggregate
    // ═══════════════════════════════════════════════════════════════

    /**
     * HQL: COUNT – total number of products.
     * SELECT COUNT(p) counts entity instances, not rows (same result).
     */
    @Query("SELECT COUNT(p) FROM Product p")
    Long countAllProducts();

    /**
     * HQL: COUNT with WHERE – count only active products.
     */
    @Query("SELECT COUNT(p) FROM Product p WHERE p.active = true")
    Long countActiveProducts();

    /**
     * HQL: COUNT per category.
     */
    @Query("SELECT p.category, COUNT(p) FROM Product p GROUP BY p.category")
    List<Object[]> countByCategory();

    // ═══════════════════════════════════════════════════════════════
    //  TASK 6b – MIN aggregate
    // ═══════════════════════════════════════════════════════════════

    /**
     * HQL: MIN price across all products.
     */
    @Query("SELECT MIN(p.price) FROM Product p")
    Double findMinPrice();

    /**
     * HQL: MIN price in a specific category.
     */
    @Query("SELECT MIN(p.price) FROM Product p WHERE p.category = :category")
    Double findMinPriceByCategory(@Param("category") String category);

    /**
     * HQL: Product with the minimum price.
     */
    @Query("SELECT p FROM Product p WHERE p.price = (SELECT MIN(p2.price) FROM Product p2)")
    List<Product> findCheapestProduct();

    // ═══════════════════════════════════════════════════════════════
    //  TASK 6c – MAX aggregate
    // ═══════════════════════════════════════════════════════════════

    /**
     * HQL: MAX price across all products.
     */
    @Query("SELECT MAX(p.price) FROM Product p")
    Double findMaxPrice();

    /**
     * HQL: MAX price in a specific category.
     */
    @Query("SELECT MAX(p.price) FROM Product p WHERE p.category = :category")
    Double findMaxPriceByCategory(@Param("category") String category);

    /**
     * HQL: Product with the maximum price.
     */
    @Query("SELECT p FROM Product p WHERE p.price = (SELECT MAX(p2.price) FROM Product p2)")
    List<Product> findMostExpensiveProduct();

    // ═══════════════════════════════════════════════════════════════
    //  Additional Aggregates – AVG and SUM
    // ═══════════════════════════════════════════════════════════════

    /**
     * HQL: AVG price across all products.
     */
    @Query("SELECT AVG(p.price) FROM Product p")
    Double findAvgPrice();

    /**
     * HQL: SUM of all quantities (total stock).
     */
    @Query("SELECT SUM(p.quantity) FROM Product p")
    Long findTotalQuantity();

    // ═══════════════════════════════════════════════════════════════
    //  TASK 7 – GROUP BY and WHERE clauses
    // ═══════════════════════════════════════════════════════════════

    /**
     * HQL: GROUP BY category with all aggregate functions.
     * Returns: category, count, min price, max price, avg price, total qty.
     * Result is mapped to CategoryStats DTO constructor.
     */
    @Query("SELECT new com.experiment.hql.dto.CategoryStats(" +
           "  p.category, COUNT(p), MIN(p.price), MAX(p.price), AVG(p.price), SUM(p.quantity)" +
           ") FROM Product p GROUP BY p.category ORDER BY p.category ASC")
    List<CategoryStats> getStatsByCategory();

    /**
     * HQL: GROUP BY category with HAVING clause (categories with > 1 product).
     */
    @Query("SELECT p.category, COUNT(p) FROM Product p " +
           "GROUP BY p.category HAVING COUNT(p) > 1 ORDER BY COUNT(p) DESC")
    List<Object[]> getCategoriesWithMultipleProducts();

    /**
     * HQL: WHERE – filter by price range.
     */
    @Query("SELECT p FROM Product p WHERE p.price BETWEEN :minPrice AND :maxPrice ORDER BY p.price ASC")
    List<Product> findByPriceRange(@Param("minPrice") Double minPrice,
                                   @Param("maxPrice") Double maxPrice);

    /**
     * HQL: WHERE – filter active products above a price threshold.
     */
    @Query("SELECT p FROM Product p WHERE p.active = true AND p.price > :price ORDER BY p.price ASC")
    List<Product> findActiveAbovePrice(@Param("price") Double price);

    /**
     * HQL: WHERE – filter by category and minimum quantity.
     */
    @Query("SELECT p FROM Product p WHERE p.category = :category AND p.quantity >= :minQty ORDER BY p.quantity DESC")
    List<Product> findByCategoryAndMinQuantity(@Param("category") String category,
                                               @Param("minQty") Integer minQty);

    /**
     * HQL: WHERE with IN clause – products in given categories.
     */
    @Query("SELECT p FROM Product p WHERE p.category IN :categories ORDER BY p.category, p.price")
    List<Product> findByCategories(@Param("categories") List<String> categories);

    // ═══════════════════════════════════════════════════════════════
    //  TASK 8 – LIKE operations for pattern matching
    // ═══════════════════════════════════════════════════════════════

    /**
     * HQL: LIKE – products whose name contains the keyword (case-insensitive).
     * LOWER() ensures case-insensitive comparison in HQL.
     */
    @Query("SELECT p FROM Product p WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%')) ORDER BY p.name")
    List<Product> searchByNameLike(@Param("keyword") String keyword);

    /**
     * HQL: LIKE – products whose name STARTS WITH a prefix.
     */
    @Query("SELECT p FROM Product p WHERE LOWER(p.name) LIKE LOWER(CONCAT(:prefix, '%')) ORDER BY p.name")
    List<Product> findByNameStartsWith(@Param("prefix") String prefix);

    /**
     * HQL: LIKE – products whose name ENDS WITH a suffix.
     */
    @Query("SELECT p FROM Product p WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :suffix)) ORDER BY p.name")
    List<Product> findByNameEndsWith(@Param("suffix") String suffix);

    /**
     * HQL: LIKE on category name.
     */
    @Query("SELECT p FROM Product p WHERE LOWER(p.category) LIKE LOWER(CONCAT('%', :keyword, '%')) ORDER BY p.category, p.price")
    List<Product> searchByCategoryLike(@Param("keyword") String keyword);

    /**
     * HQL: LIKE on description text.
     */
    @Query("SELECT p FROM Product p WHERE LOWER(p.description) LIKE LOWER(CONCAT('%', :keyword, '%')) ORDER BY p.name")
    List<Product> searchByDescriptionLike(@Param("keyword") String keyword);

    /**
     * HQL: Combined LIKE – search across name OR category OR description.
     */
    @Query("SELECT p FROM Product p WHERE " +
           "LOWER(p.name)        LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(p.category)    LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(p.description) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "ORDER BY p.name")
    List<Product> fullTextSearch(@Param("keyword") String keyword);

    // ═══════════════════════════════════════════════════════════════
    //  Derived Query Methods (no HQL needed – Spring generates SQL)
    // ═══════════════════════════════════════════════════════════════

    List<Product> findByCategoryIgnoreCase(String category);
    List<Product> findByActive(Boolean active);
}
