-- Datos iniciales
INSERT INTO profiles (name, description) VALUES 
('ADMIN', 'Administrador del sistema con todos los permisos'),
('USER', 'Usuario estándar con permisos básicos'),
('ACCOUNTANT', 'Contador con acceso a módulos financieros');

-- Insertar usuario admin inicial
INSERT INTO users (username, password_hash, email, full_name, is_active) VALUES 
('admin', '$2a$10$xLFtBIXGtYvAbRqM95JhYez4BdAQHlTGWf7MnM5XpeI2sYfBGhJdO', 'admin@itpc.com', 'Administrador', 1);

-- Asignar perfil admin al usuario admin
INSERT INTO user_profiles (user_id, profile_id) VALUES (1, 1);