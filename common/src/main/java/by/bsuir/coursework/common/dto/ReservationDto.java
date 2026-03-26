package by.bsuir.coursework.common.dto;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class ReservationDto implements Serializable {
    private static final long serialVersionUID = 1L;

    public long id;
    public long sessionId;
    public String sessionStartIso;
    public String movieTitle;
    public String status; // CREATED, PAID, CANCELED, REFUNDED
    public int totalPriceCents;
    public List<SeatDto> seats = new ArrayList<SeatDto>();

    public ReservationDto() {}

    @Override
    public String toString() {
        return "#" + id + " | " + movieTitle + " | " + sessionStartIso + " | " + status + " | " + (totalPriceCents/100.0) + " BYN";
    }
}
