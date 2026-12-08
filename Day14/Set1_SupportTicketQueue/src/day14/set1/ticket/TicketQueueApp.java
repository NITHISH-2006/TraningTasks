package day14.set1.ticket;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.ConcurrentModificationException;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.TreeMap;

public class TicketQueueApp {

    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("MM-dd HH:mm");

    public static void main(String[] args) {
        List<Ticket> raw = buildTickets();
        System.out.println("DAY 14 SET 1 - SUPPORT TICKET QUEUE");
        System.out.println("Raw test data (" + raw.size() + " tickets):");
        for (Ticket ticket : raw) {
            System.out.printf(Locale.US, "  %-8s %-7s %-9s %-9s %s%n",
                    ticket.ticketNumber(), ticket.user(), ticket.priority(),
                    ticket.category(), ticket.createdAt().format(TS));
        }

        System.out.println();
        System.out.println("Step 1 - de-duplicate (same user + summary, keep earliest):");
        List<Ticket> byAge = new ArrayList<>(raw);
        byAge.sort(Comparator.comparing(Ticket::createdAt));
        Set<Ticket> unique = new LinkedHashSet<>(byAge);
        System.out.println("  raw=" + raw.size() + ", unique=" + unique.size()
                + ", duplicates removed=" + (raw.size() - unique.size()));

        System.out.println();
        System.out.println("Step 2 - sort by priority desc, then creation time, then ticket number:");
        Comparator<Ticket> workOrder = Comparator.comparing(Ticket::priority).reversed()
                .thenComparing(Ticket::createdAt)
                .thenComparing(Ticket::ticketNumber);
        List<Ticket> sorted = new ArrayList<>(unique);
        sorted.sort(workOrder);
        printTable(sorted);

        System.out.println();
        System.out.println("Step 3 - PriorityQueue serves highest priority first (ties earlier, then number):");
        PriorityQueue<Ticket> queue = new PriorityQueue<>(workOrder);
        queue.addAll(unique);
        int served = 0;
        while (!queue.isEmpty() && served < 10) {
            Ticket ticket = queue.poll();
            served++;
            System.out.printf(Locale.US, "  %2d. %-8s %-7s %-9s %s%n",
                    served, ticket.ticketNumber(), ticket.user(), ticket.priority(), ticket.summary());
        }

        System.out.println();
        System.out.println("Step 4 - reports per category (HashMap) and per user (TreeMap):");
        Map<TicketCategory, Long> byCategory = new HashMap<>();
        for (Ticket ticket : unique) {
            byCategory.merge(ticket.category(), 1L, Long::sum);
        }
        System.out.println("  HashMap (category) - no defined iteration order:");
        byCategory.forEach((category, count) -> System.out.printf(Locale.US, "    %-10s %d%n", category, count));

        Map<String, Long> byUser = new TreeMap<>();
        for (Ticket ticket : unique) {
            byUser.merge(ticket.user(), 1L, Long::sum);
        }
        System.out.println("  TreeMap (user) - sorted by natural key order:");
        byUser.forEach((user, count) -> System.out.printf(Locale.US, "    %-7s %d%n", user, count));

        System.out.println();
        System.out.println("Step 5 - Iterator removes resolved tickets safely:");
        List<Ticket> working = new ArrayList<>(sorted);
        for (Ticket ticket : working) {
            if (ticket.priority() == Priority.LOW) {
                ticket.resolve();
            }
        }
        int removed = 0;
        Iterator<Ticket> iterator = working.iterator();
        while (iterator.hasNext()) {
            Ticket ticket = iterator.next();
            if (ticket.resolved()) {
                iterator.remove();
                removed++;
            }
        }
        System.out.println("  removed " + removed + " resolved tickets, " + working.size() + " remain");

        System.out.println();
        System.out.println("  Why for-each remove throws ConcurrentModificationException:");
        List<Ticket> demo = new ArrayList<>(sorted.subList(0, 5));
        try {
            for (Ticket ticket : demo) {
                if (ticket.user().equals(demo.get(0).user())) {
                    demo.remove(ticket);
                }
            }
        } catch (ConcurrentModificationException ex) {
            System.out.println("  caught ConcurrentModificationException - for-each is backed by an Iterator");
            System.out.println("  that only allows structural changes through iterator.remove().");
        }
    }

    private static void printTable(List<Ticket> tickets) {
        System.out.printf(Locale.US, "  %-8s %-7s %-9s %-9s %-11s %s%n",
                "NUMBER", "USER", "PRIORITY", "CATEGORY", "CREATED", "SUMMARY");
        System.out.println("  " + "-".repeat(70));
        for (Ticket ticket : tickets) {
            System.out.printf(Locale.US, "  %-8s %-7s %-9s %-9s %-11s %s%n",
                    ticket.ticketNumber(), ticket.user(), ticket.priority(), ticket.category(),
                    ticket.createdAt().format(TS), ticket.summary());
        }
    }

    private static List<Ticket> buildTickets() {
        String[] users = {"alice", "bob", "carol", "david", "erin", "frank"};
        String[] summaries = {"Login fails", "Refund pending", "App crash", "Slow checkout", "Wrong invoice"};
        TicketCategory[] categories = {TicketCategory.TECHNICAL, TicketCategory.BILLING,
                TicketCategory.TECHNICAL, TicketCategory.DELIVERY, TicketCategory.BILLING};
        Priority[] priorities = Priority.values();
        LocalDateTime base = LocalDateTime.of(2024, 3, 1, 9, 0);

        List<Ticket> tickets = new ArrayList<>();
        for (int i = 0; i < 26; i++) {
            tickets.add(new Ticket(
                    String.format("T-%03d", i + 1),
                    users[i % users.length],
                    summaries[i % summaries.length],
                    categories[i % categories.length],
                    priorities[i % priorities.length],
                    base.plusHours(i)));
        }
        int[] dupOf = {3, 7, 12, 20};
        for (int d = 0; d < dupOf.length; d++) {
            Ticket original = tickets.get(dupOf[d]);
            tickets.add(new Ticket(
                    String.format("T-DUP-%d", d + 1),
                    original.user(),
                    original.summary(),
                    original.category(),
                    original.priority(),
                    original.createdAt().plusDays(1)));
        }
        return tickets;
    }
}
