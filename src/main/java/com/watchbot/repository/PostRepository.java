package com.watchbot.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.watchbot.entity.Post;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {
    // save(), findById(), findAll(), delete() all available for free
}