package com.findit.service;

import com.findit.dto.Dtos.*;
import com.findit.model.*;
import com.findit.repository.FoundItemRepository;
import com.findit.repository.LostReportRepository;
import com.findit.repository.VerificationSessionRepository;
import com.findit.util.Errors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Ownership quiz rules:
 *  - total attempts = floor(Q / 2)  (Q = number of questions, at least 2 so attempts >= 1)
 *  - a wrong answer immediately ends the current attempt; the next attempt restarts from question 1
 *  - all questions correct -> VERIFIED and the location is unlocked
 *  - correct answers are checked here on the server and are never sent to the frontend
 */
@Service
@Transactional
public class VerificationService {
    private final VerificationSessionRepository sessions;
    private final LostReportRepository lostRepo;
    private final FoundItemRepository foundRepo;
    private final MatchingService matching;
    private final NotificationService notifications;

    public VerificationService(VerificationSessionRepository sessions, LostReportRepository lostRepo, FoundItemRepository foundRepo, MatchingService matching, NotificationService notifications) {
        this.sessions = sessions;
        this.lostRepo = lostRepo;
        this.foundRepo = foundRepo;
        this.matching = matching;
        this.notifications = notifications;
    }

    public VerifyState start(User user, VerifyStartRequest req) {
        LostReport lost = lostRepo.findById(req.lostReportId()).orElseThrow(() -> Errors.notFound("Lost report not found"));
        if (!lost.getOwner().getId().equals(user.getId())) throw Errors.forbidden("Not your report");
        FoundItem found = foundRepo.findById(req.foundItemId()).orElseThrow(() -> Errors.notFound("Found item not found"));
        if (found.getStatus() != FoundItem.Status.OPEN) throw Errors.conflict("This item has already been returned");
        if (found.getFinder().getId().equals(user.getId())) throw Errors.bad("You cannot verify your own found report");

        VerificationSession s = sessions.findByUserAndFoundItem(user, found).orElse(null);
        if (s == null) {
            // only the top-2 shortlisted candidates may be verified
            boolean shortlisted = matching.topCandidates(lost).stream().anyMatch(c -> c.getId().equals(found.getId()));
            if (!shortlisted) throw Errors.forbidden("This item is not one of your shortlisted candidates");
            s = newSession(user, lost, found);
        }
        return state(s, null);
    }

    public VerifyState answer(User user, Long sessionId, String answer) {
        VerificationSession s = sessions.findById(sessionId).orElseThrow(() -> Errors.notFound("Session not found"));
        if (!s.getUser().getId().equals(user.getId())) throw Errors.forbidden("Not your session");
        if (s.getStatus() != VerificationSession.Status.IN_PROGRESS)
            return state(s, "This verification is already " + s.getStatus().name().toLowerCase() + ".");

        List<Long> order = order(s);
        PrivateFeature q = feature(s, order.get(s.getCurrentIndex()));
        boolean correct = q.getCorrectAnswer().equalsIgnoreCase(answer.trim());

        if (correct) {
            s.setCurrentIndex(s.getCurrentIndex() + 1);
            if (s.getCurrentIndex() >= order.size()) {
                s.setStatus(VerificationSession.Status.VERIFIED);
                notifications.send(s.getFoundItem().getFinder(), "Owner verified",
                        "The owner of the " + s.getFoundItem().getName() + " passed verification and can now collect it.", null);
                return state(s, "Verification successful! The item location is unlocked.");
            }
            return state(s, "Correct!");
        }

        // wrong answer: stop immediately, count the attempt, restart from question 1
        s.setAttemptsUsed(s.getAttemptsUsed() + 1);
        s.setCurrentIndex(0);
        if (s.getAttemptsUsed() >= s.getTotalAttempts()) {
            s.setStatus(VerificationSession.Status.LOCKED);
            return state(s, "Wrong answer. No attempts left, so verification is locked.");
        }
        return state(s, "Wrong answer. This attempt has ended. Restart from question 1.");
    }

    private VerificationSession newSession(User user, LostReport lost, FoundItem found) {
        List<Long> ids = found.getFeatures().stream().map(PrivateFeature::getId).collect(Collectors.toCollection(ArrayList::new));
        Collections.shuffle(ids);
        VerificationSession s = new VerificationSession();
        s.setUser(user);
        s.setFoundItem(found);
        s.setLostReport(lost);
        s.setTotalAttempts(Math.max(1, ids.size() / 2));
        s.setQuestionOrder(ids.stream().map(String::valueOf).collect(Collectors.joining(",")));
        return sessions.save(s);
    }

    private List<Long> order(VerificationSession s) {
        return Arrays.stream(s.getQuestionOrder().split(",")).map(Long::valueOf).toList();
    }

    private PrivateFeature feature(VerificationSession s, Long id) {
        return s.getFoundItem().getFeatures().stream().filter(f -> f.getId().equals(id)).findFirst()
                .orElseThrow(() -> Errors.notFound("Question not found"));
    }

    private VerifyState state(VerificationSession s, String message) {
        List<Long> order = order(s);
        QuestionView q = null;
        if (s.getStatus() == VerificationSession.Status.IN_PROGRESS) {
            PrivateFeature f = feature(s, order.get(s.getCurrentIndex()));
            List<String> options = new ArrayList<>(Arrays.asList(f.getWrongOptions().split("\\|")));
            options.add(f.getCorrectAnswer());
            Collections.shuffle(options);
            q = new QuestionView(f.getId(), f.getQuestion(), options);
        }
        int number = s.getStatus() == VerificationSession.Status.IN_PROGRESS ? s.getCurrentIndex() + 1 : order.size();
        return new VerifyState(s.getId(), s.getStatus().name(), s.getTotalAttempts(), s.getAttemptsUsed(),
                s.getTotalAttempts() - s.getAttemptsUsed(), number, order.size(), q, message);
    }
}
