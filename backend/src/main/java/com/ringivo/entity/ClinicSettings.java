package com.ringivo.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "clinic_settings")
public class ClinicSettings extends BaseAuditEntity {

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "clinic_id", nullable = false, unique = true)
    private Clinic clinic;

    @Column(nullable = false, length = 5)
    private String workingHoursStart;

    @Column(nullable = false, length = 5)
    private String workingHoursEnd;

    @Column(nullable = false)
    private int slotDurationMinutes;

    @Column(nullable = false)
    private int dailyAppointmentLimit;

    @Column(nullable = false)
    private int concurrentAppointmentLimit;

    @Column(nullable = false, length = 600)
    private String googleReviewLink;
}
