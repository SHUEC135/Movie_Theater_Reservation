package org.example.place;

import static org.junit.jupiter.api.Assertions.*;

class HallTest {

    @org.junit.jupiter.api.Test
    void hallInitializationAndSeatAccess() {
        // Arrange
        String hallName = "Main Hall";
        String hallId = "HALL-001";
        int rows = 5;
        int columns = 10;

        // Act
        Hall hall = new Hall(hallName, hallId, rows, columns);

        // Assert
        assertEquals(hallId, hall.getHallId());
        assertEquals(hallName, hall.getName());
        assertEquals(rows, hall.getRows());
        assertEquals(columns, hall.getColumns());

        // Check that all seats are initialized correctly
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < columns; c++) {
                Seat seat = hall.getSeat(r, c);
                assertNotNull(seat, "Seat should not be null");
                assertEquals(hallId, seat.getHallId(), "Seat's hallId should match the Hall's id");
                assertEquals(SeatType.REGULAR, seat.getSeatType(), "Default seat type should be REGULAR");
            }
        }
    }
}

