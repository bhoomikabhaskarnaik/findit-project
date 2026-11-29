package com.findit.controller;

import com.findit.dto.Dtos.*;
import com.findit.model.User;
import com.findit.service.RegisteredItemService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** QR workflow, owner side (login required). */
@RestController
@RequestMapping("/api/items")
public class ItemController {
    private final RegisteredItemService items;

    public ItemController(RegisteredItemService items) {
        this.items = items;
    }

    @PostMapping
    public RegisteredItemResponse register(@AuthenticationPrincipal User user, @Valid @RequestBody RegisteredItemRequest r) {
        return items.create(user, r);
    }

    @GetMapping
    public List<RegisteredItemResponse> mine(@AuthenticationPrincipal User user) { return items.mine(user); }

    /** QR as PNG. Add ?download=true to make the browser save it as a file. */
    @GetMapping(value = "/{id}/qr", produces = MediaType.IMAGE_PNG_VALUE)
    public ResponseEntity<byte[]> qr(@AuthenticationPrincipal User user, @PathVariable Long id,
                                     @RequestParam(defaultValue = "false") boolean download) {
        ResponseEntity.BodyBuilder b = ResponseEntity.ok().contentType(MediaType.IMAGE_PNG);
        if (download) b.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"findit-qr-" + id + ".png\"");
        return b.body(items.qrImage(user, id));
    }

    @PostMapping("/{id}/received")
    public RegisteredItemResponse received(@AuthenticationPrincipal User user, @PathVariable Long id) {
        return items.markReceived(user, id);
    }
}
