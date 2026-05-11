package org.example.place;

public class Hall {
    private final String name;
    private final String hallId;
    private final Seat[][] seats;

    public Hall(String name, String hallId, int rows, int columns) {
        this.name = name;
        this.hallId = hallId;
        this.seats = new Seat[rows][columns];
//        Seat defaultSeat = new Seat(hallId,"A", 1, SeatType.STANDARD);
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < columns; c++) {
                seats[r][c] = new Seat(hallId, r, c, SeatType.REGULAR);
            }
        }
    }

    public String getHallId() {
        return hallId;
    }
    public String getName() { return name; }
    public Seat getSeat(int row, int column) {
        return seats[row][column];
    }
    public SeatType getSeatType(int row, int column) {
        return seats[row][column].getSeatType();
    }
    public int getRows() {
        return seats.length;
    }
    public int getColumns() {
        return seats[0].length;
    }
}


