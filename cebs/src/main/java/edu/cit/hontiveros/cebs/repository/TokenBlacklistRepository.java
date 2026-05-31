package edu.cit.hontiveros.cebs.repository;

import edu.cit.hontiveros.cebs.model.TokenBlacklist;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TokenBlacklistRepository extends JpaRepository<TokenBlacklist, UUID> {

    boolean existsByJti(String jti);

    Optional<TokenBlacklist> findByJti(String jti);

    long deleteByExpiresAtBefore(LocalDateTime cutoff);
}