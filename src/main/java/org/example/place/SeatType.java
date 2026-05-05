package org.example.place;

public enum SeatType {
    REGULAR("R", 0),
    PREMIUM("P", 5),
    WHEELCHAIR("W", 0),
    NON("_", 0);

    //  charge is the additional fee
    //  when the customer choose a special seat
    private final String displayName;
    private final int charge;

    SeatType(String displayName, int charge) {
        this.displayName = displayName;
        this.charge = charge;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getCharge() {
        return charge;
    }
}
