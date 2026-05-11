package org.example.token;

import java.util.Collection;

public interface TokenRepository {
    void saveAll(Collection<Token> tokens);
    Collection<Token> loadAll();
}
