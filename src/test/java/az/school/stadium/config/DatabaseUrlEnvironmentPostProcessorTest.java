package az.school.stadium.config;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DatabaseUrlEnvironmentPostProcessorTest {

    @Test
    void shouldParseNeonPostgresqlUrlWithCredentialsAndSsl() {
        String neonUrl = "postgresql://neondb_owner:p%40ss123@ep-cool-field-1234.eu-central-1.aws.neon.tech/neondb?sslmode=require&channel_binding=require";

        Map<String, Object> parsed = DatabaseUrlEnvironmentPostProcessor.parsePostgresUri(neonUrl);

        assertEquals(
                "jdbc:postgresql://ep-cool-field-1234.eu-central-1.aws.neon.tech/neondb?sslmode=require",
                parsed.get("spring.datasource.url")
        );
        assertEquals("neondb_owner", parsed.get("spring.datasource.username"));
        assertEquals("p@ss123", parsed.get("spring.datasource.password"));
    }

    @Test
    void shouldIncludeCustomPortWhenPresent() {
        String url = "postgres://user1:secret@db.example.com:5433/stadium_db";

        Map<String, Object> parsed = DatabaseUrlEnvironmentPostProcessor.parsePostgresUri(url);

        assertEquals("jdbc:postgresql://db.example.com:5433/stadium_db", parsed.get("spring.datasource.url"));
        assertEquals("user1", parsed.get("spring.datasource.username"));
        assertEquals("secret", parsed.get("spring.datasource.password"));
    }

    @Test
    void shouldIgnoreMalformedUriSafely() {
        Map<String, Object> parsed = DatabaseUrlEnvironmentPostProcessor.parsePostgresUri("not a valid uri");
        assertTrue(parsed.isEmpty());
    }
}
