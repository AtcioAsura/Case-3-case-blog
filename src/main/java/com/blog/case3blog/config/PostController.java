package com.blog.case3blog.config;

import com.blog.case3blog.model.Comment;
import com.blog.case3blog.model.Post;
import com.blog.case3blog.model.PostStatus;
import com.blog.case3blog.model.Tag;
import com.blog.case3blog.model.User;
import com.blog.case3blog.repository.CommentRepository;
import com.blog.case3blog.repository.PostRepository;
import com.blog.case3blog.repository.TagRepository;
import com.blog.case3blog.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpSession;
import java.util.Optional;

@Controller
public class PostController {

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TagRepository tagRepository;

    // Страница создания поста
    @GetMapping("/create-post")
    public String showCreatePostForm(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");

        if (userId == null) {
            return "redirect:/login";
        }

        return "create-post";
    }

    // Сохранение нового поста
    @PostMapping("/create-post")
    public String createPost(
            @RequestParam String title,
            @RequestParam String content,
            @RequestParam(required = false) String tags,
            @RequestParam(defaultValue = "PUBLIC") String status,
            HttpSession session) {

        Long userId = (Long) session.getAttribute("userId");

        if (userId == null) {
            return "redirect:/login";
        }

        Optional<User> userOpt = userRepository.findById(userId);

        if (userOpt.isPresent()) {
            Post post = new Post();
            post.setTitle(title);
            post.setContent(content);
            post.setAuthor(userOpt.get());
            post.setStatus(PostStatus.valueOf(status));

            // Обработка тегов
            if (tags != null && !tags.trim().isEmpty()) {
                String[] tagNames = tags.split(",");
                for (String tagName : tagNames) {
                    String trimmedName = tagName.trim();
                    if (!trimmedName.isEmpty()) {
                        Tag tag = tagRepository.findByName(trimmedName)
                                .orElseGet(() -> {
                                    Tag newTag = new Tag();
                                    newTag.setName(trimmedName);
                                    return tagRepository.save(newTag);
                                });
                        post.getTags().add(tag);
                    }
                }
            }

            postRepository.save(post);
        }

        return "redirect:/";
    }

    // Просмотр поста
    @GetMapping("/post/{id}")
    public String viewPost(@PathVariable Long id, Model model) {

        Optional<Post> postOpt = postRepository.findById(id);

        if (postOpt.isEmpty()) {
            return "redirect:/";
        }

        Post post = postOpt.get();

        model.addAttribute("post", post);
        model.addAttribute("comments", commentRepository.findByPostOrderByCreatedAtAsc(post));

        return "post";
    }

    // Страница редактирования поста
    @GetMapping("/post/{id}/edit")
    public String showEditForm(@PathVariable Long id,
                               HttpSession session,
                               Model model) {

        Long userId = (Long) session.getAttribute("userId");

        if (userId == null) {
            return "redirect:/login";
        }

        Optional<Post> postOpt = postRepository.findById(id);

        if (postOpt.isEmpty()) {
            return "redirect:/";
        }

        Post post = postOpt.get();

        if (!post.getAuthor().getId().equals(userId)) {
            return "redirect:/post/" + id;
        }

        model.addAttribute("post", post);
        return "edit-post";
    }

    // Обновление поста
    @PostMapping("/post/{id}/edit")
    public String updatePost(@PathVariable Long id,
                             @RequestParam String title,
                             @RequestParam String content,
                             @RequestParam(required = false) String tags,
                             @RequestParam(defaultValue = "PUBLIC") String status,
                             HttpSession session) {

        Long userId = (Long) session.getAttribute("userId");

        if (userId == null) {
            return "redirect:/login";
        }

        Optional<Post> postOpt = postRepository.findById(id);

        if (postOpt.isEmpty()) {
            return "redirect:/";
        }

        Post post = postOpt.get();

        if (!post.getAuthor().getId().equals(userId)) {
            return "redirect:/post/" + id;
        }

        post.setTitle(title);
        post.setContent(content);
        post.setStatus(PostStatus.valueOf(status));

        // Обновление тегов
        post.getTags().clear();
        if (tags != null && !tags.trim().isEmpty()) {
            String[] tagNames = tags.split(",");
            for (String tagName : tagNames) {
                String trimmedName = tagName.trim();
                if (!trimmedName.isEmpty()) {
                    Tag tag = tagRepository.findByName(trimmedName)
                            .orElseGet(() -> {
                                Tag newTag = new Tag();
                                newTag.setName(trimmedName);
                                return tagRepository.save(newTag);
                            });
                    post.getTags().add(tag);
                }
            }
        }

        postRepository.save(post);

        return "redirect:/post/" + id;
    }

    // Удаление поста
    @PostMapping("/post/{id}/delete")
    public String deletePost(@PathVariable Long id,
                             HttpSession session) {

        Long userId = (Long) session.getAttribute("userId");

        if (userId == null) {
            return "redirect:/login";
        }

        Optional<Post> postOpt = postRepository.findById(id);

        if (postOpt.isPresent()) {
            Post post = postOpt.get();
            if (post.getAuthor().getId().equals(userId)) {
                postRepository.delete(post);
            }
        }

        return "redirect:/";
    }


}