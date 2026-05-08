package com.watchbot.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.watchbot.entity.Comment;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {
    // save(), findById(), findAll(), delete() all available for free
}