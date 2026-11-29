package com.findit.repository;

import com.findit.model.RegisteredItem;
import com.findit.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface RegisteredItemRepository extends JpaRepository<RegisteredItem, Long> {
    List<RegisteredItem> findByOwnerOrderByCreatedAtDesc(User owner);
    Optional<RegisteredItem> findByQrToken(String qrToken);
}
