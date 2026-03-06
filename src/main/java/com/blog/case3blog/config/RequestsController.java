package com.blog.case3blog.config;

import com.blog.case3blog.model.AccessRequest;
import com.blog.case3blog.model.User;
import com.blog.case3blog.repository.AccessRequestRepository;
import com.blog.case3blog.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import jakarta.servlet.http.HttpSession;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Controller
public class RequestsController {

    @Autowired
    private AccessRequestRepository accessRequestRepository;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/requests")
    public String showRequests(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");

        if (userId == null) {
            return "redirect:/login";
        }

        Optional<User> userOpt = userRepository.findById(userId);

        if (userOpt.isPresent()) {
            User user = userOpt.get();

            // Запросы к моим постам
            List<AccessRequest> incomingRequests = accessRequestRepository
                    .findByPost_Author(user);
            model.addAttribute("incomingRequests", incomingRequests);

            // Мои запросы
            List<AccessRequest> myRequests = accessRequestRepository
                    .findByRequester(user);
            model.addAttribute("myRequests", myRequests);
        }

        return "requests";
    }

    @PostMapping("/request/{requestId}/approve")
    public String approveRequest(@PathVariable Long requestId, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");

        if (userId == null) {
            return "redirect:/login";
        }

        Optional<AccessRequest> requestOpt = accessRequestRepository.findById(requestId);

        if (requestOpt.isPresent()) {
            AccessRequest request = requestOpt.get();
            // Проверяем, что текущий пользователь - автор поста
            if (request.getPost().getAuthor().getId().equals(userId)) {
                request.setGranted(true);
                request.setGrantedAt(LocalDateTime.now());
                accessRequestRepository.save(request);
            }
        }

        return "redirect:/requests";
    }

    @PostMapping("/request/{requestId}/deny")
    public String denyRequest(@PathVariable Long requestId, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");

        if (userId == null) {
            return "redirect:/login";
        }

        Optional<AccessRequest> requestOpt = accessRequestRepository.findById(requestId);

        if (requestOpt.isPresent()) {
            AccessRequest request = requestOpt.get();
            if (request.getPost().getAuthor().getId().equals(userId)) {
                accessRequestRepository.delete(request);
            }
        }

        return "redirect:/requests";
    }
}