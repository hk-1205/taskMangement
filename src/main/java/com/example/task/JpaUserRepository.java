
package com.example.task;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

@Repository
@Primary
public class JpaUserRepository implements UserRepository {

    private final UserJpaRepository userJpaRepository;

    public JpaUserRepository(UserJpaRepository userJpaRepository) {
        this.userJpaRepository = userJpaRepository;
    }

    @Override
    public void save(User user) {
        userJpaRepository.save(user);
    }

    @Override
    public User findById(int id) {
        return userJpaRepository.findById(id).orElse(null);
    }

    @Override
    public User findByEmail(String email) {
        return userJpaRepository.findByEmail(email).orElse(null);
    }
}

