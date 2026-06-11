package com.ringivo.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;

@Getter
@Setter
@Entity
@Table(name = "missed_call_events")
public class MissedCallEvent extends BaseAuditEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "missed_call_id", nullable = false)
    private MissedCall missedCall;

    @Column(nullable = false, length = 80)
    private String eventType;

    @Column(nullable = false)
    private OffsetDateTime eventAt;

    @Column(nullable = false, columnDefinition = "text")
    private String payload;
}
