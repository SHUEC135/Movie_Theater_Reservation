package org.example.place;

public class Seat {
    private String hallID;
    private int row;
    private int column;
    private SeatType seatType;

    public Seat(String hallID, int row, int column, SeatType seatType) {
        this.hallID = hallID;
        this.row = row;
        this.column = column;
        this.seatType = seatType;
    }

    public int getRow() {
        return row;
    }

    public int getColumn() {
        return column;
    }

    public SeatType getSeatType() {
        return seatType;
    }
}
