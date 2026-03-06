package com.blog.case3blog.repository;

import com.blog.case3blog.model.AccessRequest;
import com.blog.case3blog.model.Post;
import com.blog.case3blog.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface AccessRequestRepository extends JpaRepository<AccessRequest, Long> {
    Optional<AccessRequest> findByPostAndRequester(Post post, User requester);
    List<AccessRequest> findByPost_Author(User author);
    List<AccessRequest> findByRequester(User requester);
    boolean existsByPostAndRequester(Post post, User requester);
}