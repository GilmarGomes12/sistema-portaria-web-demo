package com.ghg.Portaria.domain.usuario;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {
    Optional<PasswordResetToken> findTopByEmailAndUsadoFalseOrderByExpiraEmDesc(String email);
    Optional<PasswordResetToken> findTopByCodigoAndUsadoFalseOrderByExpiraEmDesc(String codigo);
    void deleteAllByEmail(String email);
}
