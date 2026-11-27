package com.sapienza.geoquest.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;

@Entity
@Table(name = "missions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MissionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // =========================
    // OWNER
    // =========================

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;

    // =========================
    // MISSION
    // =========================

    @Column(nullable = false, length = 100)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, length = 30)
    private String type;

    @Column(nullable = false, length = 20)
    private String difficulty;

    @Column(nullable = false)
    private Integer reward;

    // =========================
    // TARGET
    // =========================

    @Column(name = "target_latitude")
    private Double targetLatitude;

    @Column(name = "target_longitude")
    private Double targetLongitude;

    @Column(name = "target_orientation")
    private Double targetOrientation;

    @Column(name = "target_value")
    private Integer targetValue;

    // =========================
    // EXECUTION
    // =========================

    @Column(nullable = false, length = 20)
    private String status;

    // =========================
    // AI VERIFICATION
    // =========================

    @Column(name = "ai_verified")
    private Boolean aiVerified;

    @Column(name = "ai_confidence")
    private Float aiConfidence;

    @Column(name = "ai_explanation", columnDefinition = "TEXT")
    private String aiExplanation;

    // =========================
    // TIMESTAMPS
    // =========================

    @Column(name = "started_at")
    private OffsetDateTime startedAt;

    @Column(name = "completed_at")
    private OffsetDateTime completedAt;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;
}