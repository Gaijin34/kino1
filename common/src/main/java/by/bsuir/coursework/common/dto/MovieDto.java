package by.bsuir.coursework.common.dto;

import java.io.Serializable;

public class MovieDto implements Serializable {
    private static final long serialVersionUID = 1L;

    public long id;
    public String title;
    public int durationMin;
    public String rating;
    public String description;
    public String posterPath;

    public MovieDto() {}

    public MovieDto(long id, String title, int durationMin, String rating, String description, String posterPath) {
        this.id = id;
        this.title = title;
        this.durationMin = durationMin;
        this.rating = rating;
        this.description = description;
        this.posterPath = posterPath;
    }

    @Override
    public String toString() {
        return title + " (" + durationMin + " мин, " + rating + ")";
    }
}
