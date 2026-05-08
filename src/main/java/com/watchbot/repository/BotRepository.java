package com.watchbot.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.watchbot.entity.Bot;

@Repository
public interface BotRepository extends JpaRepository<Bot, Long> {
    // same as UserRepository
    // save(), findById(), findAll(), delete() all available for free
}