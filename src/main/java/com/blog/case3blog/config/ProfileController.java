package com.blog.case3blog.config;

import com.blog.case3blog.model.Post;
import com.blog.case3blog.model.Subscription;
import com.blog.case3blog.model.User;
import com.blog.case3blog.repository.PostRepository;
import com.blog.case3blog.repository.SubscriptionRepository;
import com.blog.case3blog.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;
import java.util.List;
import java.util.Optional;

@Controller
public class ProfileController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    @GetMapping("/profile/{username}")
    public String profile(@PathVariable String username,
                          HttpSession session,
                          Model model) {

        Optional<User> userOpt = userRepository.findByUsername(username);

        if (userOpt.isEmpty()) {
            return "redirect:/";
        }

        User profileUser = userOpt.get();
        Long currentUserId = (Long) session.getAttribute("userId");

        List<Post> userPosts = postRepository.findByAuthorOrderByCreatedAtDesc(profileUser);

        boolean isSubscribed = false;
        if (currentUserId != null) {
            Optional<User> currentUserOpt = userRepository.findById(currentUserId);
            if (currentUserOpt.isPresent()) {
                isSubscribed = subscriptionRepository
                        .existsBySubscriberAndAuthor(currentUserOpt.get(), profileUser);
            }
        }

        long subscribersCount = subscriptionRepository.findByAuthor(profileUser).size();
        long subscriptionsCount = subscriptionRepository.findBySubscriber(profileUser).size();

        model.addAttribute("profileUser", profileUser);
        model.addAttribute("posts", userPosts);
        model.addAttribute("isSubscribed", isSubscribed);
        model.addAttribute("subscribersCount", subscribersCount);
        model.addAttribute("subscriptionsCount", subscriptionsCount);
        model.addAttribute("isOwnProfile",
                currentUserId != null && currentUserId.equals(profileUser.getId()));

        return "profile";
    }

    @PostMapping("/subscribe/{username}")
    public String subscribe(@PathVariable String username, HttpSession session) {

        Long currentUserId = (Long) session.getAttribute("userId");

        if (currentUserId == null) {
            return "redirect:/login";
        }

        Optional<User> currentUserOpt = userRepository.findById(currentUserId);
        Optional<User> authorOpt = userRepository.findByUsername(username);

        if (currentUserOpt.isPresent() && authorOpt.isPresent()
                && !currentUserId.equals(authorOpt.get().getId())) {

            User subscriber = currentUserOpt.get();
            User author = authorOpt.get();

            Optional<Subscription> existingSub = subscriptionRepository
                    .findBySubscriberAndAuthor(subscriber, author);

            if (existingSub.isEmpty()) {
                Subscription subscription = new Subscription();
                subscription.setSubscriber(subscriber);
                subscription.setAuthor(author);
                subscriptionRepository.save(subscription);
            }
        }

        return "redirect:/profile/" + username;
    }

    @PostMapping("/unsubscribe/{username}")
    public String unsubscribe(@PathVariable String username, HttpSession session) {

        Long currentUserId = (Long) session.getAttribute("userId");

        if (currentUserId == null) {
            return "redirect:/login";
        }

        Optional<User> currentUserOpt = userRepository.findById(currentUserId);
        Optional<User> authorOpt = userRepository.findByUsername(username);

        if (currentUserOpt.isPresent() && authorOpt.isPresent()) {
            User subscriber = currentUserOpt.get();
            User author = authorOpt.get();

            Optional<Subscription> existingSub = subscriptionRepository
                    .findBySubscriberAndAuthor(subscriber, author);

            existingSub.ifPresent(subscriptionRepository::delete);
        }

        return "redirect:/profile/" + username;
    }

    @GetMapping("/feed")
    public String feed(HttpSession session, Model model) {

        Long currentUserId = (Long) session.getAttribute("userId");

        if (currentUserId == null) {
            return "redirect:/login";
        }

        Optional<User> currentUserOpt = userRepository.findById(currentUserId);

        if (currentUserOpt.isPresent()) {
            User currentUser = currentUserOpt.get();

            List<Subscription> subscriptions = subscriptionRepository
                    .findBySubscriber(currentUser);

            List<Post> feedPosts = subscriptions.stream()
                    .flatMap(sub -> postRepository
                            .findByAuthorOrderByCreatedAtDesc(sub.getAuthor()).stream())
                    .sorted((p1, p2) -> p2.getCreatedAt().compareTo(p1.getCreatedAt()))
                    .toList();

            model.addAttribute("posts", feedPosts);
        }

        return "feed";
    }
    @GetMapping("/profile/id/{id}")
    public String profileById(@PathVariable Long id,
                              HttpSession session,
                              Model model) {

        Optional<User> userOpt = userRepository.findById(id);

        if (userOpt.isEmpty()) {
            return "redirect:/";
        }

        User user = userOpt.get();
        return profile(user.getUsername(), session, model);
    }
}