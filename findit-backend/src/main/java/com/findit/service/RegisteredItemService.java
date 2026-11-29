package com.findit.service;

import com.findit.dto.Dtos.*;
import com.findit.model.RegisteredItem;
import com.findit.model.User;
import com.findit.repository.RegisteredItemRepository;
import com.findit.util.Errors;
import com.findit.util.MapLinks;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/** QR workflow: register item, generate QR, finder scan, owner collects. */
@Service
@Transactional
public class RegisteredItemService {
    private final RegisteredItemRepository repo;
    private final QrService qr;
    private final NotificationService notifications;

    public RegisteredItemService(RegisteredItemRepository repo, QrService qr, NotificationService notifications) {
        this.repo = repo;
        this.qr = qr;
        this.notifications = notifications;
    }

    @Value("${findit.frontend-url}")
    private String frontendUrl;

    public RegisteredItemResponse create(User owner, RegisteredItemRequest r) {
        RegisteredItem item = new RegisteredItem();
        item.setOwner(owner);
        item.setName(r.name().trim());
        item.setBrand(r.brand());
        item.setModel(r.model());
        item.setDescription(r.description());
        item.setQrToken(UUID.randomUUID().toString());   // unique, unguessable, contains nothing private
        repo.save(item);
        return toResponse(item);
    }

    @Transactional(readOnly = true)
    public List<RegisteredItemResponse> mine(User owner) {
        return repo.findByOwnerOrderByCreatedAtDesc(owner).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public byte[] qrImage(User owner, Long id) {
        RegisteredItem item = owned(owner, id);
        return qr.png(scanUrl(item), 400);
    }

    /** Public: what the finder sees after scanning (no owner details). */
    @Transactional(readOnly = true)
    public ScanInfo scanInfo(String token) {
        RegisteredItem item = byToken(token);
        return new ScanInfo(item.getName(), item.getBrand(), item.getStatus().name());
    }

    /** Public: finder scanned the QR and chose a collection location. Notifies the owner. */
    public String scan(String token, LocationInput loc) {
        RegisteredItem item = byToken(token);
        if (item.getStatus() == RegisteredItem.Status.RETURNED) throw Errors.conflict("This item was already returned to its owner");
        boolean hasGps = loc.latitude() != null && loc.longitude() != null;
        boolean hasLabel = loc.locationLabel() != null && !loc.locationLabel().isBlank();
        if (!hasGps && !hasLabel) throw Errors.bad("Choose a collection location (GPS or manual)");

        String label = hasLabel ? loc.locationLabel().trim() : "Pinned location";
        item.setScanLatitude(loc.latitude());
        item.setScanLongitude(loc.longitude());
        item.setScanLocationLabel(label);
        item.setScannedAt(LocalDateTime.now());
        item.setStatus(RegisteredItem.Status.SCANNED);

        String details = item.getName()
                + (item.getBrand() != null && !item.getBrand().isBlank() ? " (" + item.getBrand() + ")" : "");
        notifications.send(item.getOwner(), "Your item was found!",
                "Someone found your " + details + ". Collection location: " + label + ".",
                MapLinks.of(loc.latitude(), loc.longitude(), label));
        return "The owner has been notified. Thank you for helping!";
    }

    /** Owner clicks "I Received My Item". */
    public RegisteredItemResponse markReceived(User owner, Long id) {
        RegisteredItem item = owned(owner, id);
        item.setStatus(RegisteredItem.Status.RETURNED);
        return toResponse(item);
    }

    private RegisteredItem owned(User owner, Long id) {
        RegisteredItem item = repo.findById(id).orElseThrow(() -> Errors.notFound("Item not found"));
        if (!item.getOwner().getId().equals(owner.getId())) throw Errors.forbidden("Not your item");
        return item;
    }

    private RegisteredItem byToken(String token) {
        return repo.findByQrToken(token).orElseThrow(() -> Errors.notFound("Invalid QR code"));
    }

    private String scanUrl(RegisteredItem item) {
        return frontendUrl + "/scan/" + item.getQrToken();
    }

    private RegisteredItemResponse toResponse(RegisteredItem i) {
        return new RegisteredItemResponse(i.getId(), i.getName(), i.getBrand(), i.getModel(), i.getDescription(),
                i.getQrToken(), scanUrl(i), i.getStatus().name(), i.getCreatedAt());
    }
}
