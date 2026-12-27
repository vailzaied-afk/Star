package com.example.star.repository;

import com.example.star.model.UserInfo;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class UsersRepository {

    private final JdbcTemplate jdbcTemplate;

    public UsersRepository(@Qualifier("recommendationsJdbcTemplate") JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Optional<UserInfo> findUniqueUserByUsername(String username) {
        String sql = """
                SELECT ID, FIRST_NAME, LAST_NAME
                FROM USERS
                WHERE USERNAME = ?
                """;

        List<UserInfo> users = jdbcTemplate.query(
                sql,
                (rs, rowNum) -> new UserInfo(
                        UUID.fromString(rs.getString("ID")),
                        rs.getString("FIRST_NAME"),
                        rs.getString("LAST_NAME")
                ),
                username
        );

        if (users.size() != 1) {
            return Optional.empty();
        }
        return Optional.of(users.get(0));
    }
}
