package com.skillgauge.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "analyses")
public class Analysis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User owner;

    @Column(name = "job_description", nullable = false, columnDefinition = "TEXT")
    private String jobDescription;

    @Column(name = "readiness_score", nullable = false)
    private int readinessScore;

    // The four lists are stored as newline-separated text to keep the database simple.
    @Column(name = "matched_skills", nullable = false, columnDefinition = "TEXT")
    private String matchedSkills;

    @Column(name = "missing_skills", nullable = false, columnDefinition = "TEXT")
    private String missingSkills;

    @Column(name = "skills_to_learn", nullable = false, columnDefinition = "TEXT")
    private String skillsToLearn;

    @Column(name = "recommendations", nullable = false, columnDefinition = "TEXT")
    private String recommendations;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public Analysis() {}

    public Analysis(User owner, String jobDescription, int readinessScore,
                    String matchedSkills, String missingSkills,
                    String skillsToLearn, String recommendations) {
        this.owner = owner;
        this.jobDescription = jobDescription;
        this.readinessScore = readinessScore;
        this.matchedSkills = matchedSkills;
        this.missingSkills = missingSkills;
        this.skillsToLearn = skillsToLearn;
        this.recommendations = recommendations;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public User getOwner() { return owner; }
    public String getJobDescription() { return jobDescription; }
    public int getReadinessScore() { return readinessScore; }
    public String getMatchedSkills() { return matchedSkills; }
    public String getMissingSkills() { return missingSkills; }
    public String getSkillsToLearn() { return skillsToLearn; }
    public String getRecommendations() { return recommendations; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
