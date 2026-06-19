-- Corrige o hash BCrypt do usuário admin inicial
-- O hash na V1 era inválido. Esta migration corrige para senha: Admin@123
UPDATE usuarios
SET senha = '$2b$12$iWsNm4Qd8.oN37bX/NxLk.6gezHKgf/.fMnwd1aCa7f49pOro.jXC'
WHERE email = 'admin@portaria.local';
