package com.findit.model;

import jakarta.persistence.*;

/** Tracks one owner's quiz attempts for one found item. */
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "found_item_id"}))
public class VerificationSession {
    public enum Status { IN_PROGRESS, VERIFIED, LOCKED }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    private User user;
    @ManyToOne(optional = false)
    private FoundItem foundItem;
    @ManyToOne
    private LostReport lostReport;
    private int totalAttempts;      // floor(Q / 2)
    private int attemptsUsed;
    private int currentIndex;       // current question position
    @Column(length = 300)
    private String questionOrder;   // feature ids joined by ','
    @Enumerated(EnumType.STRING)
    private Status status = Status.IN_PROGRESS;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public FoundItem getFoundItem() { return foundItem; }
    public void setFoundItem(FoundItem foundItem) { this.foundItem = foundItem; }
    public LostReport getLostReport() { return lostReport; }
    public void setLostReport(LostReport lostReport) { this.lostReport = lostReport; }
    public int getAttemptsUsed() { return attemptsUsed; }
    public void setAttemptsUsed(int attemptsUsed) { this.attemptsUsed = attemptsUsed; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public int getTotalAttempts() { return totalAttempts; }
    public void setTotalAttempts(int totalAttempts) { this.totalAttempts = totalAttempts; }
    public int getCurrentIndex() { return currentIndex; }
    public void setCurrentIndex(int currentIndex) { this.currentIndex = currentIndex; }
    public String getQuestionOrder() { return questionOrder; }
    public void setQuestionOrder(String questionOrder) { this.questionOrder = questionOrder; }
}
