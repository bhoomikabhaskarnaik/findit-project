package com.findit.controller;

import com.findit.dto.Dtos.*;
import com.findit.service.RegisteredItemService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** Public: the finder does not need an account to scan a QR. */
@RestController
@RequestMapping("/api/scan")
public class ScanController {
    private final RegisteredItemService items;

    public ScanController(RegisteredItemService items) {
        this.items = items;
    }

    @GetMapping("/{token}")
    public ScanInfo info(@PathVariable String token) { return items.scanInfo(token); }

    @PostMapping("/{token}")
    public Map<String, String> scan(@PathVariable String token, @RequestBody LocationInput location) {
        return Map.of("message", items.scan(token, location));
    }
}
