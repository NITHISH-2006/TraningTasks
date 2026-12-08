package day13.set1.crm;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class CustomerDedupApp {

    public static void main(String[] args) {
        List<Customer> incoming = new ArrayList<>(List.of(
                new Customer("Asha", " A.Menon@Mail.com ", "9876543210", "WEB"),
                new Customer("Asha Menon", "a.menon@mail.com", "9876500000", "STORE"),
                new Customer("Rahul Verma", "rahul@mail.com", "9812345678", "APP"),
                new Customer("Rahul Verma", "rahul@mail.com", "9812345678", "APP"),
                new Customer("Neha Gupta", "neha@mail.com", "9800001111", "WEB"),
                new Customer("Neha Gupta", "neha@mail.com", "9800001111", "WEB")
        ));

        System.out.println("DAY 13 SET 1 - CUSTOMER MASTER DE-DUPLICATION");
        System.out.println("Incoming records: " + incoming.size());
        System.out.println();

        System.out.println("Handwritten Customer (equality on normalised email):");
        Set<Customer> uniqueByEmail = new HashSet<>();
        for (Customer customer : incoming) {
            uniqueByEmail.add(customer);
        }
        int removedByEmail = incoming.size() - uniqueByEmail.size();
        uniqueByEmail.forEach(customer -> System.out.println("  " + customer));
        System.out.println("  unique=" + uniqueByEmail.size() + ", duplicates removed=" + removedByEmail);

        System.out.println();
        System.out.println("CustomerRecord (generated equals uses ALL components):");
        Set<CustomerRecord> uniqueByAllFields = new HashSet<>();
        for (Customer customer : incoming) {
            uniqueByAllFields.add(new CustomerRecord(
                    customer.name(), customer.email(), customer.phone(), customer.channel()));
        }
        int removedByAllFields = incoming.size() - uniqueByAllFields.size();
        uniqueByAllFields.forEach(record -> System.out.println("  " + record));
        System.out.println("  unique=" + uniqueByAllFields.size() + ", duplicates removed=" + removedByAllFields);
        System.out.println("  Difference: the record keeps two Asha rows because name/phone/channel differ;");
        System.out.println("  the handwritten class collapses them by email only.");

        System.out.println();
        System.out.println("String cleaning:");
        System.out.println("  trim/case : '" + StringUtils.caseNormalise("   ASHA@Mail.COM  ") + "'");
        System.out.println("  split name: " + java.util.Arrays.toString(StringUtils.splitFullName("  Asha  R  Menon ")));
        System.out.println("  mask phone: " + StringUtils.maskPhone("9876543210"));

        System.out.println();
        System.out.println("String constant pool (== vs equals):");
        String a = "crm";
        String b = "crm";
        String c = new String("crm");
        String d = a + "";
        System.out.println("  a == b        -> " + (a == b) + "  (same interned literal)");
        System.out.println("  a == c        -> " + (a == c) + "  (new object on heap)");
        System.out.println("  a.equals(c)   -> " + a.equals(c));
        System.out.println("  a == d        -> " + (a == d) + "  (runtime concatenation creates a new String)");
        String upper = a.toUpperCase();
        System.out.println("  a after toUpperCase still '" + a + "' (immutable); returned '" + upper + "'");

        System.out.println();
        System.out.println("Notifier default method + static factory:");
        for (String channel : new String[]{"EMAIL", "SMS"}) {
            Notifier notifier = Notifier.forChannel(channel);
            notifier.send(channel.equals("EMAIL") ? "a.menon@mail.com" : "9876543210",
                    "Your customer profile was merged");
        }

        System.out.println();
        System.out.println("Marker vs functional interface:");
        System.out.println("  Auditable (marker) has 0 methods and only tags CustomerRecord as audit-worthy.");
        System.out.println("  CustomerFormatter (functional) has 1 abstract method and is used as a lambda:");
        CustomerFormatter formatter = customer -> customer.name() + " <" + customer.normalizedEmail() + ">";
        System.out.println("  " + formatter.format(incoming.get(0)));
    }
}
