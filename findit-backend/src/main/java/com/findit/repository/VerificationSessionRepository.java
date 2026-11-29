package com.findit.repository;

import com.findit.model.FoundItem;
import com.findit.model.User;
import com.findit.model.VerificationSession;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface VerificationSessionRepository extends JpaRepository<VerificationSession, Long> {
    Optional<VerificationSession> findByUserAndFoundItem(User user, FoundItem foundItem);
}
