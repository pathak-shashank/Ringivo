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
@Table(name = "ivr_logs", indexes = {
        @Index(name = "idx_ivr_logs_clinic_selected", columnList = "clinic_id,selected_at")
})
public class IvrLog extends BaseAuditEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "clinic_id", nullable = false)
    private Clinic clinic;

    @Column(nullable = false, length = 30)
    private String callerNumber;

    @Column(nullable = false, length = 120)
    private String callSid;

    @Column(nullable = false, length = 10)
    private String selection;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 60)
    private IvrAction action;

    @Column(nullable = false)
    private OffsetDateTime selectedAt;
}
