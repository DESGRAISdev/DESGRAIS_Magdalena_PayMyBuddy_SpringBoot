package com.paymybuddy.paymybuddy.service;

import com.paymybuddy.paymybuddy.model.User;
import com.paymybuddy.paymybuddy.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User register(String username, String email, String rawPassword) {
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Cette adresse e-mail est déjà utilisée.");
        }
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(rawPassword));
        return userRepository.save(user);
    }

    @Transactional
    public void addConnection(Integer userId, String friendEmail) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable."));
        User friend = userRepository.findByEmail(friendEmail)
                .orElseThrow(() -> new IllegalArgumentException("Aucun utilisateur avec cette adresse e-mail."));

        if (friend.getId().equals(user.getId())) {
            throw new IllegalArgumentException("Vous ne pouvez pas vous ajouter vous-même.");
        }
        if (user.getConnections().contains(friend)) {
            throw new IllegalArgumentException("Cette relation existe déjà.");
        }
        user.getConnections().add(friend);
    }
    @Transactional(readOnly = true)
    public User getByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable."));
    }
    @Transactional(readOnly = true)
    public List<User> getConnections(String email) {
        return new ArrayList<>(getByEmail(email).getConnections());
    }

    @Transactional
    public User updateProfile(String currentEmail, String newUsername, String newEmail) {
        User user = userRepository.findByEmail(currentEmail)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable."));

        if (newEmail == null || newEmail.isBlank()) {
            throw new IllegalArgumentException("L'adresse e-mail est obligatoire.");
        }
        if (!newEmail.equalsIgnoreCase(currentEmail) && userRepository.existsByEmail(newEmail)) {
            throw new IllegalArgumentException("Cette adresse e-mail est déjà utilisée.");
        }
        user.setUsername(newUsername);
        user.setEmail(newEmail);
        return userRepository.save(user);
    }

    @Transactional
    public void changePassword(String email, String oldPassword,
                               String newPassword, String confirmPassword) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur introuvable."));

        if (oldPassword == null || !passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new IllegalArgumentException("Le mot de passe actuel est incorrect.");
        }
        if (newPassword == null || newPassword.isBlank()) {
            throw new IllegalArgumentException("Le nouveau mot de passe est obligatoire.");
        }
        if (!newPassword.equals(confirmPassword)) {
            throw new IllegalArgumentException("Les deux nouveaux mots de passe ne correspondent pas.");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
    }
}
