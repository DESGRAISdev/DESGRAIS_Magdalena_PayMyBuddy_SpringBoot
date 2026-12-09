package com.paymybuddy.paymybuddy.controller;

import com.paymybuddy.paymybuddy.repository.UserRepository;
import com.paymybuddy.paymybuddy.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Test
    void register_valide_redirigeVersLogin() throws Exception {
        mockMvc.perform(post("/register")
                        .param("username", "Nina")
                        .param("email", "nina@gmail.com")
                        .param("password", "motdepasse123")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        assertTrue(userRepository.existsByEmail("nina@gmail.com"));
    }

    @Test
    void register_emailDejaUtilise_reaffichePageAvecMessage() throws Exception {
        userService.register("Nina", "nina@gmail.com", "motdepasse123");

        mockMvc.perform(post("/register")
                        .param("username", "Autre")
                        .param("email", "nina@gmail.com")
                        .param("password", "autremotdepasse")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("register"))
                .andExpect(model().attribute("error", "Cette adresse e-mail est déjà utilisée."));
    }

    @Test
    void register_sansEmail_renvoieUneErreur400() throws Exception {
        mockMvc.perform(post("/register")
                        .param("username", "Nina")
                        .param("password", "motdepasse123")
                        .with(csrf()))
                .andExpect(status().isBadRequest());
    }
}
