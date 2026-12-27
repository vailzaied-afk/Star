package com.example.star.entity;

import jakarta.persistence.*;

import java.util.List;
import java.util.UUID;

@Entity
public class DynamicRule {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)

    private UUID id;
    private String productName;
    private UUID productId;
    @Column(columnDefinition = "TEXT")
    private String productText;
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER, mappedBy = "dynamicRule")
    private List<RuleQuery> rules;

    public DynamicRule() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public UUID getProductId() {
        return productId;
    }

    public void setProductId(UUID productId) {
        this.productId = productId;
    }

    public String getProductText() {
        return productText;
    }

    public void setProductText(String productText) {
        this.productText = productText;
    }

    public List<RuleQuery> getRules() {
        return rules;
    }

    public void setRules(List<RuleQuery> rules) {
        this.rules = rules;
    }
}
