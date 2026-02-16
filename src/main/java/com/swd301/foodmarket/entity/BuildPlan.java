package com.swd301.foodmarket.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.util.List;

@Entity
@Table(name = "build_plans")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BuildPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "plan_id")
    Integer id;

    // ================= RELATIONSHIPS =================

    // N Plan → 1 Buyer
    @ManyToOne
    @JoinColumn(name = "buyer_id")
    @JsonIgnore
    User buyer;

    // M-N Products
    @ManyToMany
    @JoinTable(
            name = "plan_products",
            joinColumns = @JoinColumn(name = "plan_id"),
            inverseJoinColumns = @JoinColumn(name = "product_id")
    )
    @JsonIgnore
    List<Product> products;

    // ================= DATA =================

    @Column(name = "meal_name", length = 255, nullable = false)
    String mealName;

    @Column(nullable = false)
    Integer servings;

    @Column(name = "target_budget", precision = 18, scale = 2)
    BigDecimal targetBudget;
}
