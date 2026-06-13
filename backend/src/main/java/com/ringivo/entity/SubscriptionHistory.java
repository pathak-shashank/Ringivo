package com.ringivo.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "subscription_history")
public class SubscriptionHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID clinicId;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private SubscriptionPlan oldPlan;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private SubscriptionPlan newPlan;

    @Column(length = 120)
    private String changedBy;

    @Column(nullable = false)
    private java.time.OffsetDateTime changedAt;

    @Column(length = 500)
    private String remarks;

    @PrePersist
    protected void onCreate() {
        changedAt = java.time.OffsetDateTime.now();
    }
}
