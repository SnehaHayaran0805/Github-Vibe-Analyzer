package com.analyzer.githubvibe;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "commit_history")
public class CommitLog {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String targetUser;
    
    @Column(columnDefinition = "TEXT")
    private String commitsAnalyzed;
    
    @Column(columnDefinition = "TEXT")
    private String poeticVibe;
    
    private LocalDateTime analysisDate = LocalDateTime.now();

    // Standard Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTargetUser() { return targetUser; }
    public void setTargetUser(String targetUser) { this.targetUser = targetUser; }
    public String getCommitsAnalyzed() { return commitsAnalyzed; }
    public void setCommitsAnalyzed(String commitsAnalyzed) { this.commitsAnalyzed = commitsAnalyzed; }
    public String getPoeticVibe() { return poeticVibe; }
    public void setPoeticVibe(String poeticVibe) { this.poeticVibe = poeticVibe; }
}