package com.experiment.hql.dto;

/**
 * DTO for GROUP BY aggregate query results.
 * Maps: SELECT p.category, COUNT(p), MIN(p.price), MAX(p.price), AVG(p.price), SUM(p.quantity)
 */
public class CategoryStats {

    private String category;
    private Long   productCount;
    private Double minPrice;
    private Double maxPrice;
    private Double avgPrice;
    private Long   totalQuantity;

    public CategoryStats() {}

    public CategoryStats(String category, Long productCount,
                         Double minPrice, Double maxPrice,
                         Double avgPrice, Long totalQuantity) {
        this.category      = category;
        this.productCount  = productCount;
        this.minPrice      = minPrice;
        this.maxPrice      = maxPrice;
        this.avgPrice      = avgPrice;
        this.totalQuantity = totalQuantity;
    }

    public String getCategory()           { return category; }
    public void   setCategory(String c)   { this.category = c; }

    public Long   getProductCount()            { return productCount; }
    public void   setProductCount(Long pc)     { this.productCount = pc; }

    public Double getMinPrice()             { return minPrice; }
    public void   setMinPrice(Double mp)    { this.minPrice = mp; }

    public Double getMaxPrice()             { return maxPrice; }
    public void   setMaxPrice(Double mp)    { this.maxPrice = mp; }

    public Double getAvgPrice()             { return avgPrice; }
    public void   setAvgPrice(Double ap)    { this.avgPrice = ap; }

    public Long   getTotalQuantity()              { return totalQuantity; }
    public void   setTotalQuantity(Long tq)       { this.totalQuantity = tq; }
}
