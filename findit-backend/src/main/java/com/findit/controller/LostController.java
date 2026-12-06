package com.findit.controller;

import com.findit.dto.Dtos.*;
import com.findit.model.User;
import com.findit.service.LostService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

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
    public LostItemView report(@AuthenticationPrincipal User user, @Valid @RequestBody LostItemRequest r) {
        return lost.create(user, r);
    }

    @PostMapping(value = "/{id}/photo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public LostItemView photo(@AuthenticationPrincipal User user, @PathVariable Long id,
                              @RequestParam("photo") MultipartFile photo) {
        return lost.uploadPhoto(user, id, photo);
    }

    @GetMapping("/mine")
    public List<LostItemView> mine(@AuthenticationPrincipal User user) { return lost.mine(user); }

    // ✅ NEW - For everyone to see
    @GetMapping
    public List<LostItemView> all() { return lost.all(); }

    @GetMapping("/{id}/location")
    public LocationView location(@AuthenticationPrincipal User user, @PathVariable Long id) {
        return lost.location(user, id);
    }

    @PostMapping("/{id}/received")
    public LostItemView received(@AuthenticationPrincipal User user, @PathVariable Long id) {
        return lost.received(user, id);
    }
}
