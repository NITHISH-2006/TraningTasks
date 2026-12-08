package day16.set3.sales;

public record Summary(long count, double sum, double min, double max) {

    public double average() {
        return count == 0 ? 0.0 : sum / count;
    }
}
