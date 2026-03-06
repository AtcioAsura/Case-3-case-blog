package com.blog.case3blog.repository;

import com.blog.case3blog.model.Comment;
import com.blog.case3blog.model.Post;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {
    List<Comment> findByPostOrderByCreatedAtAsc(Post post);
}