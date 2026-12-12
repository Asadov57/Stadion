package az.school.stadium.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "admin")
public class AdminProperties {

    private String username = "";
    private String password = "";
    private Session session = new Session();

    @Data
    public static class Session {
        private long expirationMinutes = 120;
    }
}
