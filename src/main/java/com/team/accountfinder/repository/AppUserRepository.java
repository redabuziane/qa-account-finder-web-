package com.team.accountfinder.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.team.accountfinder.model.AppUser;

@Repository
public class AppUserRepository {

    private final JdbcTemplate jdbcTemplate;

    public AppUserRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<AppUser> userRowMapper =
            new RowMapper<AppUser>() {

        @Override
        public AppUser mapRow(ResultSet rs, int rowNum)
                throws SQLException {

            AppUser user = new AppUser();

            user.setId(rs.getLong("id"));
            user.setFirstName(rs.getString("first_name"));
            user.setLastName(rs.getString("last_name"));
            user.setEmail(rs.getString("email"));
            user.setPasswordHash(rs.getString("password_hash"));
            user.setRole(rs.getString("role"));
            user.setEnabled(rs.getBoolean("enabled"));

            java.sql.Timestamp createdAt =
                    rs.getTimestamp("created_at");

            if (createdAt != null) {
                user.setCreatedAt(
                        createdAt.toInstant()
                                .atOffset(java.time.ZoneOffset.UTC)
                );
            }

            return user;
        }
    };

    // Find user by first and last name
    public Optional<AppUser> findByFullName(
            String firstName,
            String lastName) {

        String sql = """
            SELECT *
            FROM public.app_users
            WHERE LOWER(first_name) = LOWER(?)
              AND LOWER(last_name) = LOWER(?)
            LIMIT 1
            """;

        return jdbcTemplate.query(
                sql,
                userRowMapper,
                firstName,
                lastName
        ).stream().findFirst();
    }

    // Check if user already exists
    public boolean existsByFullName(
            String firstName,
            String lastName) {

        return findByFullName(
                firstName,
                lastName
        ).isPresent();
    }

    // Count users
    public int countUsers() {

        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM public.app_users",
                Integer.class
        );

        return count == null ? 0 : count;
    }

    // Create a new user
    public void createUser(AppUser user) {

    String sql = """
        INSERT INTO public.app_users
            (first_name, last_name, email,
             password_hash, role, enabled)
        VALUES (?, ?, ?, ?, ?, ?)
        """;

    jdbcTemplate.update(
            sql,
            user.getFirstName(),
            user.getLastName(),
            user.getEmail(),
            user.getPasswordHash(),
            user.getRole(),
            user.isEnabled()
    );
}

    public Optional<AppUser> findByEmail(String email) {

    String sql = """
        SELECT *
        FROM public.app_users
        WHERE LOWER(email) = LOWER(?)
        LIMIT 1
        """;

    return jdbcTemplate.query(
            sql,
            userRowMapper,
            email
    ).stream().findFirst();
}
}