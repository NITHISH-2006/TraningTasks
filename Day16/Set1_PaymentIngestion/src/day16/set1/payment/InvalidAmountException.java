package day16.set1.payment;

public class InvalidAmountException extends ValidationException {

    public InvalidAmountException(String message, Throwable cause) {
        super(message, cause);
    }
}
