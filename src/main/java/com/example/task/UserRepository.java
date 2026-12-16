
package com.example.task;

public interface UserRepository {

    void save(User user);

    User findById(int id);

    User findByEmail(String email);
}

