package com.findit.repository;

import com.findit.model.FoundItem;
import com.findit.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FoundItemRepository extends JpaRepository<FoundItem, Long> {
    List<FoundItem> findByStatus(FoundItem.Status status);
    List<FoundItem> findByFinderOrderByCreatedAtDesc(User finder);
}
