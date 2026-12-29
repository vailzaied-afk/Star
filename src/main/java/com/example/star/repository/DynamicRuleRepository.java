package com.example.star.repository;

import com.example.star.entity.DynamicRule;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface DynamicRuleRepository extends JpaRepository<DynamicRule, UUID> {

    @Transactional
    void deleteByProductId(UUID productId);


}
