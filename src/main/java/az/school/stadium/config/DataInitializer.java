package az.school.stadium.config;

import az.school.stadium.model.StadiumConfig;
import az.school.stadium.model.StadiumStatus;
import az.school.stadium.repository.StadiumConfigRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {

    private final StadiumConfigRepository stadiumConfigRepository;

    @Override
    public void run(ApplicationArguments args) {
        if (!stadiumConfigRepository.existsById(StadiumConfig.SINGLETON_ID)) {
            StadiumConfig initialConfig = StadiumConfig.builder()
                    .id(StadiumConfig.SINGLETON_ID)
                    .status(StadiumStatus.OPEN)
                    .statusNote(null)
                    .updatedAt(LocalDateTime.now())
                    .build();
            stadiumConfigRepository.save(initialConfig);
        }
    }
}
