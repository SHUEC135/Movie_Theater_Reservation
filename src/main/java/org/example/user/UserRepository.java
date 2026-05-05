package org.example.user;

import java.util.Collection;

public interface UserRepository {
    void saveAll(Collection<User> users);
    Collection<User> loadAll();
}
