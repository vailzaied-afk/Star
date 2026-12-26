package com.example.star.repository;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.util.UUID;

@Repository
public class RecommendationsRepository {

    private final JdbcTemplate jdbcTemplate;

    public RecommendationsRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }


    public BigDecimal sumByUserAndTypes(UUID userId, String productType, String txType) {
        String sql = """
                SELECT COALESCE(SUM(t.AMOUNT), 0)
                FROM TRANSACTIONS t
                JOIN PRODUCTS p ON p.ID = t.PRODUCT_ID
                WHERE t.USER_ID = ?
                  AND p.TYPE = ?
                  AND t.TYPE = ?
                """;

        return jdbcTemplate.queryForObject(
                sql,
                BigDecimal.class,
                userId,
                productType,
                txType
        );
    }

    public boolean hasProductTransactions(UUID userId, String productType) {
        String sql = """
                SELECT CASE WHEN EXISTS (
                    SELECT 1
                    FROM TRANSACTIONS t
                    JOIN PRODUCTS p ON p.ID = t.PRODUCT_ID
                    WHERE t.USER_ID = ?
                      AND p.TYPE = ?
                ) THEN TRUE ELSE FALSE END
                """;

        Boolean result = jdbcTemplate.queryForObject(
                sql,
                Boolean.class,
                userId,
                productType
        );

        return Boolean.TRUE.equals(result);
    }




}
