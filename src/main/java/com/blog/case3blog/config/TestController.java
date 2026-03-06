package com.blog.case3blog.config;

import com.blog.case3blog.model.User;
import com.blog.case3blog.repository.UserRepository;
import com.blog.case3blog.repository.PostRepository;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class TestController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PostRepository postRepository;  // 👈 теперь работает

    @GetMapping("/test-users")
    public String testUsers() {
        List<User> users = userRepository.findAll();
        return "Найдено пользователей: " + users.size();
    }

    @GetMapping("/test-posts")
    public String testPosts() {
        return "Найдено постов: " + postRepository.count();
    }

    @GetMapping("/test-post/{id}")
    public String testPost(@PathVariable Long id) {
        return postRepository.findById(id)
                .map(post -> "Пост найден: " + post.getTitle())
                .orElse("Пост не найден");
    }
}