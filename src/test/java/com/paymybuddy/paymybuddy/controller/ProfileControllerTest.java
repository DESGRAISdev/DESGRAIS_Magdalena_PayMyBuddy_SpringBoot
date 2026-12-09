package com.paymybuddy.paymybuddy.controller;

import com.paymybuddy.paymybuddy.model.User;
import com.paymybuddy.paymybuddy.repository.UserRepository;
import com.paymybuddy.paymybuddy.service.UserService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ProfileControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EntityManager entityManager;


    @Test
    void profilePage_connecte_afficheNomEtEmailSansMotDePasse() throws Exception {
        userService.register("Nina", "nina@gmail.com", "motdepasse123");

        mockMvc.perform(get("/profile").with(user("nina@gmail.com")))
                .andExpect(status().isOk())
                .andExpect(view().name("profile"))
                .andExpect(model().attribute("username", "Nina"))
                .andExpect(model().attribute("email", "nina@gmail.com"))
                .andExpect(model().attributeDoesNotExist("password"));
    }


    @Test
    void updateProfile_nomModifie_redirigeVersProfileAvecMessage() throws Exception {
        userService.register("Nina", "nina@gmail.com", "motdepasse123");

        mockMvc.perform(post("/profile")
                        .param("username", "Nono")
                        .param("email", "nina@gmail.com")
                        .with(user("nina@gmail.com"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/profile"))
                .andExpect(flash().attribute("success", "Votre profil a été mis à jour."));

        entityManager.flush();
        entityManager.clear();

        assertEquals("Nono", userService.getByEmail("nina@gmail.com").getUsername());
    }

    @Test
    void updateProfile_emailModifie_redirigeVersLoginAvecMessage() throws Exception {
        userService.register("Nina", "nina@gmail.com", "motdepasse123");

        mockMvc.perform(post("/profile")
                        .param("username", "Nina")
                        .param("email", "nono@gmail.com")
                        .with(user("nina@gmail.com"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?emailChanged"));

        entityManager.flush();
        entityManager.clear();

        assertTrue(userRepository.existsByEmail("nono@gmail.com"));
        assertFalse(userRepository.existsByEmail("nina@gmail.com"));
    }

    @Test
    void updateProfile_emailDejaPris_reaffichePageAvecMessageEtValeursSaisies() throws Exception {
        userService.register("Nina", "nina@gmail.com", "motdepasse123");
        userService.register("Paula", "paula@gmail.com", "motdepasse123");

        mockMvc.perform(post("/profile")
                        .param("username", "Nina")
                        .param("email", "paula@gmail.com")
                        .with(user("nina@gmail.com"))
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("profile"))
                .andExpect(model().attribute("error", "Cette adresse e-mail est déjà utilisée."))
                .andExpect(model().attribute("username", "Nina"))
                .andExpect(model().attribute("email", "paula@gmail.com"));

        assertTrue(userRepository.existsByEmail("nina@gmail.com"));
    }

    @Test
    void updateProfile_emailVide_reaffichePageAvecMessage() throws Exception {
        userService.register("Nina", "nina@gmail.com", "motdepasse123");

        mockMvc.perform(post("/profile")
                        .param("username", "Nina")
                        .param("email", "")
                        .with(user("nina@gmail.com"))
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("profile"))
                .andExpect(model().attribute("error", "L'adresse e-mail est obligatoire."));
    }


    @Test
    void passwordPage_connecte_afficheLaPage() throws Exception {
        userService.register("Nina", "nina@gmail.com", "motdepasse123");

        mockMvc.perform(get("/profile/password").with(user("nina@gmail.com")))
                .andExpect(status().isOk())
                .andExpect(view().name("change-password"));
    }

    @Test
    void changePassword_valide_redirigeVersLoginAvecMessage() throws Exception {
        userService.register("Nina", "nina@gmail.com", "motdepasse123");

        mockMvc.perform(post("/profile/password")
                        .param("oldPassword", "motdepasse123")
                        .param("newPassword", "nouveau456")
                        .param("confirmPassword", "nouveau456")
                        .with(user("nina@gmail.com"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?passwordChanged"));

        entityManager.flush();
        entityManager.clear();

        User reloaded = userRepository.findByEmail("nina@gmail.com").orElseThrow();
        assertTrue(passwordEncoder.matches("nouveau456", reloaded.getPassword()));
        assertFalse(passwordEncoder.matches("motdepasse123", reloaded.getPassword()));
    }

    @Test
    void changePassword_ancienIncorrect_reaffichePageAvecMessage() throws Exception {
        userService.register("Nina", "nina@gmail.com", "motdepasse123");

        mockMvc.perform(post("/profile/password")
                        .param("oldPassword", "mauvais")
                        .param("newPassword", "nouveau456")
                        .param("confirmPassword", "nouveau456")
                        .with(user("nina@gmail.com"))
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("change-password"))
                .andExpect(model().attribute("error", "Le mot de passe actuel est incorrect."));

        User reloaded = userRepository.findByEmail("nina@gmail.com").orElseThrow();
        assertTrue(passwordEncoder.matches("motdepasse123", reloaded.getPassword()));
    }

    @Test
    void changePassword_confirmationDifferente_reaffichePageAvecMessage() throws Exception {
        userService.register("Nina", "nina@gmail.com", "motdepasse123");

        mockMvc.perform(post("/profile/password")
                        .param("oldPassword", "motdepasse123")
                        .param("newPassword", "nouveau456")
                        .param("confirmPassword", "autre789")
                        .with(user("nina@gmail.com"))
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("change-password"))
                .andExpect(model().attribute("error", "Les deux nouveaux mots de passe ne correspondent pas."));
    }

    @Test
    void profile_sansConnexion_redirigeVersLogin() throws Exception {
        mockMvc.perform(get("/profile"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void changePassword_sansConnexion_redirigeVersLogin() throws Exception {
        mockMvc.perform(post("/profile/password")
                        .param("oldPassword", "motdepasse123")
                        .param("newPassword", "nouveau456")
                        .param("confirmPassword", "nouveau456")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }
}
