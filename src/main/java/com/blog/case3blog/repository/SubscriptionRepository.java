package com.blog.case3blog.repository;

import com.blog.case3blog.model.Subscription;
import com.blog.case3blog.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {
    Optional<Subscription> findBySubscriberAndAuthor(User subscriber, User author);
    List<Subscription> findBySubscriber(User subscriber);
    List<Subscription> findByAuthor(User author);
    boolean existsBySubscriberAndAuthor(User subscriber, User author);
}