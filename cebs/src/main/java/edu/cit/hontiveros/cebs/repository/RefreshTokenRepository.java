package edu.cit.hontiveros.cebs.repository;

import edu.cit.hontiveros.cebs.model.RefreshToken;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    Optional<RefreshToken> findByTokenHash(String tokenHash);

    Optional<RefreshToken> findByJti(String jti);

    List<RefreshToken> findAllByUserIdAndRevokedAtIsNull(UUID userId);

    long deleteByExpiresAtBefore(LocalDateTime cutoff);
}