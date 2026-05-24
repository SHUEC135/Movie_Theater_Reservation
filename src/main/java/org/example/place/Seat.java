package org.example.place;

public class Seat {
    private String hallID;
    private int seatRow;
    private int seatColumn;
    private SeatType seatType;

    public Seat(String hallID, int seatRow, int seatColumn, SeatType seatType) {
        this.hallID = hallID;
        this.seatRow = seatRow;
        this.seatColumn = seatColumn;
        this.seatType = seatType;
    }

    public int getSeatRow() {
        return seatRow;
    }

    public int getSeatColumn() {
        return seatColumn;
    }

    public String getHallId() {
        return hallID;
    }

    public SeatType getSeatType() {
        return seatType;
    }
}
