package com.example.star.repository;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Repository
public class RecommendationsRepository {

    private final JdbcTemplate jdbcTemplate;

    private record UserProductKey(UUID userId, String productType) {
    }

    private record UserProductTxKey(UUID userId, String productType, String txType) {
    }

    private final Cache<UserProductTxKey, BigDecimal> sumCache = Caffeine.newBuilder()
            .maximumSize(10_000)
            .expireAfterWrite(10, TimeUnit.MINUTES)
            .build();

    private final Cache<UserProductKey, Boolean> hasProductCache = Caffeine.newBuilder()
            .maximumSize(10_000)
            .expireAfterWrite(10, TimeUnit.MINUTES)
            .build();

    private final Cache<UserProductKey, Integer> countProductCache = Caffeine.newBuilder()
            .maximumSize(10_000)
            .expireAfterWrite(10, TimeUnit.MINUTES)
            .build();

    public RecommendationsRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }


    public BigDecimal sumByUserAndTypes(UUID userId, String productType, String txType) {
        UserProductTxKey key = new UserProductTxKey(userId, productType, txType);

        return sumCache.get(key, k -> {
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
                    k.userId(),
                    k.productType(),
                    k.txType()
            );
        });
    }

    public boolean hasProductTransactions(UUID userId, String productType) {
        UserProductKey key = new UserProductKey(userId, productType);

        Boolean result = hasProductCache.get(key, k -> {
            String sql = """
                    SELECT CASE WHEN EXISTS (
                        SELECT 1
                        FROM TRANSACTIONS t
                        JOIN PRODUCTS p ON p.ID = t.PRODUCT_ID
                        WHERE t.USER_ID = ?
                          AND p.TYPE = ?
                    ) THEN TRUE ELSE FALSE END
                    """;

            Boolean exists = jdbcTemplate.queryForObject(
                    sql,
                    Boolean.class,
                    k.userId(),
                    k.productType()
            );

            return Boolean.TRUE.equals(exists);
        });

        return Boolean.TRUE.equals(result);
    }

    public int countProductTransactions(UUID userId, String productType) {
        UserProductKey key = new UserProductKey(userId, productType);

        Integer result = countProductCache.get(key, k -> {
            String sql = """
                    SELECT COUNT(*)
                    FROM TRANSACTIONS t
                    JOIN PRODUCTS p ON p.ID = t.PRODUCT_ID
                    WHERE t.USER_ID = ?
                      AND p.TYPE = ?
                    """;

            Integer count = jdbcTemplate.queryForObject(
                    sql,
                    Integer.class,
                    k.userId(),
                    k.productType()
            );

            return count != null ? count : 0;
        });

        return result != null ? result : 0;

    }

    public void clearCaches() {
        sumCache.invalidateAll();
        hasProductCache.invalidateAll();
        countProductCache.invalidateAll();
    }

}
