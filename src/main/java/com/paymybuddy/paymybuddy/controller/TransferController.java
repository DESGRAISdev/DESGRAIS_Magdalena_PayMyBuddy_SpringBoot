package com.paymybuddy.paymybuddy.controller;

import com.paymybuddy.paymybuddy.service.TransactionService;
import com.paymybuddy.paymybuddy.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;

@Controller
public class TransferController {

    private final UserService userService;
    private final TransactionService transactionService;

    public TransferController(UserService userService, TransactionService transactionService) {
        this.userService = userService;
        this.transactionService = transactionService;
    }

    @GetMapping("/transfer")
    public String transferPage(Authentication authentication, Model model) {
        fillModel(authentication, model);
        return "transfer";
    }

    @PostMapping("/transfer")
    public String pay(@RequestParam Integer receiverId,
                      @RequestParam String description,
                      @RequestParam BigDecimal amount,
                      Authentication authentication,
                      Model model) {
        Integer senderId = userService.getByEmail(authentication.getName()).getId();
        try {
            transactionService.pay(senderId, receiverId, description, amount);
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            fillModel(authentication, model);
            return "transfer";
        }
        return "redirect:/transfer";
    }

    private void fillModel(Authentication authentication, Model model) {
        String email = authentication.getName();
        model.addAttribute("connections", userService.getConnections(email));
        model.addAttribute("sentTransactions", transactionService.getSentTransactions(email));
        model.addAttribute("receivedTransactions", transactionService.getReceivedTransactions(email));
    }
}
