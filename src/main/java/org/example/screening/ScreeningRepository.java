package org.example.screening;


import java.util.Collection;

public interface ScreeningRepository {
    void saveAll(Collection<Screening> screenings);
    Collection<Screening> loadAll();
}
