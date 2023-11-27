package com.springsecutiry.Secure.repository;

import com.springsecutiry.Secure.entity.Post;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PostRepository extends JpaRepository<Post,Integer> {
}
