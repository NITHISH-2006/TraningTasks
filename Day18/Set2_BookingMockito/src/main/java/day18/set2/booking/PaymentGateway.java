package day18.set2.booking;

import java.math.BigDecimal;

public interface PaymentGateway {

    void charge(String userId, BigDecimal amount) throws PaymentGatewayException;
}
