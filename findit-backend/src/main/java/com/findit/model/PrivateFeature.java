package com.findit.model;

import jakarta.persistence.*;

/** A private detail of a found item, used to build one quiz question. Never shown publicly. */
@Entity
public class PrivateFeature {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    private FoundItem foundItem;
    private String featureType;
    @Column(length = 500)
    private String question;
    @Column(length = 200)
    private String correctAnswer;
    @Column(length = 600)
    private String wrongOptions;   // 3 wrong options joined by '|'

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public FoundItem getFoundItem() { return foundItem; }
    public void setFoundItem(FoundItem foundItem) { this.foundItem = foundItem; }
    public String getFeatureType() { return featureType; }
    public void setFeatureType(String featureType) { this.featureType = featureType; }
    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }
    public String getCorrectAnswer() { return correctAnswer; }
    public void setCorrectAnswer(String correctAnswer) { this.correctAnswer = correctAnswer; }
    public String getWrongOptions() { return wrongOptions; }
    public void setWrongOptions(String wrongOptions) { this.wrongOptions = wrongOptions; }
}
