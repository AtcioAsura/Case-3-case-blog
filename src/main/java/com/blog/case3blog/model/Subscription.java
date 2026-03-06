package com.blog.case3blog.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "subscriptions", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"subscriber_id", "author_id"})
})
public class Subscription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "subscriber_id", nullable = false)
    private User subscriber;  // Кто подписывается

    @ManyToOne
    @JoinColumn(name = "author_id", nullable = false)
    private User author;      // На кого подписываются

    private LocalDateTime createdAt = LocalDateTime.now();
}