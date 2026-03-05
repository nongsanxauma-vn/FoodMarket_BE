package com.swd301.foodmarket.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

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

    @ManyToOne
    @JoinColumn(name = "buyer_id")
    User buyer;

    @Column(name = "plan_name")
    String planName; // Ví dụ: Weekly Meal Plan

    @Column(name = "plan_type")
    String planType; // DAILY / WEEKLY

    @Column(name = "target_budget", precision = 18, scale = 2)
    BigDecimal targetBudget;

    @OneToMany(mappedBy = "buildPlan", cascade = CascadeType.ALL)
    List<BuildPlanItem> items;

    @ManyToMany
    @JoinTable(
            name = "plan_products",
            joinColumns = @JoinColumn(name = "plan_id"),
            inverseJoinColumns = @JoinColumn(name = "product_id")
    )
    @JsonIgnore
    Set<Product> products;
}