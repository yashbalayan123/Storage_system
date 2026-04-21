package com.drivemini.repository;

import com.drivemini.entity.ShareToken;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ShareTokenRepository extends JpaRepository<ShareToken, String> {
    Optional<ShareToken> findByToken(String token);
}
