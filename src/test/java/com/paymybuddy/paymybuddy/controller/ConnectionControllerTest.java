package com.paymybuddy.paymybuddy.controller;

import com.paymybuddy.paymybuddy.model.User;
import com.paymybuddy.paymybuddy.service.UserService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ConnectionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserService userService;

    @Autowired
    private EntityManager entityManager;

    @Test
    void connectionsPage_connecte_afficheLaPage() throws Exception {
        userService.register("Nina", "nina@gmail.com", "motdepasse123");

        mockMvc.perform(get("/connections").with(user("nina@gmail.com")))
                .andExpect(status().isOk())
                .andExpect(view().name("connections"));
    }

    @Test
    void addConnection_valide_redirigeVersTransfer() throws Exception {
        userService.register("Nina", "nina@gmail.com", "motdepasse123");
        userService.register("Paula", "paula@gmail.com", "motdepasse123");

        mockMvc.perform(post("/connections")
                        .param("email", "paula@gmail.com")
                        .with(user("nina@gmail.com"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/transfer"));

        entityManager.flush();
        entityManager.clear();

        List<User> ninaConnections = userService.getConnections("nina@gmail.com");
        assertEquals(1, ninaConnections.size());
        assertEquals("paula@gmail.com", ninaConnections.get(0).getEmail());
        assertTrue(userService.getConnections("paula@gmail.com").isEmpty());
    }

    @Test
    void addConnection_emailInconnu_reaffichePageAvecMessage() throws Exception {
        userService.register("Nina", "nina@gmail.com", "motdepasse123");

        mockMvc.perform(post("/connections")
                        .param("email", "inconnu@gmail.com")
                        .with(user("nina@gmail.com"))
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("connections"))
                .andExpect(model().attribute("error", "Aucun utilisateur avec cette adresse e-mail."));
    }

    @Test
    void addConnection_sonPropreEmail_reaffichePageAvecMessage() throws Exception {
        userService.register("Nina", "nina@gmail.com", "motdepasse123");

        mockMvc.perform(post("/connections")
                        .param("email", "nina@gmail.com")
                        .with(user("nina@gmail.com"))
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("connections"))
                .andExpect(model().attribute("error", "Vous ne pouvez pas vous ajouter vous-même."));
    }

    @Test
    void addConnection_relationDejaExistante_reaffichePageAvecMessage() throws Exception {
        userService.register("Nina", "nina@gmail.com", "motdepasse123");
        userService.register("Paula", "paula@gmail.com", "motdepasse123");
        userService.addConnection(userService.getByEmail("nina@gmail.com").getId(), "paula@gmail.com");

        mockMvc.perform(post("/connections")
                        .param("email", "paula@gmail.com")
                        .with(user("nina@gmail.com"))
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("connections"))
                .andExpect(model().attribute("error", "Cette relation existe déjà."));
    }

    @Test
    void addConnection_sansConnexion_redirigeVersLogin() throws Exception {
        mockMvc.perform(post("/connections")
                        .param("email", "paula@gmail.com")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }
}
