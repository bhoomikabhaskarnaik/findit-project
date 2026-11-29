package com.findit.repository;

import com.findit.model.LostReport;
import com.findit.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface LostReportRepository extends JpaRepository<LostReport, Long> {
    List<LostReport> findByOwnerOrderByCreatedAtDesc(User owner);
}
