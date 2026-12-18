package com.team.accountfinder.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.team.accountfinder.model.RegistrationRequest;

@Repository
public class RegistrationRequestRepository {

    private final JdbcTemplate jdbcTemplate;

    public RegistrationRequestRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /* ==========================================
       ROW MAPPER
       ========================================== */

    private final RowMapper<RegistrationRequest> rowMapper =
            new RowMapper<RegistrationRequest>() {

        @Override
        public RegistrationRequest mapRow(
                ResultSet rs,
                int rowNum) throws SQLException {

            RegistrationRequest request = new RegistrationRequest();

            request.setId(rs.getLong("id"));
            request.setFirstName(rs.getString("first_name"));
            request.setLastName(rs.getString("last_name"));
            request.setEmail(rs.getString("email"));
            request.setTeam(rs.getString("team"));
            request.setReason(rs.getString("reason"));
            request.setStatus(rs.getString("status"));

            Timestamp createdAt = rs.getTimestamp("created_at");

            if (createdAt != null) {
                request.setCreatedAt(
                        createdAt.toInstant().atOffset(ZoneOffset.UTC)
                );
            }

            long reviewedBy = rs.getLong("reviewed_by");

            if (!rs.wasNull()) {
                request.setReviewedBy(reviewedBy);
            }

            Timestamp reviewedAt = rs.getTimestamp("reviewed_at");

            if (reviewedAt != null) {
                request.setReviewedAt(
                        reviewedAt.toInstant().atOffset(ZoneOffset.UTC)
                );
            }

            return request;
        }
    };

    /* ==========================================
       CREATE REGISTRATION REQUEST
       ========================================== */

    public void createRequest(RegistrationRequest request) {

        String sql = """
            INSERT INTO public.registration_requests
                (first_name, last_name, email, team, reason, status)
            VALUES (?, ?, ?, ?, ?, 'PENDING')
            """;

        jdbcTemplate.update(
                sql,
                request.getFirstName(),
                request.getLastName(),
                request.getEmail(),
                request.getTeam(),
                request.getReason()
        );
    }

    /* ==========================================
       FIND ALL PENDING REQUESTS
       ========================================== */

    public List<RegistrationRequest> findPendingRequests() {

        String sql = """
            SELECT *
            FROM public.registration_requests
            WHERE status = 'PENDING'
            ORDER BY created_at DESC
            """;

        return jdbcTemplate.query(sql, rowMapper);
    }

    /* ==========================================
       FIND REQUEST BY ID
       ========================================== */

    public Optional<RegistrationRequest> findById(Long id) {

        String sql = """
            SELECT *
            FROM public.registration_requests
            WHERE id = ?
            """;

        return jdbcTemplate.query(
                sql,
                rowMapper,
                id
        ).stream().findFirst();
    }

    /* ==========================================
       CHECK EXISTING PENDING REQUEST
       ========================================== */

    public boolean existsPendingByEmail(String email) {

        String sql = """
            SELECT COUNT(*)
            FROM public.registration_requests
            WHERE LOWER(email) = LOWER(?)
              AND status = 'PENDING'
            """;

        Integer count = jdbcTemplate.queryForObject(
                sql,
                Integer.class,
                email
        );

        return count != null && count > 0;
    }

    /* ==========================================
       COUNT PENDING REQUESTS
       ========================================== */

    public int countPendingRequests() {

        String sql = """
            SELECT COUNT(*)
            FROM public.registration_requests
            WHERE status = 'PENDING'
            """;

        Integer count = jdbcTemplate.queryForObject(
                sql,
                Integer.class
        );

        return count == null ? 0 : count;
    }
}