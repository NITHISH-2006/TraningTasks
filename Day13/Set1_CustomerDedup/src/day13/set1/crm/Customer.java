package day13.set1.crm;

import java.util.Locale;
import java.util.Objects;

public class Customer {

    private final String name;
    private final String email;
    private final String phone;
    private final String channel;

    public Customer(String name, String email, String phone, String channel) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.channel = channel;
    }

    public String name() {
        return name;
    }

    public String email() {
        return email;
    }

    public String phone() {
        return phone;
    }

    public String channel() {
        return channel;
    }

    public String normalizedEmail() {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Customer customer)) {
            return false;
        }
        return normalizedEmail().equals(customer.normalizedEmail());
    }

    @Override
    public int hashCode() {
        return Objects.hash(normalizedEmail());
    }

    @Override
    public String toString() {
        return "Customer{name='" + name + "', email='" + normalizedEmail()
                + "', phone='" + phone + "', channel='" + channel + "'}";
    }
}
