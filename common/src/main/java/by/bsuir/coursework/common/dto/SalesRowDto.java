package by.bsuir.coursework.common;

import java.io.Serializable;

public class SalesRowDto implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String day;
    private final int tickets;
    private final int revenueCents;

    public SalesRowDto(String day, int tickets, int revenueCents) {
        this.day = day;
        this.tickets = tickets;
        this.revenueCents = revenueCents;
    }

    public String getDay() {
        return day;
    }

    public int getTickets() {
        return tickets;
    }

    public int getRevenueCents() {
        return revenueCents;
    }
}