package org.example.place;

import java.util.Collection;

public interface HallRepository {
    void saveAll(Collection<Hall> halls);
    Collection<Hall> loadAll();
}
