package day16.set1.payment;

public record Failure(String ref, String errorType, String message) {

    @Override
    public String toString() {
        return String.format("%-10s %-15s %s", ref, errorType, message);
    }
}
