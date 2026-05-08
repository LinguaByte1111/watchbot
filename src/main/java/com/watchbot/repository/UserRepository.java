package com.watchbot.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.watchbot.entity.User;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    // JpaRepository gives you these for free:
    // save()       → insert or update
    // findById()   → find by id
    // findAll()    → get all users
    // delete()     → delete a user
    // No code needed, Spring handles everything!
}