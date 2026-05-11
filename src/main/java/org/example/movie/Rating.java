package org.example.movie;

public enum Rating {
    S(0),
    AGE_7(7),
    AGE_12(12),
    AGE_16(16),
    AGE_18(18);

    private final int minimumAge;

    // Constructor for the enum
    Rating(int minimumAge) {
        this.minimumAge = minimumAge;
    }

    public int getMinimumAge() {
        return minimumAge;
    }
}