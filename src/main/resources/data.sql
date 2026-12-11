-- INSERT IGNORE: si al reiniciar la app ya existen (mismo id), no falla ni duplica.
INSERT IGNORE INTO games (id, name, logo_url) VALUES
(1, 'Genshin Impact', NULL),
(2, 'League of Legends', NULL),
(3, 'Fortnite', NULL),
(4, 'Valorant', NULL);

INSERT IGNORE INTO characters (id, name, description, image_url, game_id) VALUES
(1, 'Hu Tao',  'Directora de la funeraria Wangsheng del puerto de Liyue.', NULL, 1),
(2, 'Zhongli', 'Consultor de la funeraria Wangsheng y antiguo arconte Geo.', NULL, 1),
(3, 'Jinx',    'Criminal impulsiva y caótica de Zaun.', NULL, 2),
(4, 'Jax',     'Maestro de armas que usa una farola como arma.', NULL, 2),
(5, 'Jonesy',  'Personaje principal del modo Battle Royale.', NULL, 3),
(6, 'Jett',    'Duelista coreana que controla el viento.', NULL, 4);

INSERT IGNORE INTO roles (id, name, display_name, description) VALUES
(1, 'ROLE_ADMIN', 'Administrator', 'Gestiona los usuarios'),
(2, 'ROLE_USER', 'User', 'Usuario estándar: gestiona sus personajes');

INSERT IGNORE INTO users (id, email, password_hash, active, account_non_locked, last_password_change, password_expires_at, failed_login_attempts, email_verified, must_change_password) VALUES
(1, 'admin@app.local', 'PEGA_EL_HASH', TRUE, TRUE, NOW(), DATE_ADD(NOW(), INTERVAL 3 MONTH), 0, TRUE, FALSE),
(2, 'jdoe@app.local', 'PEGA_EL_HASH', TRUE, TRUE, NOW(), DATE_ADD(NOW(), INTERVAL 3 MONTH), 0, TRUE, FALSE),
(3, 'maria@app.local', 'PEGA_EL_HASH', TRUE, TRUE, NOW(), DATE_ADD(NOW(), INTERVAL 3 MONTH), 0, TRUE, FALSE);

INSERT IGNORE INTO user_roles (user_id, role_id) VALUES (1, 1), (2, 2), (3, 2);

INSERT IGNORE INTO user_profiles (user_id, first_name, last_name, locale) VALUES
(1, 'Admin', 'VaultTC', 'es_ES'),
(2, 'John', 'Doe', 'es_ES'),
(3, 'María', 'García', 'es_ES');