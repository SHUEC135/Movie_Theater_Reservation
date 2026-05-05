package org.example.reservation;

import java.util.Collection;

public interface ReservationRepository {
    void saveAll(Collection<Reservation> reservations);
    Collection<Reservation> loadAll();
}
