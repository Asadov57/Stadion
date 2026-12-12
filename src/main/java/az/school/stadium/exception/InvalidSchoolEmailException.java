package az.school.stadium.exception;

public class InvalidSchoolEmailException extends RuntimeException {
    public InvalidSchoolEmailException(String message) {
        super(message);
    }
}
