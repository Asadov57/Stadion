package az.school.stadium;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class SchoolStadiumApplication {

    public static void main(String[] args) {
        SpringApplication.run(SchoolStadiumApplication.class, args);
    }
}
