package com.findit.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class LostReport {
    public enum Status { OPEN, RECOVERED }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    private User owner;
    @Column(nullable = false)
    private String name;
    private String category;
    private String brand;
    private String colour;
    @Column(length = 1000)
    private String description;
    @Column(length = 500)
    private String features;
    @Enumerated(EnumType.STRING)
    private Status status = Status.OPEN;
    private LocalDateTime createdAt = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getOwner() { return owner; }
    public void setOwner(User owner) { this.owner = owner; }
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
    public String getFeatures() { return features; }
    public void setFeatures(String features) { this.features = features; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
