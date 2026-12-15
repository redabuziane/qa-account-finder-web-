package com.team.accountfinder.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class PostgreSqlDataSourceConfigurationTests {

    @Test
    void convertsRenderDatabaseUrlToJdbcUrlAndDecodesCredentials() {
        PostgreSqlDataSourceConfiguration.DatabaseConnection connection =
                PostgreSqlDataSourceConfiguration.parseDatabaseUrl(
                        "postgresql://test%40user:p%2Bss@db.example.com:5433/"
                                + "accounts?sslmode=require"
                );

        assertEquals(
                "jdbc:postgresql://db.example.com:5433/accounts?sslmode=require",
                connection.jdbcUrl()
        );
        assertEquals("test@user", connection.username());
        assertEquals("p+ss", connection.password());
    }

    @Test
    void usesThePostgreSqlDefaultPortWhenRenderUrlOmitsIt() {
        PostgreSqlDataSourceConfiguration.DatabaseConnection connection =
                PostgreSqlDataSourceConfiguration.parseDatabaseUrl(
                        "postgres://user:pass@db.example.com/accounts"
                );

        assertEquals(
                "jdbc:postgresql://db.example.com:5432/accounts",
                connection.jdbcUrl()
        );
    }
}
