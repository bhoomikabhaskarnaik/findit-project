package com.findit.service;

import com.findit.dto.Dtos.*;
import com.findit.model.*;
import com.findit.repository.FoundItemRepository;
import com.findit.repository.VerificationSessionRepository;
import com.findit.util.Errors;
import com.findit.util.MapLinks;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/** Finder side of the matching workflow: report found item, private features, photo, location. */
@Service
@Transactional
public class FoundService {
    private static final List<String> POSITIONS = List.of("Top", "Middle", "Bottom", "Side");
    private static final Set<String> IMAGE_EXT = Set.of("jpg", "jpeg", "png", "webp", "gif");

    private final FoundItemRepository repo;
    private final VerificationSessionRepository sessions;
    private final NotificationService notifications;

    public FoundService(FoundItemRepository repo, VerificationSessionRepository sessions, NotificationService notifications) {
        this.repo = repo;
        this.sessions = sessions;
        this.notifications = notifications;
    }

    @Value("${findit.upload-dir}")
    private String uploadDir;

    public FoundItemView create(User finder, FoundItemRequest r) {
        List<FeatureInput> feats = r.features() == null ? List.of() : r.features();
        if (feats.size() < 2 || feats.size() > 6)
            throw Errors.bad("Add between 2 and 6 private features for the ownership quiz");
        boolean hasGps = r.latitude() != null && r.longitude() != null;
        boolean hasLabel = r.locationLabel() != null && !r.locationLabel().isBlank();
        if (!hasGps && !hasLabel) throw Errors.bad("Choose a safe collection location (GPS or manual)");

        FoundItem f = new FoundItem();
        f.setFinder(finder);
        f.setName(r.name().trim());
        f.setCategory(r.category().trim());
        f.setBrand(r.brand());
        f.setColour(r.colour());
        f.setDescription(r.description().trim());
        f.setLocationType(hasGps ? "GPS" : "MANUAL");
        f.setLatitude(r.latitude());
        f.setLongitude(r.longitude());
        f.setLocationLabel(hasLabel ? r.locationLabel().trim() : "Pinned location");
        for (FeatureInput in : feats) f.getFeatures().add(buildFeature(f, in));
        repo.save(f);
        return toView(f, true);
    }

    public FoundItemView uploadPhoto(User finder, Long id, MultipartFile file) {
        FoundItem f = ownedByFinder(finder, id);
        if (file.isEmpty()) throw Errors.bad("No photo selected");
        String original = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
        String ext = original.contains(".") ? original.substring(original.lastIndexOf('.') + 1).toLowerCase() : "";
        if (!IMAGE_EXT.contains(ext)) throw Errors.bad("Only jpg, png, webp or gif images are allowed");
        try {
            Path dir = Paths.get(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(dir);
            String name = UUID.randomUUID() + "." + ext;
            file.transferTo(dir.resolve(name));
            f.setPhotoFile(name);
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not save the photo");
        }
        return toView(f, true);
    }

    @Transactional(readOnly = true)
    public List<FoundItemView> mine(User finder) {
        return repo.findByFinderOrderByCreatedAtDesc(finder).stream().map(f -> toView(f, true)).toList();
    }

    // ✅ NEW - For everyone to see, hide location (false)
    @Transactional(readOnly = true)
    public List<FoundItemView> all() {
        return repo.findAll().stream().map(f -> toView(f, false)).toList();
    }

    /** Only after the quiz is fully passed. */
    @Transactional(readOnly = true)
    public LocationView location(User owner, Long foundId) {
        FoundItem f = repo.findById(foundId).orElseThrow(() -> Errors.notFound("Item not found"));
        requireVerified(owner, f);
        return new LocationView(f.getLocationLabel(), f.getLatitude(), f.getLongitude(),
                MapLinks.of(f.getLatitude(), f.getLongitude(), f.getLocationLabel()));
    }

    /** Verified owner clicks "I Received My Item". */
    public FoundItemView received(User owner, Long foundId) {
        FoundItem f = repo.findById(foundId).orElseThrow(() -> Errors.notFound("Item not found"));
        VerificationSession s = requireVerified(owner, f);
        f.setStatus(FoundItem.Status.RETURNED);
        if (s.getLostReport() != null) s.getLostReport().setStatus(LostReport.Status.RECOVERED);
        notifications.send(f.getFinder(), "Item returned",
                "The owner confirmed they received the " + f.getName() + ". Thank you for returning it!", null);
        return toView(f, false);
    }

    public FoundItemView toView(FoundItem f, boolean forFinder) {
        return new FoundItemView(f.getId(), f.getName(), f.getCategory(), f.getBrand(), f.getColour(), f.getDescription(),
                f.getPhotoFile() == null ? null : "/api/files/" + f.getPhotoFile(),
                f.getStatus().name(), f.getCreatedAt(), forFinder ? f.getLocationLabel() : null);
    }

    private VerificationSession requireVerified(User owner, FoundItem f) {
        VerificationSession s = sessions.findByUserAndFoundItem(owner, f)
                .orElseThrow(() -> Errors.forbidden("Verify ownership first"));
        if (s.getStatus() != VerificationSession.Status.VERIFIED) throw Errors.forbidden("Verify ownership first");
        return s;
    }

    private FoundItem ownedByFinder(User finder, Long id) {
        FoundItem f = repo.findById(id).orElseThrow(() -> Errors.notFound("Item not found"));
        if (!f.getFinder().getId().equals(finder.getId())) throw Errors.forbidden("Not your report");
        return f;
    }

    /** Builds one quiz question: from a custom question, or from the template "Where is the prominent X?". */
    private PrivateFeature buildFeature(FoundItem item, FeatureInput in) {
        PrivateFeature p = new PrivateFeature();
        p.setFoundItem(item);
        if (in.customQuestion() != null && !in.customQuestion().isBlank()) {
            String correct = in.correctAnswer() == null ? "" : in.correctAnswer().trim().replace("|", " ");
            List<String> wrong = in.wrongOptions() == null ? List.of() : in.wrongOptions().stream()
                    .filter(s -> s != null && !s.isBlank()).map(s -> s.trim().replace("|", " ")).distinct().toList();
            if (correct.isEmpty() || wrong.size() != 3 || wrong.stream().anyMatch(w -> w.equalsIgnoreCase(correct)))
                throw Errors.bad("A custom question needs a correct answer and 3 different wrong options");
            p.setFeatureType(in.featureType() == null || in.featureType().isBlank() ? "custom" : in.featureType().trim());
            p.setQuestion(in.customQuestion().trim());
            p.setCorrectAnswer(correct);
            p.setWrongOptions(String.join("|", wrong));
        } else {
            String type = in.featureType() == null ? "" : in.featureType().trim().toLowerCase();
            if (type.isEmpty()) throw Errors.bad("Feature type is required (e.g. dent, scratch, sticker)");
            String wanted = in.position() == null ? "" : in.position().trim();
            String pos = POSITIONS.stream().filter(x -> x.equalsIgnoreCase(wanted)).findFirst()
                    .orElseThrow(() -> Errors.bad("Position must be one of " + POSITIONS));
            p.setFeatureType(type);
            p.setQuestion("Where is the prominent " + type + " on the item?");
            p.setCorrectAnswer(pos);
            p.setWrongOptions(POSITIONS.stream().filter(x -> !x.equals(pos)).collect(Collectors.joining("|")));
        }
        return p;
    }
}
