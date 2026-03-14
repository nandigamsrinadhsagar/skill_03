package com.experiment.hql.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

/**
 * Product entity – from Experiment 2, extended for HQL demos.
 *
 * Fields used in HQL queries:
 *   price    → ORDER BY, WHERE, MIN, MAX, AVG, GROUP BY
 *   quantity → ORDER BY, SUM, WHERE
 *   category → GROUP BY, WHERE, LIKE
 *   name     → LIKE pattern matching
 *   active   → WHERE clause filtering
 */
@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String category;

    @Column(nullable = false)
    private Double price;

    @Column(nullable = false)
    private Integer quantity;

    @Column(length = 500)
    private String description;

    @Column(nullable = false)
    private Boolean active = true;

    @Column(name = "added_date")
    private LocalDate addedDate;

    // ─── Constructors ──────────────────────────────────────────────

    public Product() {}

    public Product(String name, String category, Double price,
                   Integer quantity, String description) {
        this.name        = name;
        this.category    = category;
        this.price       = price;
        this.quantity    = quantity;
        this.description = description;
        this.active      = true;
        this.addedDate   = LocalDate.now();
    }

    // ─── Getters & Setters ─────────────────────────────────────────

    public Long    getId()          { return id; }
    public void    setId(Long id)   { this.id = id; }

    public String  getName()             { return name; }
    public void    setName(String n)     { this.name = n; }

    public String  getCategory()              { return category; }
    public void    setCategory(String c)      { this.category = c; }

    public Double  getPrice()             { return price; }
    public void    setPrice(Double p)     { this.price = p; }

    public Integer getQuantity()              { return quantity; }
    public void    setQuantity(Integer q)     { this.quantity = q; }

    public String  getDescription()               { return description; }
    public void    setDescription(String d)       { this.description = d; }

    public Boolean getActive()              { return active; }
    public void    setActive(Boolean a)     { this.active = a; }

    public LocalDate getAddedDate()                { return addedDate; }
    public void      setAddedDate(LocalDate date)  { this.addedDate = date; }

    @Override
    public String toString() {
        return String.format("Product{id=%d, name='%s', category='%s', price=%.2f, qty=%d}",
                id, name, category, price, quantity);
    }
}
