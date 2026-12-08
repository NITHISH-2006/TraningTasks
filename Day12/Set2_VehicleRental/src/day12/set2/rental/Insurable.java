package day12.set2.rental;

public interface Insurable {

    double INSURANCE_RATE = 0.04;

    double insurancePremium();

    default String policyCover() {
        return "Comprehensive";
    }
}
