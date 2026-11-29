package com.findit.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** An item the owner registered BEFORE losing it (QR workflow). */
@Entity
public class RegisteredItem {
    public enum Status { REGISTERED, SCANNED, RETURNED }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    private User owner;
    @Column(nullable = false)
    private String name;
    private String brand;
    private String model;
    @Column(length = 1000)
    private String description;
    @Column(nullable = false, unique = true)
    private String qrToken;
    @Enumerated(EnumType.STRING)
    private Status status = Status.REGISTERED;
    private Double scanLatitude;
    private Double scanLongitude;
    private String scanLocationLabel;
    private LocalDateTime scannedAt;
    private LocalDateTime createdAt = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getOwner() { return owner; }
    public void setOwner(User owner) { this.owner = owner; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getQrToken() { return qrToken; }
    public void setQrToken(String qrToken) { this.qrToken = qrToken; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public Double getScanLatitude() { return scanLatitude; }
    public void setScanLatitude(Double scanLatitude) { this.scanLatitude = scanLatitude; }
    public Double getScanLongitude() { return scanLongitude; }
    public void setScanLongitude(Double scanLongitude) { this.scanLongitude = scanLongitude; }
    public String getScanLocationLabel() { return scanLocationLabel; }
    public void setScanLocationLabel(String scanLocationLabel) { this.scanLocationLabel = scanLocationLabel; }
    public LocalDateTime getScannedAt() { return scannedAt; }
    public void setScannedAt(LocalDateTime scannedAt) { this.scannedAt = scannedAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
