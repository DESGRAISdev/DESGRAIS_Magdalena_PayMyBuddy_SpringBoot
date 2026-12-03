-- Jeu de données de test.
-- Mot de passe des trois comptes : password123
-- (un hash BCrypt distinct est stocké pour chaque compte)

USE pay_my_buddy;
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE transaction;
TRUNCATE TABLE user_connections;
TRUNCATE TABLE user;
SET FOREIGN_KEY_CHECKS = 1;


INSERT INTO user (username, email, password) VALUES
('Alice Dupont', 'alice@example.com', '$2a$10$9nLx6QbE0X7XHFWh0yqhcOGmiDXQYZ4vGm6T0cTlyKSXVxW5F9XP2'),
('Bob Martin', 'bob@example.com', '$2a$10$8IdJ3ilac/2bcmncKDsLZ.CZZ2auOS31MuR4jRO1JA/ViMSJzPd0S'),
('Charlie Durand', 'charlie@example.com', '$2a$10$yHitbMlUe4vxeGjumCzpJe6QQNW7y6pVdvA5gUJ7mRR7oeQ9zMx/G');

INSERT INTO user_connections (user_id, friend_id) VALUES
(1, 2),
(1, 3),
(2, 3);

INSERT INTO transaction (sender_id, receiver_id, description, amount) VALUES
(1, 2, 'Remboursement restaurant midi', 24.50),
(1, 3, 'Place de cinéma', 12.00),
(2, 3, 'Cadeau commun anniversaire', 35.00);
