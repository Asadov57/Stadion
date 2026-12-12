package az.school.stadium.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum StadiumStatus {
    OPEN("Açıqdır", "Stadion qeydiyyat və oyun üçün açıqdır."),
    MAINTENANCE("Təmirdədir", "Stadion hazırda təmir və texniki baxış işləri səbəbindən müvəqqəti bağlıdır."),
    CLOSED("Bağlıdır", "Stadion hazırda bağlıdır və yeni rezervasiya qəbul edilmir.");

    private final String labelAz;
    private final String defaultDescriptionAz;
}
