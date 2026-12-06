package com.findit.service;

import com.findit.dto.Dtos.*;
import com.findit.model.LostReport;
import com.findit.model.User;
import com.findit.repository.LostReportRepository;
import com.findit.util.Errors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Owner side of the matching workflow: report a lost item and get the top 2 candidates. */
@Service
@Transactional
public class LostService {
    private final LostReportRepository repo;
    private final MatchingService matching;
    private final FoundService foundService;

    public LostService(LostReportRepository repo, MatchingService matching, FoundService foundService) {
        this.repo = repo;
        this.matching = matching;
        this.foundService = foundService;
    }

    public LostReportResponse create(User owner, LostReportRequest r) {
        LostReport l = new LostReport();
        l.setOwner(owner);
        l.setName(r.name().trim());
        l.setCategory(r.category().trim());
        l.setBrand(r.brand());
        l.setColour(r.colour());
        l.setDescription(r.description().trim());
        l.setFeatures(r.features());
        repo.save(l);
        return toResponse(l);
    }

    @Transactional(readOnly = true)
    public List<LostReportResponse> mine(User owner) {
        return repo.findByOwnerOrderByCreatedAtDesc(owner).stream().map(this::toResponse).toList();
    }

    // ✅ NEW - For everyone to see
    @Transactional(readOnly = true)
    public List<LostReportResponse> all() {
        return repo.findAll().stream().map(this::toResponse).toList();
    }

    /** Recomputed each time, so new found items can show up later. */
    @Transactional(readOnly = true)
    public LostReportResponse candidates(User owner, Long id) {
        LostReport l = repo.findById(id).orElseThrow(() -> Errors.notFound("Report not found"));
        if (!l.getOwner().getId().equals(owner.getId())) throw Errors.forbidden("Not your report");
        return toResponse(l);
    }

    private LostReportResponse toResponse(LostReport l) {
        List<FoundItemView> candidates = l.getStatus() == LostReport.Status.OPEN
                ? matching.topCandidates(l).stream().map(f -> foundService.toView(f, false)).toList()
                : List.of();
        return new LostReportResponse(l.getId(), l.getName(), l.getCategory(), l.getBrand(), l.getColour(),
                l.getDescription(), l.getFeatures(), l.getStatus().name(), l.getCreatedAt(), candidates);
    }
}
