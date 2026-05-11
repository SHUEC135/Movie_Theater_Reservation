package org.example.reservation;

public class Reservation {
    public final String reservationId;
    public final String userId;
    public final String screeningId;
    public final int row;
    public final int column;

    public Reservation(String reservationId, String userId, String screeningId, int row, int column) {
        this.reservationId = reservationId;
        this.userId = userId;
        this.screeningId = screeningId;
        this.row = row;
        this.column = column;
    }

    public String getScreeningId() {
        return screeningId;
    }

    public String getUserId() {
        return userId;
    }

    public int getRowNumber() {
        return row;
    }

    public int getColumnNumber() {
        return column;
    }

    public  String getReservationId() {
        return reservationId;
    }

}
