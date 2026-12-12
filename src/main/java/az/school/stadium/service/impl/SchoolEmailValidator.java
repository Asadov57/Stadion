package az.school.stadium.service.impl;

import az.school.stadium.config.StadiumProperties;
import az.school.stadium.exception.InvalidSchoolEmailException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

@Component
@RequiredArgsConstructor
public class SchoolEmailValidator {

    private static final Pattern STRICT_EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private final StadiumProperties stadiumProperties;

    public String validateAndNormalize(String rawEmail) {
        if (rawEmail == null || rawEmail.isBlank()) {
            throw new InvalidSchoolEmailException("Məktəb Gmail ünvanı məcburidir.");
        }

        String normalized = rawEmail.trim().toLowerCase(Locale.ROOT);
        if (!STRICT_EMAIL_PATTERN.matcher(normalized).matches()) {
            throw new InvalidSchoolEmailException("Düzgün e-poçt ünvanı daxil edin.");
        }

        String domain = normalized.substring(normalized.lastIndexOf('@') + 1);
        List<String> allowedDomains = stadiumProperties.getAllowedEmailDomains();

        boolean isAllowed = allowedDomains.stream()
                .map(d -> d.trim().toLowerCase(Locale.ROOT))
                .filter(d -> !d.isEmpty())
                .anyMatch(domain::equals);

        if (!isAllowed) {
            String formatted = allowedDomains.stream()
                    .map(d -> "@" + d.trim())
                    .reduce((a, b) -> a + ", " + b)
                    .orElse("@std.beu.edu.az");
            throw new InvalidSchoolEmailException(
                    "Yalnız məktəb e-poçt ünvanı (" + formatted + ") qəbul olunur."
            );
        }

        return normalized;
    }
}
