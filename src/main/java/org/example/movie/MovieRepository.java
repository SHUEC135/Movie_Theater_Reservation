package org.example.movie;


import java.util.Collection;

public interface MovieRepository {
    void saveAll(Collection<Movie> movies);
    Collection<Movie> loadAll();
}
