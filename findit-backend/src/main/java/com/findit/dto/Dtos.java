package com.findit.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.List;

public final class Dtos {
    private Dtos() {}

    // ---- auth ----
    public record RegisterRequest(@NotBlank String fullName, @NotBlank @Email String email,
                                  @NotBlank @Size(min = 6, message = "must be at least 6 characters") String password,
                                  String phone) {}
    public record LoginRequest(@NotBlank String email, @NotBlank String password) {}
    public record AuthResponse(String token, Long userId, String fullName, String email) {}

    // ---- QR workflow ----
    public record RegisteredItemRequest(@NotBlank String name, String brand, String model, String description) {}
    public record RegisteredItemResponse(Long id, String name, String brand, String model, String description,
                                         String qrToken, String scanUrl, String status, LocalDateTime createdAt) {}
    public record ScanInfo(String itemName, String brand, String status) {}
    /** Collection location chosen by the finder (GPS lat/lng or a manual label). */
    public record LocationInput(String locationType, Double latitude, Double longitude, String locationLabel) {}

    // ---- found items ----
    /** Either a template (featureType + position) or a custom question (customQuestion + correctAnswer + 3 wrongOptions). */
    public record FeatureInput(String featureType, String position, String customQuestion,
                               String correctAnswer, List<String> wrongOptions) {}
    public record FoundItemRequest(@NotBlank String name, @NotBlank String category, String brand, String colour,
                                   @NotBlank String description, Double latitude, Double longitude,
                                   String locationLabel, @Valid List<FeatureInput> features) {}
    /** Public view: no private features. locationLabel is only filled for the finder. */
    public record FoundItemView(Long id, String name, String category, String brand, String colour,
                                String description, String photoUrl, String status, LocalDateTime createdAt,
                                String locationLabel) {}

    // ---- lost reports ----
    public record LostReportRequest(@NotBlank String name, @NotBlank String category, String brand, String colour,
                                    @NotBlank String description, String features) {}
    public record LostReportResponse(Long id, String name, String category, String brand, String colour,
                                     String description, String features, String status, LocalDateTime createdAt,
                                     List<FoundItemView> candidates) {}

    // ---- verification quiz ----
    public record VerifyStartRequest(@NotNull Long lostReportId, @NotNull Long foundItemId) {}
    public record AnswerRequest(@NotBlank String answer) {}
    public record QuestionView(Long id, String text, List<String> options) {}
    public record VerifyState(Long sessionId, String status, int totalAttempts, int attemptsUsed, int attemptsLeft,
                              int questionNumber, int totalQuestions, QuestionView question, String message) {}
    public record LocationView(String locationLabel, Double latitude, Double longitude, String mapLink) {}

    // ---- notifications ----
    public record NotificationView(Long id, String title, String message, String mapLink, boolean read,
                                   LocalDateTime createdAt) {}
}
