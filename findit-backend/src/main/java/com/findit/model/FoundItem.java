package com.findit.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** An item reported manually by a finder (AI/matching workflow, no QR). */
@Entity
public class FoundItem {
    public enum Status { OPEN, RETURNED }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    private User finder;
    @Column(nullable = false)
    private String name;
    private String category;
    private String brand;
    private String colour;
    @Column(length = 1000)
    private String description;
    private String photoFile;
    private String locationType;   // GPS or MANUAL
    private Double latitude;
    private Double longitude;
    private String locationLabel;
    @Enumerated(EnumType.STRING)
    private Status status = Status.OPEN;
    private LocalDateTime createdAt = LocalDateTime.now();

    @OneToMany(mappedBy = "foundItem", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PrivateFeature> features = new ArrayList<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getFinder() { return finder; }
    public void setFinder(User finder) { this.finder = finder; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }
    public String getColour() { return colour; }
    public void setColour(String colour) { this.colour = colour; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getPhotoFile() { return photoFile; }
    public void setPhotoFile(String photoFile) { this.photoFile = photoFile; }
    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }
    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }
    public String getLocationLabel() { return locationLabel; }
    public void setLocationLabel(String locationLabel) { this.locationLabel = locationLabel; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public List<PrivateFeature> getFeatures() { return features; }
    public void setFeatures(List<PrivateFeature> features) { this.features = features; }
    public String getLocationType() { return locationType; }
    public void setLocationType(String locationType) { this.locationType = locationType; }
}
