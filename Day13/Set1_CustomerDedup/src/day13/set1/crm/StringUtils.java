package day13.set1.crm;

import java.util.Locale;

public final class StringUtils {

    private StringUtils() {
    }

    public static String clean(String value) {
        return value == null ? "" : value.trim();
    }

    public static String caseNormalise(String value) {
        return clean(value).toLowerCase(Locale.ROOT);
    }

    public static String[] splitFullName(String fullName) {
        return clean(fullName).split("\\s+");
    }

    public static String maskPhone(String phone) {
        var digits = clean(phone).replaceAll("\\D", "");
        if (digits.length() < 4) {
            return "****";
        }
        return "*".repeat(digits.length() - 4) + digits.substring(digits.length() - 4);
    }
}
