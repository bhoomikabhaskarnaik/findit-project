package com.findit.controller;

import com.findit.dto.Dtos.*;
import com.findit.model.User;
import com.findit.service.VerificationService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/verify")
public class VerifyController {
    private final VerificationService verification;

    public VerifyController(VerificationService verification) {
        this.verification = verification;
    }

    @PostMapping("/start")
    public VerifyState start(@AuthenticationPrincipal User user, @Valid @RequestBody VerifyStartRequest r) {
        return verification.start(user, r);
    }

    @PostMapping("/{sessionId}/answer")
    public VerifyState answer(@AuthenticationPrincipal User user, @PathVariable Long sessionId,
                              @Valid @RequestBody AnswerRequest r) {
        return verification.answer(user, sessionId, r.answer());
    }
}
