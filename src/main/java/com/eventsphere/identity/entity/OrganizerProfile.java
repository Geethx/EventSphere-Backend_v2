package com.eventsphere.identity.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "organizer_profiles")
public class OrganizerProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "uuid")
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "club_name")
    private String clubName;

    @Column(length = 4000)
    private String description;

    @Column(name = "approval_document_url")
    private String approvalDocumentUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "approval_status", nullable = false, length = 30)
    private OrganizerApprovalStatus approvalStatus = OrganizerApprovalStatus.PENDING;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getClubName() {
        return clubName;
    }

    public void setClubName(String clubName) {
        this.clubName = clubName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getApprovalDocumentUrl() {
        return approvalDocumentUrl;
    }

    public void setApprovalDocumentUrl(String approvalDocumentUrl) {
        this.approvalDocumentUrl = approvalDocumentUrl;
    }

    public OrganizerApprovalStatus getApprovalStatus() {
        return approvalStatus;
    }

    public void setApprovalStatus(OrganizerApprovalStatus approvalStatus) {
        this.approvalStatus = approvalStatus;
    }
}
