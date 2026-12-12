package az.school.stadium.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

@Data
@ConfigurationProperties(prefix = "stadium")
public class StadiumProperties {

    private List<String> allowedEmailDomains = new ArrayList<>(List.of("std.beu.edu.az"));
}
