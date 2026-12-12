package az.school.stadium.exception;

public class SlotAlreadyTakenException extends RuntimeException {
    public SlotAlreadyTakenException(String message) {
        super(message);
    }
}
