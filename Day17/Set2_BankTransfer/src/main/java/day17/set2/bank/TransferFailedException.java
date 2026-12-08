package day17.set2.bank;

public class TransferFailedException extends Exception {

    public TransferFailedException(String message, Throwable cause) {
        super(message, cause);
    }
}
