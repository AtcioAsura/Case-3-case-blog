package com.blog.case3blog.repository;

import com.blog.case3blog.model.Post;
import com.blog.case3blog.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PostRepository extends JpaRepository<Post, Long> {
    List<Post> findByAuthorOrderByCreatedAtDesc(User author);
    List<Post> findAllByOrderByCreatedAtDesc();  // Новый метод
}