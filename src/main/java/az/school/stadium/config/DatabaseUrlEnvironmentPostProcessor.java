package az.school.stadium.config;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Converts cloud PostgreSQL connection URLs (e.g. Neon.tech / Render
 * "postgresql://user:pass@host/db?sslmode=require") provided via DATABASE_URL
 * or DB_URL into Spring Boot JDBC properties automatically.
 */
public class DatabaseUrlEnvironmentPostProcessor implements EnvironmentPostProcessor {

    private static final String PROPERTY_SOURCE_NAME = "cloudDatabaseUrlProperties";

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        String rawUrl = firstNonBlank(
                environment.getProperty("DATABASE_URL"),
                environment.getProperty("DB_URL")
        );

        if (rawUrl == null) {
            return;
        }

        String trimmed = rawUrl.trim();
        if (trimmed.startsWith("jdbc:")) {
            return;
        }

        if (trimmed.startsWith("postgresql://") || trimmed.startsWith("postgres://")) {
            Map<String, Object> parsed = parsePostgresUri(trimmed);
            if (!parsed.isEmpty()) {
                environment.getPropertySources().addFirst(new MapPropertySource(PROPERTY_SOURCE_NAME, parsed));
            }
        }
    }

    static Map<String, Object> parsePostgresUri(String rawUri) {
        Map<String, Object> props = new HashMap<>();
        try {
            URI uri = URI.create(rawUri);
            String host = uri.getHost();
            if (host == null || host.isBlank()) {
                return props;
            }

            int port = uri.getPort();
            String path = uri.getPath() == null ? "" : uri.getPath();
            String query = sanitizeQuery(uri.getRawQuery());

            StringBuilder jdbcUrl = new StringBuilder("jdbc:postgresql://").append(host);
            if (port > 0) {
                jdbcUrl.append(':').append(port);
            }
            jdbcUrl.append(path);
            if (query != null && !query.isBlank()) {
                jdbcUrl.append('?').append(query);
            }
            props.put("spring.datasource.url", jdbcUrl.toString());

            String userInfo = uri.getRawUserInfo();
            if (userInfo != null && !userInfo.isBlank()) {
                int colon = userInfo.indexOf(':');
                if (colon >= 0) {
                    props.put("spring.datasource.username", decode(userInfo.substring(0, colon)));
                    props.put("spring.datasource.password", decode(userInfo.substring(colon + 1)));
                } else {
                    props.put("spring.datasource.username", decode(userInfo));
                }
            }
        } catch (IllegalArgumentException ignored) {
            // Fall back to standard Spring properties
        }
        return props;
    }

    private static String sanitizeQuery(String rawQuery) {
        if (rawQuery == null || rawQuery.isBlank()) {
            return null;
        }
        StringBuilder cleaned = new StringBuilder();
        for (String param : rawQuery.split("&")) {
            if (param.isBlank()) {
                continue;
            }
            String key = param.contains("=") ? param.substring(0, param.indexOf('=')) : param;
            if ("channel_binding".equalsIgnoreCase(key)) {
                continue;
            }
            if (!cleaned.isEmpty()) {
                cleaned.append('&');
            }
            cleaned.append(param);
        }
        return cleaned.toString();
    }

    private static String decode(String value) {
        return URLDecoder.decode(value, StandardCharsets.UTF_8);
    }

    private static String firstNonBlank(String... values) {
        for (String v : values) {
            if (v != null && !v.isBlank()) {
                return v;
            }
        }
        return null;
    }
}
