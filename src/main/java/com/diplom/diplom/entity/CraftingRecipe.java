package com.diplom.diplom.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "crafting_recipes")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CraftingRecipe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 500)
    private String description;

    @Column(name = "result_item_id", nullable = false)
    private Long resultItemId;

    @Column(name = "result_quantity", nullable = false)
    private Integer resultQuantity = 1;

    @Column(name = "required_level", nullable = false)
    private Integer requiredLevel = 1;

    @Column(nullable = false)
    private Integer experienceReward = 0;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JoinColumn(name = "recipe_id")
    private List<CraftingIngredient> ingredients = new ArrayList<>();

    @Column(name = "created_at", nullable = false)
    private java.time.LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = java.time.LocalDateTime.now();
    }
}