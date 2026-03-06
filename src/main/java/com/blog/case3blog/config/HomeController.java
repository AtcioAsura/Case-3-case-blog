package com.blog.case3blog.config;

import com.blog.case3blog.model.Post;
import com.blog.case3blog.model.Tag;
import com.blog.case3blog.repository.PostRepository;
import com.blog.case3blog.repository.TagRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;
import java.util.Optional;

@Controller
public class HomeController {

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private TagRepository tagRepository;

    @GetMapping("/")
    public String home(Model model) {
        List<Post> posts = postRepository.findAllByOrderByCreatedAtDesc();
        model.addAttribute("posts", posts);
        model.addAttribute("tags", tagRepository.findAll());
        return "index";
    }

    @GetMapping("/tag/{tagName}")
    public String postsByTag(@PathVariable String tagName, Model model) {
        Optional<Tag> tagOpt = tagRepository.findByName(tagName);

        if (tagOpt.isPresent()) {
            Tag tag = tagOpt.get();
            List<Post> posts = tag.getPosts();
            posts.sort((p1, p2) -> p2.getCreatedAt().compareTo(p1.getCreatedAt()));
            model.addAttribute("posts", posts);
            model.addAttribute("currentTag", tagName);
        } else {
            model.addAttribute("posts", List.of());
        }

        model.addAttribute("tags", tagRepository.findAll());
        return "index";
    }
}