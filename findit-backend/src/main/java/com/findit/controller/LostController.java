package com.findit.controller;

import com.findit.dto.Dtos.*;
import com.findit.model.User;
import com.findit.service.LostService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/lost")
public class LostController {
    private final LostService lost;

    public LostController(LostService lost) {
        this.lost = lost;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LostReportResponse report(@AuthenticationPrincipal User user, @Valid @RequestBody LostReportRequest r) {
        return lost.create(user, r);
    }

    @GetMapping("/mine")
    public List<LostReportResponse> mine(@AuthenticationPrincipal User user) { 
        return lost.mine(user); 
    }

    // ✅ NEW - For everyone to see
    @GetMapping
    public List<LostReportResponse> all() { 
        return lost.all(); 
    }

    @GetMapping("/{id}/candidates")
    public LostReportResponse candidates(@AuthenticationPrincipal User user, @PathVariable Long id) {
        return lost.candidates(user, id);
    }
}
