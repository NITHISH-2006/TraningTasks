package day13.set1.crm;

/**
 * Functional interface: exactly one abstract method, so it can be implemented
 * with a lambda or method reference.
 */
@FunctionalInterface
public interface CustomerFormatter {
    String format(Customer customer);
}
