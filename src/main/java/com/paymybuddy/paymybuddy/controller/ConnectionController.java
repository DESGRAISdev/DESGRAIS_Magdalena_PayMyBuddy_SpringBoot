package com.paymybuddy.paymybuddy.controller;

import com.paymybuddy.paymybuddy.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ConnectionController {
    private final UserService userService;

    public ConnectionController(UserService userService) {
        this.userService = userService;

    }

    @GetMapping("/connections")
    public String connectionsPage() {
        return "connections";
    }

    @PostMapping("/connections")
    public String addConnection(@RequestParam String email,
                                Authentication authentication,
                                Model model) {
        try {
            Integer userId = userService.getByEmail(authentication.getName()).getId();
            userService.addConnection(userId, email);
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "connections";
        }
        return "redirect:/transfer";
    }
}
