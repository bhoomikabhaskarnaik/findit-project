package com.findit.controller;

import com.findit.dto.Dtos.*;
import com.findit.model.User;
import com.findit.service.FoundService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/found")
public class FoundController {
    private final FoundService found;

    public FoundController(FoundService found) {
        this.found = found;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FoundItemView report(@AuthenticationPrincipal User user, @Valid @RequestBody FoundItemRequest r) {
        return found.create(user, r);
    }

    @PostMapping(value = "/{id}/photo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public FoundItemView photo(@AuthenticationPrincipal User user, @PathVariable Long id,
                               @RequestParam("photo") MultipartFile photo) {
        return found.uploadPhoto(user, id, photo);
    }

    @GetMapping("/mine")
    public List<FoundItemView> mine(@AuthenticationPrincipal User user) { return found.mine(user); }

    // ✅ NEW - For everyone to see
    @GetMapping
    public List<FoundItemView> all() { return found.all(); }

    /** Location is revealed only after the quiz is passed. */
    @GetMapping("/{id}/location")
    public LocationView location(@AuthenticationPrincipal User user, @PathVariable Long id) {
        return found.location(user, id);
    }

    @PostMapping("/{id}/received")
    public FoundItemView received(@AuthenticationPrincipal User user, @PathVariable Long id) {
        return found.received(user, id);
    }
}
