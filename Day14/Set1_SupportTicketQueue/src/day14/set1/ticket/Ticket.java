package day14.set1.ticket;

import java.time.LocalDateTime;
import java.util.Objects;

public class Ticket {

    private final String ticketNumber;
    private final String user;
    private final String summary;
    private final TicketCategory category;
    private final Priority priority;
    private final LocalDateTime createdAt;
    private boolean resolved;

    public Ticket(String ticketNumber, String user, String summary, TicketCategory category,
                  Priority priority, LocalDateTime createdAt) {
        this.ticketNumber = ticketNumber;
        this.user = user;
        this.summary = summary;
        this.category = category;
        this.priority = priority;
        this.createdAt = createdAt;
    }

    public String ticketNumber() {
        return ticketNumber;
    }

    public String user() {
        return user;
    }

    public String summary() {
        return summary;
    }

    public TicketCategory category() {
        return category;
    }

    public Priority priority() {
        return priority;
    }

    public LocalDateTime createdAt() {
        return createdAt;
    }

    public boolean resolved() {
        return resolved;
    }

    public void resolve() {
        this.resolved = true;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Ticket ticket)) {
            return false;
        }
        return user.equals(ticket.user) && summary.equals(ticket.summary);
    }

    @Override
    public int hashCode() {
        return Objects.hash(user, summary);
    }

    @Override
    public String toString() {
        return ticketNumber + " " + user + " " + priority + " " + summary;
    }
}
