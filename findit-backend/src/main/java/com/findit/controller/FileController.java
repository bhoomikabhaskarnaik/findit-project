package com.findit.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/** Serves uploaded photos (display only). */
@RestController
@RequestMapping("/api/files")
public class FileController {
    @Value("${findit.upload-dir}")
    private String uploadDir;

    @GetMapping("/{name:.+}")
    public ResponseEntity<Resource> get(@PathVariable String name) throws IOException {
        Path dir = Paths.get(uploadDir).toAbsolutePath().normalize();
        Path file = dir.resolve(name).normalize();
        if (!file.startsWith(dir) || !Files.exists(file)) return ResponseEntity.notFound().build();
        String type = Files.probeContentType(file);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(type == null ? "application/octet-stream" : type))
                .body(new UrlResource(file.toUri()));
    }
}
