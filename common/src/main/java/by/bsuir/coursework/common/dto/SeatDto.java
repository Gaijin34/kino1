package by.bsuir.coursework.common.dto;

import java.io.Serializable;

public class SeatDto implements Serializable {
    private static final long serialVersionUID = 1L;

    public int row;
    public int col;

    public SeatDto() {}
    public SeatDto(int row, int col) { this.row = row; this.col = col; }

    @Override
    public String toString() { return "R" + row + "C" + col; }
}
