package com.paymybuddy.paymybuddy.controller;

import com.paymybuddy.paymybuddy.model.User;
import com.paymybuddy.paymybuddy.service.TransactionService;
import com.paymybuddy.paymybuddy.service.UserService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.hasSize;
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
class TransferControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserService userService;

    @Autowired
    private TransactionService transactionService;

    @Autowired
    private EntityManager entityManager;

        private Integer creerNinaAvecPaulaEnRelation() {
        User nina = userService.register("Nina", "nina@gmail.com", "motdepasse123");
        User paula = userService.register("Paula", "paula@gmail.com", "motdepasse123");
        userService.addConnection(nina.getId(), "paula@gmail.com");
        return paula.getId();
    }

    @Test
    void transferPage_connecte_afficheLaPageAvecLesDonnees() throws Exception {
        Integer paulaId = creerNinaAvecPaulaEnRelation();
        Integer ninaId = userService.getByEmail("nina@gmail.com").getId();
        transactionService.pay(ninaId, paulaId, "Restaurant", new BigDecimal("32.50"));

        mockMvc.perform(get("/transfer").with(user("nina@gmail.com")))
                .andExpect(status().isOk())
                .andExpect(view().name("transfer"))
                .andExpect(model().attribute("connections", hasSize(1)))
                .andExpect(model().attribute("sentTransactions", hasSize(1)))
                .andExpect(model().attribute("receivedTransactions", hasSize(0)));
    }

    @Test
    void pay_valide_redirigeVersTransfer() throws Exception {
        Integer paulaId = creerNinaAvecPaulaEnRelation();

        mockMvc.perform(post("/transfer")
                        .param("receiverId", String.valueOf(paulaId))
                        .param("description", "Restaurant")
                        .param("amount", "32.50")
                        .with(user("nina@gmail.com"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/transfer"));

        entityManager.flush();
        entityManager.clear();

        assertEquals(1, transactionService.getSentTransactions("nina@gmail.com").size());
        assertEquals(1, transactionService.getReceivedTransactions("paula@gmail.com").size());
    }

    @Test
    void pay_destinataireHorsRelations_reaffichePageAvecMessage() throws Exception {
        User nina = userService.register("Nina", "nina@gmail.com", "motdepasse123");
        User paula = userService.register("Paula", "paula@gmail.com", "motdepasse123");

        mockMvc.perform(post("/transfer")
                        .param("receiverId", String.valueOf(paula.getId()))
                        .param("description", "Restaurant")
                        .param("amount", "32.50")
                        .with(user("nina@gmail.com"))
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("transfer"))
                .andExpect(model().attribute("error", "Ce destinataire ne fait pas partie de vos relations."))
                .andExpect(model().attributeExists("connections", "sentTransactions", "receivedTransactions"));

        assertTrue(transactionService.getSentTransactions("nina@gmail.com").isEmpty());
    }

    @Test
    void pay_montantNul_reaffichePageAvecMessage() throws Exception {
        Integer paulaId = creerNinaAvecPaulaEnRelation();

        mockMvc.perform(post("/transfer")
                        .param("receiverId", String.valueOf(paulaId))
                        .param("description", "Restaurant")
                        .param("amount", "0")
                        .with(user("nina@gmail.com"))
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("transfer"))
                .andExpect(model().attribute("error", "Le montant doit être supérieur à 0."));

        assertTrue(transactionService.getSentTransactions("nina@gmail.com").isEmpty());
    }

    @Test
    void pay_sansConnexion_redirigeVersLogin() throws Exception {
        mockMvc.perform(post("/transfer")
                        .param("receiverId", "1")
                        .param("description", "Restaurant")
                        .param("amount", "32.50")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }
}
