package com.example.star.repository;

import com.example.star.entity.RuleStats;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public interface RuleStatsRepository extends JpaRepository<RuleStats, UUID> {
    @Transactional("rulesTransactionManager")
    @Modifying
    @Query(value = """
            INSERT INTO rule_stats (rule_id, count)
            VALUES (:ruleId, 1)
            ON CONFLICT (rule_id)
            DO UPDATE SET count = rule_stats.count + 1
            """, nativeQuery = true)
    void incrementCount(@Param("ruleId") UUID ruleId);

}
