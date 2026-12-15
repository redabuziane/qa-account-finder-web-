package com.team.accountfinder.config;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

import javax.sql.DataSource;

import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;

@Configuration(proxyBeanMethods = false)
@Profile("!test")
public class PostgreSqlDataSourceConfiguration {

    @Bean
    @Primary
    DataSource dataSource(Environment environment) {
        String jdbcUrl = environment.getProperty(
                "spring.datasource.url",
                ""
        ).trim();
        String username = environment.getProperty(
                "spring.datasource.username",
                ""
        );
        String password = environment.getProperty(
                "spring.datasource.password",
                ""
        );

        if (jdbcUrl.isEmpty()) {
            String databaseUrl = environment.getProperty(
                    "DATABASE_URL",
                    ""
            ).trim();
            if (!databaseUrl.isEmpty()) {
                DatabaseConnection connection = parseDatabaseUrl(databaseUrl);
                jdbcUrl = connection.jdbcUrl();
                if (username.isBlank()) {
                    username = connection.username();
                }
                if (password.isBlank()) {
                    password = connection.password();
                }
            } else {
                jdbcUrl = "jdbc:postgresql://"
                        + environment.getProperty("DB_HOST", "localhost")
                        + ":"
                        + environment.getProperty("DB_PORT", "5432")
                        + "/"
                        + environment.getProperty("DB_NAME", "prod_data_db");
            }
        } else if (jdbcUrl.startsWith("postgres://")
                || jdbcUrl.startsWith("postgresql://")) {
            DatabaseConnection connection = parseDatabaseUrl(jdbcUrl);
            jdbcUrl = connection.jdbcUrl();
            if (username.isBlank()) {
                username = connection.username();
            }
            if (password.isBlank()) {
                password = connection.password();
            }
        }

        return DataSourceBuilder.create()
                .driverClassName("org.postgresql.Driver")
                .url(jdbcUrl)
                .username(username)
                .password(password)
                .build();
    }

    static DatabaseConnection parseDatabaseUrl(String databaseUrl) {
        URI uri = URI.create(databaseUrl);
        if (!"postgres".equals(uri.getScheme())
                && !"postgresql".equals(uri.getScheme())) {
            throw new IllegalArgumentException(
                    "DATABASE_URL must use the postgres or postgresql scheme."
            );
        }
        if (uri.getHost() == null || uri.getRawPath() == null
                || uri.getRawPath().length() < 2) {
            throw new IllegalArgumentException(
                    "DATABASE_URL must include a PostgreSQL host and database."
            );
        }

        String userInfo = uri.getRawUserInfo();
        String username = "";
        String password = "";
        if (userInfo != null) {
            int separator = userInfo.indexOf(':');
            username = decode(separator < 0
                    ? userInfo
                    : userInfo.substring(0, separator));
            if (separator >= 0) {
                password = decode(userInfo.substring(separator + 1));
            }
        }

        String host = uri.getHost().contains(":")
                ? "[" + uri.getHost() + "]"
                : uri.getHost();
        String jdbcUrl = "jdbc:postgresql://" + host + ":"
                + (uri.getPort() < 0 ? 5432 : uri.getPort())
                + uri.getRawPath();
        if (uri.getRawQuery() != null) {
            jdbcUrl += "?" + uri.getRawQuery();
        }
        return new DatabaseConnection(jdbcUrl, username, password);
    }

    private static String decode(String value) {
        return URLDecoder.decode(
                value.replace("+", "%2B"),
                StandardCharsets.UTF_8
        );
    }

    record DatabaseConnection(
            String jdbcUrl,
            String username,
            String password) {
    }
}
