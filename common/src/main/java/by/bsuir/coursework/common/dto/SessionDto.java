package by.bsuir.coursework.common.dto;

import java.io.Serializable;

public class SessionDto implements Serializable {
    private static final long serialVersionUID = 1L;

    public long id;
    public long movieId;
    public String movieTitle;
    public String hallName;
    public int hallRows;
    public int hallCols;
    public String startTimeIso; // yyyy-MM-dd'T'HH:mm
    public int basePriceCents;

    public SessionDto() {}

    public SessionDto(long id, long movieId, String movieTitle, String hallName, int hallRows, int hallCols,
                      String startTimeIso, int basePriceCents) {
        this.id = id;
        this.movieId = movieId;
        this.movieTitle = movieTitle;
        this.hallName = hallName;
        this.hallRows = hallRows;
        this.hallCols = hallCols;
        this.startTimeIso = startTimeIso;
        this.basePriceCents = basePriceCents;
    }

    @Override
    public String toString() {
        return startTimeIso + " — " + movieTitle + " — " + hallName + " — " + (basePriceCents/100.0) + " BYN";
    }
}
