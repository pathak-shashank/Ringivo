package com.ringivo.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;

@Getter
@Setter
@Entity
@Table(name = "missed_calls", indexes = {
        @Index(name = "idx_missed_calls_clinic_received", columnList = "clinic_id,received_at"),
        @Index(name = "idx_missed_calls_status", columnList = "clinic_id,status")
})
public class MissedCall extends BaseAuditEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "clinic_id", nullable = false)
    private Clinic clinic;

    @Column(nullable = false, length = 30)
    private String patientMobile;

    @Column(length = 140)
    private String patientName;

    @Column(nullable = false, length = 120)
    private String callSid;

    @Column(nullable = false)
    private OffsetDateTime receivedAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private MissedCallStatus status;

    @Column(nullable = false)
    private boolean recovered;

    private OffsetDateTime whatsappTriggeredAt;
}
