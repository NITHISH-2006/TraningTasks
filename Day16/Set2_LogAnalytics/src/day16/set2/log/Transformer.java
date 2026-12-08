package day16.set2.log;

@FunctionalInterface
public interface Transformer<T, R> {
    R apply(T input) throws Exception;
}
