package by.bsuir.coursework.server.service;

import by.bsuir.coursework.common.dto.SeatDto;

import java.util.List;

public final class Pricing {
    private Pricing() {}


    public static int priceVipCents(int basePriceCents) {
        return (int) Math.round(basePriceCents * 1.5);
    }

    public static int priceEconomyCents(int basePriceCents) {
        return (int) Math.round(basePriceCents * 0.85);
    }

    public static int priceStandardCents(int basePriceCents) {
        return basePriceCents;
    }


    public static int seatPriceCents(int basePriceCents, int row, int hallRows) {
        if (hallRows <= 0) return basePriceCents;
        if (row == 1) return priceVipCents(basePriceCents);
        if (row == hallRows) return priceEconomyCents(basePriceCents);
        return priceStandardCents(basePriceCents);
    }

    public static int totalCents(int basePriceCents, int hallRows, List<SeatDto> seats) {
        int total = 0;
        for (SeatDto s : seats) {
            total += seatPriceCents(basePriceCents, s.row, hallRows);
        }
        return total;
    }
}
