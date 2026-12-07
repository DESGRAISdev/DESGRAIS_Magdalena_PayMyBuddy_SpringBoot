package com.paymybuddy.paymybuddy.service;

import com.paymybuddy.paymybuddy.model.User;
import com.paymybuddy.paymybuddy.repository.UserRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class UserServiceTest {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;


    @Test
    void register_enregistreLUtilisateurAvecUnMotDePasseHache() {
        User user = userService.register("Nina", "nina@gmail.com", "motdepasse123");

        assertNotNull(user.getId());
        assertNotEquals("motdepasse123", user.getPassword());
        assertTrue(passwordEncoder.matches("motdepasse123", user.getPassword()));
        assertTrue(userRepository.existsByEmail("nina@gmail.com"));
    }

    @Test
    void register_refuseUnEmailDejaUtilise() {
        userService.register("Nina", "nina@gmail.com", "motdepasse123");

        assertThrows(IllegalArgumentException.class,
                () -> userService.register("Autre", "nina@gmail.com", "autremotdepasse"));
    }


    @Test
    void addConnection_ajouteLaRelation() {
        User user = userService.register("Nina", "nina@gmail.com", "motdepasse123");
        User friend = userService.register("Paula", "paula@gmail.com", "motdepasse123");

        userService.addConnection(user.getId(), "paula@gmail.com");

        User reloaded = userRepository.findById(user.getId()).orElseThrow();
        assertEquals(1, reloaded.getConnections().size());
        assertEquals(friend.getId(), reloaded.getConnections().get(0).getId());
    }

    @Test
    void addConnection_refuseUnEmailInconnu() {
        User user = userService.register("Nina", "nina@gmail.com", "motdepasse123");

        assertThrows(IllegalArgumentException.class,
                () -> userService.addConnection(user.getId(), "inconnu@gmail.com"));
    }

    @Test
    void addConnection_refuseDeSAjouterSoiMeme() {
        User user = userService.register("Nina", "nina@gmail.com", "motdepasse123");

        assertThrows(IllegalArgumentException.class,
                () -> userService.addConnection(user.getId(), "nina@gmail.com"));
    }

    @Test
    void addConnection_refuseUnDoublon() {
        User user = userService.register("Nina", "nina@gmail.com", "motdepasse123");
        userService.register("Paula", "paula@gmail.com", "motdepasse123");

        userService.addConnection(user.getId(), "paula@gmail.com");

        assertThrows(IllegalArgumentException.class,
                () -> userService.addConnection(user.getId(), "paula@gmail.com"));
    }

    @Test
    void encode_donneDesHashDifferentsPourLeMemeMotDePasse() {
        String h1 = passwordEncoder.encode("password123");
        String h2 = passwordEncoder.encode("password123");

        assertNotEquals(h1, h2);
        assertTrue(passwordEncoder.matches("password123", h1));
        assertTrue(passwordEncoder.matches("password123", h2));
    }

    @Autowired
    private EntityManager entityManager;

    @Test
    void updateProfile_modifieLeNom() {
        userService.register("Nina", "nina@gmail.com", "motdepasse123");

        userService.updateProfile("nina@gmail.com", "Nono", "nina@gmail.com");

        entityManager.flush();
        entityManager.clear();

        User reloaded = userRepository.findByEmail("nina@gmail.com").orElseThrow();
        assertEquals("Nono", reloaded.getUsername());
        assertEquals("nina@gmail.com", reloaded.getEmail());
        assertTrue(passwordEncoder.matches("motdepasse123", reloaded.getPassword()));

    }

    @Test
    void updateProfile_modifieLEmail() {
        userService.register("Nina", "nina@gmail.com", "motdepasse123");

        userService.updateProfile("nina@gmail.com", "Nina", "nono@gmail.com");

        entityManager.flush();
        entityManager.clear();

        User reloaded = userRepository.findByEmail("nono@gmail.com").orElseThrow();
        assertEquals("Nina", reloaded.getUsername());
        assertEquals("nono@gmail.com", reloaded.getEmail());
        assertTrue(passwordEncoder.matches("motdepasse123", reloaded.getPassword()));
        assertFalse(userRepository.existsByEmail("nina@gmail.com"));
    }

    @Test
    void updateProfile_emailDejaUtilise() {
        User user = userService.register("Nina", "nina@gmail.com", "motdepasse123");
        User friend = userService.register("Paula", "paula@gmail.com", "motdepasse123");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.updateProfile("nina@gmail.com", "Nina", "paula@gmail.com"));

        assertEquals("Cette adresse e-mail est déjà utilisée.", exception.getMessage());

        entityManager.flush();
        entityManager.clear();

        assertTrue(userRepository.existsByEmail("nina@gmail.com"));
    }

    @Test
    void changePassword_modifieLeMotDePasse() {
        userService.register("Nina", "nina@gmail.com", "motdepasse123");

        userService.changePassword("nina@gmail.com", "motdepasse123", "nouveau456", "nouveau456");

        entityManager.flush();
        entityManager.clear();

        User reloaded = userRepository.findByEmail("nina@gmail.com").orElseThrow();
        assertTrue(passwordEncoder.matches("nouveau456", reloaded.getPassword()));
        assertFalse(passwordEncoder.matches("motdepasse123", reloaded.getPassword()));
        assertNotEquals("nouveau456", reloaded.getPassword());
    }

    @Test
    void changePassword_mauvaisMotDePasseActuel() {
        userService.register("Nina", "nina@gmail.com", "motdepasse123");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.changePassword("nina@gmail.com", "motdepasse126", "nouveau456", "nouveau456"));

        assertEquals("Le mot de passe actuel est incorrect.", exception.getMessage());
        entityManager.flush();
        entityManager.clear();

        User reloaded = userRepository.findByEmail("nina@gmail.com").orElseThrow();
        assertTrue(passwordEncoder.matches("motdepasse123", reloaded.getPassword()));
    }

    @Test
    void changePassword_incoherenceNouveauMotDePasse() {
        userService.register("Nina", "nina@gmail.com", "motdepasse123");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.changePassword("nina@gmail.com", "motdepasse123", "nouveau456", "nouveau"));

        assertEquals("Les deux nouveaux mots de passe ne correspondent pas.", exception.getMessage());
        entityManager.flush();
        entityManager.clear();

        User reloaded = userRepository.findByEmail("nina@gmail.com").orElseThrow();
        assertTrue(passwordEncoder.matches("motdepasse123", reloaded.getPassword()));
    }

    @Test
    void changePassword_nouveauMotDePasseVide() {
        userService.register("Nina", "nina@gmail.com", "motdepasse123");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.changePassword("nina@gmail.com", "motdepasse123", "", ""));

        assertEquals("Le nouveau mot de passe est obligatoire.", exception.getMessage());
        entityManager.flush();
        entityManager.clear();

        User reloaded = userRepository.findByEmail("nina@gmail.com").orElseThrow();
        assertTrue(passwordEncoder.matches("motdepasse123", reloaded.getPassword()));
    }
    @Test
    void changePassword_refuseUnUtilisateurInconnu() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.changePassword("inconnu@gmail.com", "motdepasse123", "nouveau456", "nouveau456"));

        assertEquals("Utilisateur introuvable.", exception.getMessage());
    }
}

