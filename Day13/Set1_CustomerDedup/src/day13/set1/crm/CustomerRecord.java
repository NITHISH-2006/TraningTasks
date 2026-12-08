package day13.set1.crm;

import java.util.Locale;

/**
 * The same value object as a record. The compiler generates equals/hashCode/
 * toString from ALL components, so de-duplication differs from the handwritten
 * Customer, whose equality is based only on the normalised email.
 */
public record CustomerRecord(String name, String email, String phone, String channel) implements Auditable {

    public CustomerRecord {
        email = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
        name = name == null ? "" : name.strip();
    }

    public String normalizedEmail() {
        return email;
    }
}
